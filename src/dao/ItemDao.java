package dao;

import excecao.RegraDeNegocioException;
import model.AlternativaItem;
import model.CompetenciaEnade;
import model.Dificuldade;
import model.ItemAvaliacao;
import model.Materia;
import model.ObjetoConhecimento;
import model.QuestaoDiscursiva;
import model.QuestaoObjetiva;
import model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

public class ItemDao extends AcessoBanco {

    HashMap<Integer, ItemAvaliacao> listar(Connection conexao, HashMap<Integer, Materia> materias,
            HashMap<Integer, Usuario> usuarios, HashMap<Integer, CompetenciaEnade> competencias,
            HashMap<Integer, ObjetoConhecimento> objetos) throws SQLException {
        HashMap<Integer, ItemAvaliacao> itens = new HashMap<>();
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, materia_id, autor_id, tipo, competencia_id, objeto_id, dificuldade, texto_base, enunciado, "
                        + "fonte, aprovado FROM itens_avaliacao ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Materia materia = materias.get(resultado.getInt("materia_id"));
            if (materia != null) {
                ItemAvaliacao item = criarItem(resultado.getString("tipo"), usuarios.get(resultado.getInt("autor_id")),
                        competencias.get(resultado.getInt("competencia_id")), objetos.get(resultado.getInt("objeto_id")),
                        Dificuldade.buscarPorNome(resultado.getString("dificuldade")),
                        textoOuVazio(resultado.getString("texto_base")), resultado.getString("enunciado"),
                        textoOuVazio(resultado.getString("fonte")));
                item.setId(resultado.getInt("id"));
                materia.getItens().add(item);
                itens.put(item.getId(), item);
            }
        }
        resultado.close();
        consulta.close();
        return itens;
    }

    HashMap<Integer, AlternativaItem> listarAlternativas(Connection conexao, HashMap<Integer, ItemAvaliacao> itens)
            throws SQLException {
        HashMap<Integer, AlternativaItem> alternativas = new HashMap<>();
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, item_id, letra, texto, justificativa, correta FROM alternativas_item ORDER BY item_id, letra");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            ItemAvaliacao item = itens.get(resultado.getInt("item_id"));
            if (item != null) {
                AlternativaItem alternativa = new AlternativaItem(resultado.getString("letra").charAt(0),
                        resultado.getString("texto"), resultado.getString("justificativa"), resultado.getBoolean("correta"));
                alternativa.setId(resultado.getInt("id"));
                item.adicionarAlternativa(alternativa);
                alternativas.put(alternativa.getId(), alternativa);
            }
        }
        resultado.close();
        consulta.close();
        return alternativas;
    }

    void marcarAprovados(Connection conexao, HashMap<Integer, ItemAvaliacao> itens) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement("SELECT id FROM itens_avaliacao WHERE aprovado = TRUE");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            ItemAvaliacao item = itens.get(resultado.getInt("id"));
            if (item != null) {
                item.marcarAprovado();
            }
        }
        resultado.close();
        consulta.close();
    }

    public void inserir(Materia materia, ItemAvaliacao item) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO itens_avaliacao (materia_id, autor_id, tipo, competencia_id, objeto_id, dificuldade, "
                            + "texto_base, enunciado, fonte, aprovado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
            comando.setInt(1, materia.getId());
            comando.setInt(2, item.getAutor().getId());
            comando.setString(3, item.getTipo());
            comando.setInt(4, item.getCompetencia().getId());
            comando.setInt(5, item.getObjeto().getId());
            comando.setString(6, item.getDificuldade().getNome());
            definirTextoOuNulo(comando, 7, item.getTextoBase());
            comando.setString(8, item.getEnunciado());
            definirTextoOuNulo(comando, 9, item.getFonte());
            comando.setBoolean(10, item.isAprovado());
            comando.executeUpdate();
            comando.close();
            int idDoItem = lerUltimoId(conexao, "itens_avaliacao");

            inserirAlternativas(conexao, item, idDoItem);
            conexao.commit();
            gravou = true;
            item.setId(idDoItem);
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao cadastrar a questao. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    public void definirAprovado(ItemAvaliacao item, boolean aprovado) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("UPDATE itens_avaliacao SET aprovado = ? WHERE id = ?");
            comando.setBoolean(1, aprovado);
            comando.setInt(2, item.getId());
            if (comando.executeUpdate() == 0) {
                throw new RegraDeNegocioException("Questao nao encontrada no banco.");
            }
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao mudar a situacao da questao: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    // Questao vinculada a simulado nao pode ser excluida.
    public void remover(ItemAvaliacao item) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            if (contarPorId(conexao, "SELECT COUNT(*) FROM questoes_simulado WHERE item_id = ?", item.getId()) > 0) {
                throw new RegraDeNegocioException("A questao esta em um simulado e nao pode ser removida.");
            }
            String[] comandos = {"DELETE FROM alternativas_item WHERE item_id = ?", "DELETE FROM itens_avaliacao WHERE id = ?"};
            for (String sql : comandos) {
                PreparedStatement comando = conexao.prepareStatement(sql);
                comando.setInt(1, item.getId());
                comando.executeUpdate();
                comando.close();
            }
            conexao.commit();
            gravou = true;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao remover a questao: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    private ItemAvaliacao criarItem(String tipo, Usuario autor, CompetenciaEnade competencia, ObjetoConhecimento objeto,
            Dificuldade dificuldade, String textoBase, String enunciado, String fonte) {
        if ("Discursiva".equals(tipo)) {
            return new QuestaoDiscursiva(autor, competencia, objeto, dificuldade, textoBase, enunciado, fonte);
        }
        return new QuestaoObjetiva(autor, competencia, objeto, dificuldade, textoBase, enunciado, fonte);
    }

    private void inserirAlternativas(Connection conexao, ItemAvaliacao item, int idDoItem) throws SQLException {
        for (AlternativaItem alternativa : item.getAlternativas()) {
            PreparedStatement insercao = conexao.prepareStatement(
                    "INSERT INTO alternativas_item (item_id, letra, texto, justificativa, correta) VALUES (?, ?, ?, ?, ?)");
            insercao.setInt(1, idDoItem);
            insercao.setString(2, String.valueOf(alternativa.getLetra()));
            insercao.setString(3, alternativa.getTexto());
            insercao.setString(4, alternativa.getJustificativa());
            insercao.setBoolean(5, alternativa.isCorreta());
            insercao.executeUpdate();
            insercao.close();
            alternativa.setId(lerUltimoId(conexao, "alternativas_item"));
        }
    }
}
