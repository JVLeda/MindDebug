package dao;

import excecao.RegraDeNegocioException;
import model.AlternativaItem;
import model.CriterioRubrica;
import model.Estudante;
import model.FinalidadeSimulado;
import model.ItemAvaliacao;
import model.Materia;
import model.Participacao;
import model.PercepcaoSimulado;
import model.RespostaDiscursiva;
import model.RespostaObjetiva;
import model.Simulado;
import model.SituacaoSimulado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;

public class SimuladoDao extends AcessoBanco {

    // POO, atividade da aula 9: leitura da situacao persistida para o controller.
    public SituacaoSimulado buscarSituacao(Simulado simulado) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement("SELECT situacao FROM simulados WHERE id = ?");
            try {
                consulta.setInt(1, simulado.getId());
                ResultSet resultado = consulta.executeQuery();
                try {
                    if (resultado.next()) {
                        return SituacaoSimulado.buscarPorNome(resultado.getString("situacao"));
                    }
                    return null;
                } finally {
                    resultado.close();
                }
            } finally {
                consulta.close();
            }
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao consultar a situacao do simulado: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    HashMap<Integer, Simulado> listar(Connection conexao, HashMap<Integer, Materia> materias,
            HashMap<Integer, ItemAvaliacao> itens, HashMap<Integer, AlternativaItem> alternativas,
            HashMap<Integer, Estudante> estudantes) throws SQLException {
        HashMap<Integer, Simulado> simulados = new HashMap<>();
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, materia_id, titulo, finalidade, situacao, data_criacao FROM simulados ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Materia materia = materias.get(resultado.getInt("materia_id"));
            if (materia != null) {
                Simulado simulado = new Simulado(resultado.getString("titulo"),
                        FinalidadeSimulado.buscarPorNome(resultado.getString("finalidade")), resultado.getDate("data_criacao"));
                simulado.setId(resultado.getInt("id"));
                simulado.definirSituacao(SituacaoSimulado.buscarPorNome(resultado.getString("situacao")));
                materia.getSimulados().add(simulado);
                simulados.put(simulado.getId(), simulado);
            }
        }
        resultado.close();
        consulta.close();

        consulta = conexao.prepareStatement("SELECT simulado_id, item_id FROM questoes_simulado ORDER BY simulado_id, ordem");
        resultado = consulta.executeQuery();
        while (resultado.next()) {
            Simulado simulado = simulados.get(resultado.getInt("simulado_id"));
            ItemAvaliacao item = itens.get(resultado.getInt("item_id"));
            if (simulado != null && item != null) {
                simulado.carregarItem(item);
            }
        }
        resultado.close();
        consulta.close();

        HashMap<Integer, Participacao> participacoes = listarParticipacoes(conexao, simulados, estudantes);
        listarRespostas(conexao, participacoes, itens, alternativas);
        listarPercepcoes(conexao, simulados);
        return simulados;
    }

    public void inserir(Materia materia, Simulado simulado) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO simulados (materia_id, titulo, finalidade, situacao, data_criacao) VALUES (?, ?, ?, ?, ?)");
            comando.setInt(1, materia.getId());
            comando.setString(2, simulado.getTitulo());
            comando.setString(3, simulado.getFinalidade().getNome());
            comando.setString(4, simulado.getSituacao().getNome());
            definirData(comando, 5, simulado.getDataCriacao());
            comando.executeUpdate();
            comando.close();
            int idGerado = lerUltimoId(conexao, "simulados");
            conexao.commit();
            gravou = true;
            simulado.setId(idGerado);
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao criar o simulado. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    // Sem questoes, MAX retorna nulo e getInt retorna zero.
    public void adicionarQuestao(Simulado simulado, ItemAvaliacao item) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement(
                    "SELECT MAX(ordem) FROM questoes_simulado WHERE simulado_id = ?");
            consulta.setInt(1, simulado.getId());
            int proxima = contar(consulta) + 1;
            PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO questoes_simulado (simulado_id, item_id, ordem) VALUES (?, ?, ?)");
            comando.setInt(1, simulado.getId());
            comando.setInt(2, item.getId());
            comando.setInt(3, proxima);
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao colocar a questao no simulado: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void removerQuestao(Simulado simulado, ItemAvaliacao item) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement(
                    "DELETE FROM questoes_simulado WHERE simulado_id = ? AND item_id = ?");
            comando.setInt(1, simulado.getId());
            comando.setInt(2, item.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao retirar a questao do simulado: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void atualizarSituacao(Simulado simulado, SituacaoSimulado situacao) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("UPDATE simulados SET situacao = ? WHERE id = ?");
            comando.setString(1, situacao.getNome());
            comando.setInt(2, simulado.getId());
            if (comando.executeUpdate() == 0) {
                throw new RegraDeNegocioException("Simulado nao encontrado no banco.");
            }
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao mudar a situacao do simulado: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void iniciarParticipacao(Participacao participacao) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement comando = conexao.prepareStatement(
                    "INSERT INTO participacoes_simulado (simulado_id, estudante_id, data_inicio) VALUES (?, ?, ?)");
            comando.setInt(1, participacao.getSimulado().getId());
            comando.setInt(2, participacao.getEstudante().getId());
            definirData(comando, 3, participacao.getDataInicio());
            comando.executeUpdate();
            comando.close();
            int idGerado = lerUltimoId(conexao, "participacoes_simulado");
            conexao.commit();
            gravou = true;
            participacao.setId(idGerado);
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao iniciar o simulado: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    public void registrarRespostaObjetiva(Participacao participacao, ItemAvaliacao item, AlternativaItem alternativa) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement(
                    "UPDATE respostas_objetivas SET alternativa_id = ? WHERE participacao_id = ? AND item_id = ?");
            comando.setInt(1, alternativa.getId());
            comando.setInt(2, participacao.getId());
            comando.setInt(3, item.getId());
            int alteradas = comando.executeUpdate();
            comando.close();
            if (alteradas == 0) {
                PreparedStatement insercao = conexao.prepareStatement(
                        "INSERT INTO respostas_objetivas (participacao_id, item_id, alternativa_id) VALUES (?, ?, ?)");
                insercao.setInt(1, participacao.getId());
                insercao.setInt(2, item.getId());
                insercao.setInt(3, alternativa.getId());
                insercao.executeUpdate();
                insercao.close();
            }
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao gravar a resposta: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void registrarRespostaDiscursiva(Participacao participacao, RespostaDiscursiva resposta) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement(
                    "UPDATE respostas_discursivas SET texto = ? WHERE participacao_id = ? AND item_id = ?");
            comando.setString(1, resposta.getTexto());
            comando.setInt(2, participacao.getId());
            comando.setInt(3, resposta.getItem().getId());
            int alteradas = comando.executeUpdate();
            comando.close();
            if (alteradas == 0) {
                PreparedStatement insercao = conexao.prepareStatement(
                        "INSERT INTO respostas_discursivas (participacao_id, item_id, texto) VALUES (?, ?, ?)");
                insercao.setInt(1, participacao.getId());
                insercao.setInt(2, resposta.getItem().getId());
                insercao.setString(3, resposta.getTexto());
                insercao.executeUpdate();
                insercao.close();
                resposta.setId(lerUltimoId(conexao, "respostas_discursivas"));
            }
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao gravar a resposta: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void finalizar(Participacao participacao) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("UPDATE participacoes_simulado SET finalizada = TRUE WHERE id = ?");
            comando.setInt(1, participacao.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao finalizar o simulado: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    public void corrigirDiscursiva(RespostaDiscursiva resposta, HashMap<CriterioRubrica, Integer> notas, String comentario) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement limpar = conexao.prepareStatement("DELETE FROM notas_criterio WHERE resposta_id = ?");
            limpar.setInt(1, resposta.getId());
            limpar.executeUpdate();
            limpar.close();
            for (CriterioRubrica criterio : CriterioRubrica.values()) {
                PreparedStatement insercao = conexao.prepareStatement(
                        "INSERT INTO notas_criterio (resposta_id, criterio, nota) VALUES (?, ?, ?)");
                insercao.setInt(1, resposta.getId());
                insercao.setString(2, criterio.getCodigo());
                insercao.setInt(3, notas.get(criterio));
                insercao.executeUpdate();
                insercao.close();
            }
            PreparedStatement comando = conexao.prepareStatement(
                    "UPDATE respostas_discursivas SET corrigida = TRUE, comentario = ? WHERE id = ?");
            definirTextoOuNulo(comando, 1, comentario);
            comando.setInt(2, resposta.getId());
            comando.executeUpdate();
            comando.close();
            conexao.commit();
            gravou = true;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao gravar a correcao. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    // A percepcao e anonima; a participacao registra que o aluno ja respondeu.
    public void registrarPercepcao(Participacao participacao, PercepcaoSimulado percepcao) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            PreparedStatement insercao = conexao.prepareStatement(
                    "INSERT INTO percepcoes_simulado (simulado_id, dificuldade, tempo_suficiente, preparo, comentario) "
                            + "VALUES (?, ?, ?, ?, ?)");
            insercao.setInt(1, participacao.getSimulado().getId());
            insercao.setInt(2, percepcao.getDificuldade());
            insercao.setBoolean(3, percepcao.isTempoSuficiente());
            insercao.setInt(4, percepcao.getPreparo());
            definirTextoOuNulo(insercao, 5, percepcao.getComentario());
            insercao.executeUpdate();
            insercao.close();
            int idGerado = lerUltimoId(conexao, "percepcoes_simulado");
            PreparedStatement comando = conexao.prepareStatement(
                    "UPDATE participacoes_simulado SET percepcao_enviada = TRUE WHERE id = ?");
            comando.setInt(1, participacao.getId());
            comando.executeUpdate();
            comando.close();
            conexao.commit();
            gravou = true;
            percepcao.setId(idGerado);
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao gravar a percepcao. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    void removerDaMateria(Materia materia) {
        Connection conexao = abrirConexao();
        try {
            String participacoes = "SELECT p.id FROM participacoes_simulado p JOIN simulados s ON s.id = p.simulado_id "
                    + "WHERE s.materia_id = ?";
            String[] comandos = {
                "DELETE FROM notas_criterio WHERE resposta_id IN (SELECT r.id FROM respostas_discursivas r WHERE r.participacao_id IN ("
                        + participacoes + "))",
                "DELETE FROM respostas_discursivas WHERE participacao_id IN (" + participacoes + ")",
                "DELETE FROM respostas_objetivas WHERE participacao_id IN (" + participacoes + ")",
                "DELETE FROM participacoes_simulado WHERE simulado_id IN (SELECT id FROM simulados WHERE materia_id = ?)",
                "DELETE FROM percepcoes_simulado WHERE simulado_id IN (SELECT id FROM simulados WHERE materia_id = ?)",
                "DELETE FROM questoes_simulado WHERE simulado_id IN (SELECT id FROM simulados WHERE materia_id = ?)",
                "DELETE FROM simulados WHERE materia_id = ?",
                "DELETE FROM alternativas_item WHERE item_id IN (SELECT id FROM itens_avaliacao WHERE materia_id = ?)",
                "DELETE FROM itens_avaliacao WHERE materia_id = ?"
            };
            for (String sql : comandos) {
                PreparedStatement comando = conexao.prepareStatement(sql);
                comando.setInt(1, materia.getId());
                comando.executeUpdate();
                comando.close();
            }
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao apagar os simulados: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    private HashMap<Integer, Participacao> listarParticipacoes(Connection conexao, HashMap<Integer, Simulado> simulados,
            HashMap<Integer, Estudante> estudantes) throws SQLException {
        HashMap<Integer, Participacao> participacoes = new HashMap<>();
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, simulado_id, estudante_id, data_inicio, finalizada, percepcao_enviada "
                        + "FROM participacoes_simulado ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Simulado simulado = simulados.get(resultado.getInt("simulado_id"));
            Estudante estudante = estudantes.get(resultado.getInt("estudante_id"));
            if (simulado != null && estudante != null) {
                Participacao participacao = new Participacao(simulado, estudante, resultado.getDate("data_inicio"));
                participacao.setId(resultado.getInt("id"));
                if (resultado.getBoolean("finalizada")) {
                    participacao.marcarFinalizada();
                }
                if (resultado.getBoolean("percepcao_enviada")) {
                    participacao.marcarPercepcaoEnviada();
                }
                simulado.adicionarParticipacao(participacao);
                participacoes.put(participacao.getId(), participacao);
            }
        }
        resultado.close();
        consulta.close();
        return participacoes;
    }

    private void listarRespostas(Connection conexao, HashMap<Integer, Participacao> participacoes,
            HashMap<Integer, ItemAvaliacao> itens, HashMap<Integer, AlternativaItem> alternativas) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT participacao_id, item_id, alternativa_id FROM respostas_objetivas");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Participacao participacao = participacoes.get(resultado.getInt("participacao_id"));
            ItemAvaliacao item = itens.get(resultado.getInt("item_id"));
            AlternativaItem alternativa = alternativas.get(resultado.getInt("alternativa_id"));
            if (participacao != null && item != null && alternativa != null) {
                participacao.carregarResposta(new RespostaObjetiva(item, alternativa));
            }
        }
        resultado.close();
        consulta.close();

        HashMap<Integer, RespostaDiscursiva> discursivas = new HashMap<>();
        HashMap<Integer, String> comentarios = new HashMap<>();
        consulta = conexao.prepareStatement(
                "SELECT id, participacao_id, item_id, texto, corrigida, comentario FROM respostas_discursivas ORDER BY id");
        resultado = consulta.executeQuery();
        while (resultado.next()) {
            Participacao participacao = participacoes.get(resultado.getInt("participacao_id"));
            ItemAvaliacao item = itens.get(resultado.getInt("item_id"));
            if (participacao != null && item != null) {
                RespostaDiscursiva resposta = new RespostaDiscursiva(item, resultado.getString("texto"));
                resposta.setId(resultado.getInt("id"));
                participacao.carregarResposta(resposta);
                if (resultado.getBoolean("corrigida")) {
                    discursivas.put(resposta.getId(), resposta);
                    comentarios.put(resposta.getId(), textoOuVazio(resultado.getString("comentario")));
                }
            }
        }
        resultado.close();
        consulta.close();
        listarNotasDaCorrecao(conexao, discursivas, comentarios);
    }

    private void listarNotasDaCorrecao(Connection conexao, HashMap<Integer, RespostaDiscursiva> discursivas,
            HashMap<Integer, String> comentarios) throws SQLException {
        HashMap<Integer, HashMap<CriterioRubrica, Integer>> notas = new HashMap<>();
        PreparedStatement consulta = conexao.prepareStatement("SELECT resposta_id, criterio, nota FROM notas_criterio");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            int respostaId = resultado.getInt("resposta_id");
            if (!notas.containsKey(respostaId)) {
                notas.put(respostaId, new HashMap<CriterioRubrica, Integer>());
            }
            notas.get(respostaId).put(CriterioRubrica.buscarPorCodigo(resultado.getString("criterio")), resultado.getInt("nota"));
        }
        resultado.close();
        consulta.close();
        for (Integer respostaId : discursivas.keySet()) {
            HashMap<CriterioRubrica, Integer> daResposta = notas.get(respostaId);
            if (daResposta == null) {
                daResposta = new HashMap<>();
            }
            discursivas.get(respostaId).corrigir(daResposta, comentarios.get(respostaId));
        }
    }

    private void listarPercepcoes(Connection conexao, HashMap<Integer, Simulado> simulados) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, simulado_id, dificuldade, tempo_suficiente, preparo, comentario FROM percepcoes_simulado ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Simulado simulado = simulados.get(resultado.getInt("simulado_id"));
            if (simulado != null) {
                PercepcaoSimulado percepcao = new PercepcaoSimulado(resultado.getInt("dificuldade"),
                        resultado.getBoolean("tempo_suficiente"), resultado.getInt("preparo"),
                        textoOuVazio(resultado.getString("comentario")));
                percepcao.setId(resultado.getInt("id"));
                simulado.adicionarPercepcao(percepcao);
            }
        }
        resultado.close();
        consulta.close();
    }
}
