package dao;

import excecao.PersistenciaException;
import excecao.RegraDeNegocioException;
import model.CandidaturaMonitoria;
import model.Estudante;
import model.Materia;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

public class CandidaturaDao extends AcessoBanco {

    void listar(Connection conexao, HashMap<Integer, Materia> materias, HashMap<Integer, Estudante> estudantes)
            throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, estudante_id, materia_id, motivacao, status, data_candidatura "
                        + "FROM candidaturas_monitoria ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Materia materia = materias.get(resultado.getInt("materia_id"));
            Estudante estudante = estudantes.get(resultado.getInt("estudante_id"));
            if (materia != null && estudante != null) {
                CandidaturaMonitoria candidatura = new CandidaturaMonitoria(estudante, materia,
                        resultado.getString("motivacao"), resultado.getDate("data_candidatura"));
                candidatura.setId(resultado.getInt("id"));
                candidatura.definirStatus(resultado.getString("status"));
                materia.adicionarCandidatura(candidatura);
            }
        }
        resultado.close();
        consulta.close();
    }

    public void inserir(CandidaturaMonitoria candidatura) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO candidaturas_monitoria (estudante_id, materia_id, motivacao, status, data_candidatura) "
                            + "VALUES (?, ?, ?, ?, ?)");
            comando.setInt(1, candidatura.getEstudante().getId());
            comando.setInt(2, candidatura.getMateria().getId());
            comando.setString(3, candidatura.getMotivacao());
            comando.setString(4, candidatura.getStatus());
            definirData(comando, 5, candidatura.getData());
            comando.executeUpdate();
            comando.close();
            int idGerado = lerUltimoId(conexao, "candidaturas_monitoria");

            conexao.commit();
            gravou = true;
            candidatura.setId(idGerado);
        } catch (SQLException erro) {
            throw new PersistenciaException("Erro ao registrar a candidatura. Nada foi gravado. Detalhe: "
                    + erro.getMessage());
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    public void atualizarStatus(CandidaturaMonitoria candidatura, String status) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("UPDATE candidaturas_monitoria SET status = ? WHERE id = ?");
            comando.setString(1, status);
            comando.setInt(2, candidatura.getId());
            if (comando.executeUpdate() == 0) {
                throw new RegraDeNegocioException("Candidatura nao encontrada no banco.");
            }
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao atualizar a candidatura: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    void removerDaMateria(Materia materia) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("DELETE FROM candidaturas_monitoria WHERE materia_id = ?");
            comando.setInt(1, materia.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao apagar candidaturas: ", erro);
        } finally {
            fechar(conexao);
        }
    }
}
