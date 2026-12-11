package dao;

import excecao.RegraDeNegocioException;
import model.Atividade;
import model.EntregaAtividade;
import model.Estudante;
import model.GrupoEstudo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

// Cada aluno tem uma entrega por atividade; so pode substitui-la antes da avaliacao.
public class AtividadeDao extends AcessoBanco {

    void listar(Connection conexao, HashMap<Integer, GrupoEstudo> grupos, HashMap<Integer, Estudante> estudantes)
            throws SQLException {
        HashMap<Integer, Atividade> atividades = new HashMap<>();
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, grupo_id, titulo, descricao, prazo FROM atividades ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            GrupoEstudo grupo = grupos.get(resultado.getInt("grupo_id"));
            if (grupo != null) {
                Atividade atividade = new Atividade(resultado.getString("titulo"),
                        textoOuVazio(resultado.getString("descricao")), resultado.getDate("prazo"));
                atividade.setId(resultado.getInt("id"));
                grupo.adicionarAtividade(atividade);
                atividades.put(atividade.getId(), atividade);
            }
        }
        resultado.close();
        consulta.close();
        listarEntregas(conexao, atividades, estudantes);
    }

    public void inserir(GrupoEstudo grupo, Atividade atividade) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO atividades (grupo_id, titulo, descricao, prazo) VALUES (?, ?, ?, ?)");
            comando.setInt(1, grupo.getId());
            comando.setString(2, atividade.getTitulo());
            definirTextoOuNulo(comando, 3, atividade.getDescricao());
            definirData(comando, 4, atividade.getPrazo());
            comando.executeUpdate();
            comando.close();
            int idGerado = lerUltimoId(conexao, "atividades");

            conexao.commit();
            gravou = true;
            atividade.setId(idGerado);
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao cadastrar a atividade. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    // Atividade com entregas nao pode ser excluida.
    public void remover(Atividade atividade) {
        Connection conexao = abrirConexao();
        try {
            if (contarPorId(conexao, "SELECT COUNT(*) FROM entregas_atividade WHERE atividade_id = ?", atividade.getId()) > 0) {
                throw new RegraDeNegocioException("A atividade ja tem entregas e nao pode ser removida.");
            }
            PreparedStatement comando = conexao.prepareStatement("DELETE FROM atividades WHERE id = ?");
            comando.setInt(1, atividade.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao remover a atividade: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void registrarEntrega(Atividade atividade, EntregaAtividade entrega) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            if (entrega.getId() == 0) {
                inserirEntrega(conexao, atividade, entrega);
            } else {
                PreparedStatement comando = conexao.prepareStatement(
                        "UPDATE entregas_atividade SET resposta = ?, data_entrega = ? WHERE id = ? AND avaliada = FALSE");
                comando.setString(1, entrega.getResposta());
                definirData(comando, 2, entrega.getDataEntrega());
                comando.setInt(3, entrega.getId());
                int alteradas = comando.executeUpdate();
                comando.close();
                if (alteradas == 0) {
                    throw new RegraDeNegocioException("A entrega ja foi avaliada e nao pode mudar.");
                }
            }
            conexao.commit();
            gravou = true;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao registrar a entrega. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    void removerDoGrupo(GrupoEstudo grupo) {
        Connection conexao = abrirConexao();
        try {
            String[] comandos = {
                "DELETE FROM entregas_atividade WHERE atividade_id IN (SELECT id FROM atividades WHERE grupo_id = ?)",
                "DELETE FROM atividades WHERE grupo_id = ?"
            };
            for (String sql : comandos) {
                PreparedStatement comando = conexao.prepareStatement(sql);
                comando.setInt(1, grupo.getId());
                comando.executeUpdate();
                comando.close();
            }
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao apagar atividades: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void avaliar(EntregaAtividade entrega, int nota, String comentario) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement(
                    "UPDATE entregas_atividade SET avaliada = TRUE, nota = ?, comentario = ? WHERE id = ?");
            comando.setInt(1, nota);
            definirTextoOuNulo(comando, 2, comentario);
            comando.setInt(3, entrega.getId());
            if (comando.executeUpdate() == 0) {
                throw new RegraDeNegocioException("Entrega nao encontrada no banco.");
            }
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao avaliar a entrega: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    private void listarEntregas(Connection conexao, HashMap<Integer, Atividade> atividades,
            HashMap<Integer, Estudante> estudantes) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, atividade_id, estudante_id, resposta, data_entrega, avaliada, nota, comentario "
                        + "FROM entregas_atividade ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Atividade atividade = atividades.get(resultado.getInt("atividade_id"));
            Estudante estudante = estudantes.get(resultado.getInt("estudante_id"));
            if (atividade != null && estudante != null) {
                EntregaAtividade entrega = new EntregaAtividade(estudante, resultado.getString("resposta"),
                        resultado.getDate("data_entrega"));
                entrega.setId(resultado.getInt("id"));
                if (resultado.getBoolean("avaliada")) {
                    entrega.avaliar(resultado.getInt("nota"), textoOuVazio(resultado.getString("comentario")));
                }
                atividade.adicionarEntrega(entrega);
            }
        }
        resultado.close();
        consulta.close();
    }

    private void inserirEntrega(Connection conexao, Atividade atividade, EntregaAtividade entrega) throws SQLException {
        PreparedStatement comando = conexao.prepareStatement(
                "INSERT INTO entregas_atividade (atividade_id, estudante_id, resposta, data_entrega) VALUES (?, ?, ?, ?)");
        comando.setInt(1, atividade.getId());
        comando.setInt(2, entrega.getEstudante().getId());
        comando.setString(3, entrega.getResposta());
        definirData(comando, 4, entrega.getDataEntrega());
        comando.executeUpdate();
        comando.close();
        entrega.setId(lerUltimoId(conexao, "entregas_atividade"));
    }
}
