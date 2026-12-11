package dao;

import excecao.RegraDeNegocioException;
import model.Aula;
import model.GrupoEstudo;
import model.Materia;
import model.ObjetoConhecimento;
import model.PlanoReforco;
import model.Simulado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Date;
import java.util.HashMap;

public class PlanoReforcoDao extends AcessoBanco {

    void listar(Connection conexao, HashMap<Integer, Materia> materias, HashMap<Integer, ObjetoConhecimento> objetos,
            HashMap<Integer, Aula> aulas, HashMap<Integer, GrupoEstudo> grupos, HashMap<Integer, Simulado> simulados)
            throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, materia_id, objeto_id, aula_id, grupo_id, diagnostico_id, reavaliacao_id, descricao, "
                        + "concluido, data_abertura, data_conclusao FROM planos_reforco ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Materia materia = materias.get(resultado.getInt("materia_id"));
            Simulado diagnostico = simulados.get(resultado.getInt("diagnostico_id"));
            if (materia != null && diagnostico != null) {
                PlanoReforco plano = new PlanoReforco(objetos.get(resultado.getInt("objeto_id")),
                        aulas.get(resultado.getInt("aula_id")), grupos.get(resultado.getInt("grupo_id")), diagnostico,
                        resultado.getString("descricao"), resultado.getDate("data_abertura"));
                plano.setId(resultado.getInt("id"));
                if (resultado.getBoolean("concluido")) {
                    plano.carregarConclusao(simulados.get(resultado.getInt("reavaliacao_id")), resultado.getDate("data_conclusao"));
                }
                materia.getPlanos().add(plano);
            }
        }
        resultado.close();
        consulta.close();
    }

    public void inserir(Materia materia, PlanoReforco plano) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO planos_reforco (materia_id, objeto_id, aula_id, grupo_id, diagnostico_id, descricao, data_abertura) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)");
            comando.setInt(1, materia.getId());
            comando.setInt(2, plano.getObjeto().getId());
            definirIdOuNulo(comando, 3, plano.getAula());
            definirIdOuNulo(comando, 4, plano.getGrupo());
            comando.setInt(5, plano.getDiagnostico().getId());
            comando.setString(6, plano.getDescricao());
            definirData(comando, 7, plano.getDataAbertura());
            comando.executeUpdate();
            comando.close();
            int idGerado = lerUltimoId(conexao, "planos_reforco");
            conexao.commit();
            gravou = true;
            plano.setId(idGerado);
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao abrir o plano de reforco. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    public void concluir(PlanoReforco plano, Simulado reavaliacao, Date data) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement(
                    "UPDATE planos_reforco SET concluido = TRUE, reavaliacao_id = ?, data_conclusao = ? WHERE id = ? AND concluido = FALSE");
            comando.setInt(1, reavaliacao.getId());
            definirData(comando, 2, data);
            comando.setInt(3, plano.getId());
            if (comando.executeUpdate() == 0) {
                throw new RegraDeNegocioException("O plano ja foi concluido ou nao existe no banco.");
            }
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao concluir o plano: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    void removerDaMateria(Materia materia) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("DELETE FROM planos_reforco WHERE materia_id = ?");
            comando.setInt(1, materia.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao apagar os planos: ", erro);
        } finally {
            fechar(conexao);
        }
    }
}
