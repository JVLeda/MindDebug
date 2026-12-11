package dao;

import excecao.RegraDeNegocioException;
import model.Aula;
import model.CompetenciaEnade;
import model.ComponenteEnade;
import model.FonteNormativa;
import model.MatrizEnade;
import model.ObjetoConhecimento;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

public class MatrizEnadeDao extends AcessoBanco {

    MatrizEnade carregar(Connection conexao) throws SQLException {
        MatrizEnade matriz = new MatrizEnade();
        HashMap<Integer, FonteNormativa> fontes = new HashMap<>();

        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, area, titulo, url, situacao, observacao, data_verificacao FROM fontes_normativas ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            FonteNormativa fonte = new FonteNormativa(resultado.getString("titulo"), resultado.getString("url"),
                    resultado.getString("situacao"), textoOuVazio(resultado.getString("observacao")),
                    resultado.getDate("data_verificacao"));
            fonte.setId(resultado.getInt("id"));
            fonte.setArea(resultado.getString("area"));
            fontes.put(fonte.getId(), fonte);
            matriz.adicionarFonte(fonte);
        }
        resultado.close();
        consulta.close();

        consulta = conexao.prepareStatement(
                "SELECT id, edicao, componente, codigo, descricao, fonte_id FROM competencias_enade ORDER BY id");
        resultado = consulta.executeQuery();
        while (resultado.next()) {
            CompetenciaEnade competencia = new CompetenciaEnade(resultado.getInt("edicao"),
                    ComponenteEnade.buscarPorNome(resultado.getString("componente")), resultado.getString("codigo"),
                    resultado.getString("descricao"), fontes.get(resultado.getInt("fonte_id")));
            competencia.setId(resultado.getInt("id"));
            matriz.adicionarCompetencia(competencia);
        }
        resultado.close();
        consulta.close();

        consulta = conexao.prepareStatement(
                "SELECT id, edicao, componente, numero, descricao, fonte_id FROM objetos_conhecimento ORDER BY id");
        resultado = consulta.executeQuery();
        while (resultado.next()) {
            ObjetoConhecimento objeto = new ObjetoConhecimento(resultado.getInt("edicao"),
                    ComponenteEnade.buscarPorNome(resultado.getString("componente")), resultado.getInt("numero"),
                    resultado.getString("descricao"), fontes.get(resultado.getInt("fonte_id")));
            objeto.setId(resultado.getInt("id"));
            matriz.adicionarObjeto(objeto);
        }
        resultado.close();
        consulta.close();
        return matriz;
    }

    void listarObjetosDasAulas(Connection conexao, HashMap<Integer, Aula> aulas, HashMap<Integer, ObjetoConhecimento> objetos)
            throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement("SELECT aula_id, objeto_id FROM aulas_objetos ORDER BY objeto_id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Aula aula = aulas.get(resultado.getInt("aula_id"));
            ObjetoConhecimento objeto = objetos.get(resultado.getInt("objeto_id"));
            if (aula != null && objeto != null) {
                aula.getObjetos().add(objeto);
            }
        }
        resultado.close();
        consulta.close();
    }

    public void vincularObjeto(Aula aula, ObjetoConhecimento objeto) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement(
                    "SELECT COUNT(*) FROM aulas_objetos WHERE aula_id = ? AND objeto_id = ?");
            consulta.setInt(1, aula.getId());
            consulta.setInt(2, objeto.getId());
            if (contar(consulta) > 0) {
                throw new RegraDeNegocioException("A aula ja esta ligada a este objeto de conhecimento.");
            }
            PreparedStatement comando = conexao.prepareStatement("INSERT INTO aulas_objetos (aula_id, objeto_id) VALUES (?, ?)");
            comando.setInt(1, aula.getId());
            comando.setInt(2, objeto.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao ligar a aula ao objeto: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void desvincularObjeto(Aula aula, ObjetoConhecimento objeto) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("DELETE FROM aulas_objetos WHERE aula_id = ? AND objeto_id = ?");
            comando.setInt(1, aula.getId());
            comando.setInt(2, objeto.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao desligar a aula do objeto: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    void removerVinculosDaAula(Connection conexao, Aula aula) throws SQLException {
        PreparedStatement comando = conexao.prepareStatement("DELETE FROM aulas_objetos WHERE aula_id = ?");
        comando.setInt(1, aula.getId());
        comando.executeUpdate();
        comando.close();
    }
}
