package dao;

import excecao.RegraDeNegocioException;
import model.Aula;
import model.Chat;
import model.GrupoEstudo;
import model.Materia;
import model.Mensagem;
import model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;

public class ChatDao extends AcessoBanco {
    // Trechos de WHERE que escolhem o chat; o parametro e o id da materia ou da aula.
    private static final String CHAT_GERAL = "c.materia_id = ? AND c.tipo = 'GERAL'";
    private static final String CHAT_EQUIPE = "c.materia_id = ? AND c.tipo = 'EQUIPE'";
    private static final String CHAT_DA_AULA = "c.aula_id = ?";
    private static final String CHAT_DO_GRUPO = "c.grupo_id = ?";

    public ArrayList<Mensagem> listarDoChatGeral(Materia materia) {
        return listarMensagens(CHAT_GERAL, materia.getId());
    }

    public ArrayList<Mensagem> listarDoChatEquipe(Materia materia) {
        return listarMensagens(CHAT_EQUIPE, materia.getId());
    }

    public ArrayList<Mensagem> listarDoChatDaAula(Aula aula) {
        return listarMensagens(CHAT_DA_AULA, aula.getId());
    }

    HashMap<Integer, Chat> listarChats(Connection conexao, HashMap<Integer, Materia> materias,
            HashMap<Integer, Aula> aulas, HashMap<Integer, GrupoEstudo> grupos) throws SQLException {
        HashMap<Integer, Chat> mapa = new HashMap<>();
        PreparedStatement consulta = conexao.prepareStatement("SELECT id, tipo, materia_id, aula_id, grupo_id FROM chats");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            String tipo = resultado.getString("tipo");
            Materia materia = materias.get(resultado.getInt("materia_id"));
            Aula aula = aulas.get(resultado.getInt("aula_id"));
            GrupoEstudo grupo = grupos.get(resultado.getInt("grupo_id"));
            Chat chat = null;
            if ("GERAL".equals(tipo) && materia != null) {
                chat = materia.getChatGeral();
            } else if ("EQUIPE".equals(tipo) && materia != null) {
                chat = materia.getChatEquipe();
            } else if ("AULA".equals(tipo) && aula != null) {
                chat = aula.getChat();
            } else if ("GRUPO".equals(tipo) && grupo != null) {
                chat = grupo.getChat();
            }
            if (chat != null) {
                mapa.put(resultado.getInt("id"), chat);
            }
        }
        resultado.close();
        consulta.close();
        return mapa;
    }

    void listarMensagens(Connection conexao, HashMap<Integer, Chat> chats, HashMap<Integer, Usuario> usuarios)
            throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement(
                "SELECT id, chat_id, autor_id, texto, data_envio, hora_envio FROM mensagens ORDER BY id");
        ResultSet resultado = consulta.executeQuery();
        while (resultado.next()) {
            Chat chat = chats.get(resultado.getInt("chat_id"));
            Usuario autor = usuarios.get(resultado.getInt("autor_id"));
            if (chat != null && autor != null) {
                chat.adicionarMensagem(criarMensagem(resultado, autor));
            }
        }
        resultado.close();
        consulta.close();
    }

    public void enviarNoChatGeral(Materia materia, Mensagem mensagem) {
        enviar(CHAT_GERAL, materia.getId(), mensagem);
    }

    public void enviarNoChatEquipe(Materia materia, Mensagem mensagem) {
        enviar(CHAT_EQUIPE, materia.getId(), mensagem);
    }

    public void enviarNoChatDaAula(Aula aula, Mensagem mensagem) {
        enviar(CHAT_DA_AULA, aula.getId(), mensagem);
    }

    public void enviarNoChatDoGrupo(GrupoEstudo grupo, Mensagem mensagem) {
        enviar(CHAT_DO_GRUPO, grupo.getId(), mensagem);
    }

    void criarChatDoGrupo(Connection conexao, int grupoId) throws SQLException {
        PreparedStatement comando = conexao.prepareStatement("INSERT INTO chats (tipo, grupo_id) VALUES ('GRUPO', ?)");
        comando.setInt(1, grupoId);
        comando.executeUpdate();
        comando.close();
    }

    void apagarChatDoGrupo(Connection conexao, int grupoId) throws SQLException {
        String[] comandos = {
            "DELETE FROM mensagens WHERE chat_id IN (SELECT id FROM chats WHERE grupo_id = ?)",
            "DELETE FROM chats WHERE grupo_id = ?"
        };
        for (String sql : comandos) {
            PreparedStatement comando = conexao.prepareStatement(sql);
            comando.setInt(1, grupoId);
            comando.executeUpdate();
            comando.close();
        }
    }

    public void removerMensagem(Mensagem mensagem) {
        Connection conexao = abrirConexao();
        try {
            PreparedStatement comando = conexao.prepareStatement("DELETE FROM mensagens WHERE id = ?");
            comando.setInt(1, mensagem.getId());
            comando.executeUpdate();
            comando.close();
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao remover a mensagem: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    void inserirTodos(Connection conexao, ArrayList<Materia> materias) throws SQLException {
        int chatId = 1;
        for (Materia materia : materias) {
            inserirChat(conexao, chatId, "GERAL", materia.getId(), 0, 0, materia.getChatGeral());
            chatId++;
            inserirChat(conexao, chatId, "EQUIPE", materia.getId(), 0, 0, materia.getChatEquipe());
            chatId++;
            for (Aula aula : materia.getAulas()) {
                inserirChat(conexao, chatId, "AULA", 0, aula.getId(), 0, aula.getChat());
                chatId++;
            }
            for (GrupoEstudo grupo : materia.getGrupos()) {
                inserirChat(conexao, chatId, "GRUPO", 0, 0, grupo.getId(), grupo.getChat());
                chatId++;
            }
        }
    }

    private ArrayList<Mensagem> listarMensagens(String filtro, int id) {
        HashMap<Integer, Usuario> usuarios = new UsuarioDao().usuariosPorId();
        Connection conexao = abrirConexao();
        try {
            PreparedStatement consulta = conexao.prepareStatement(
                    "SELECT m.id, m.autor_id, m.texto, m.data_envio, m.hora_envio "
                            + "FROM mensagens m JOIN chats c ON c.id = m.chat_id WHERE " + filtro + " ORDER BY m.id");
            consulta.setInt(1, id);
            ResultSet resultado = consulta.executeQuery();
            ArrayList<Mensagem> mensagens = new ArrayList<>();
            while (resultado.next()) {
                mensagens.add(criarMensagem(resultado, usuarios.get(resultado.getInt("autor_id"))));
            }
            resultado.close();
            consulta.close();
            return mensagens;
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao consultar mensagens: ", erro);
        } finally {
            fechar(conexao);
        }
    }

    private Mensagem criarMensagem(ResultSet resultado, Usuario autor) throws SQLException {
        Mensagem mensagem = new Mensagem(
                autor,
                resultado.getString("texto"),
                resultado.getDate("data_envio"),
                resultado.getString("hora_envio")
        );
        mensagem.setId(resultado.getInt("id"));
        return mensagem;
    }

    private void enviar(String filtro, int id, Mensagem mensagem) {
        Connection conexao = abrirConexao();
        boolean gravou = false;
        try {
            conexao.setAutoCommit(false);
            int chatId = buscarIdDoChat(conexao, filtro, id);
            inserirMensagem(conexao, chatId, mensagem, false);
            int idGerado = lerUltimoId(conexao, "mensagens");

            conexao.commit();
            gravou = true;
            mensagem.setId(idGerado);
        } catch (SQLException erro) {
            throw erroDePersistencia("Erro ao enviar a mensagem. Nada foi gravado. Detalhe: ", erro);
        } finally {
            encerrarTransacao(conexao, gravou);
        }
    }

    private void inserirChat(Connection conexao, int chatId, String tipo, int materiaId, int aulaId, int grupoId,
            Chat chat) throws SQLException {
        PreparedStatement comando = conexao.prepareStatement(
                "INSERT INTO chats (id, tipo, materia_id, aula_id, grupo_id) VALUES (?, ?, ?, ?, ?)");
        comando.setInt(1, chatId);
        comando.setString(2, tipo);
        definirInteiroOuNulo(comando, 3, materiaId);
        definirInteiroOuNulo(comando, 4, aulaId);
        definirInteiroOuNulo(comando, 5, grupoId);
        comando.executeUpdate();
        comando.close();

        for (Mensagem mensagem : chat.getMensagens()) {
            inserirMensagem(conexao, chatId, mensagem, true);
        }
    }

    private void inserirMensagem(Connection conexao, int chatId, Mensagem mensagem, boolean comId) throws SQLException {
        PreparedStatement comando;
        int posicao = 1;
        if (comId) {
            comando = conexao.prepareStatement(
                    "INSERT INTO mensagens (id, chat_id, autor_id, texto, data_envio, hora_envio) VALUES (?, ?, ?, ?, ?, ?)");
            comando.setInt(posicao, mensagem.getId());
            posicao++;
        } else {
            comando = conexao.prepareStatement(
                    "INSERT INTO mensagens (chat_id, autor_id, texto, data_envio, hora_envio) VALUES (?, ?, ?, ?, ?)");
        }
        comando.setInt(posicao, chatId);
        comando.setInt(posicao + 1, mensagem.getAutor().getId());
        comando.setString(posicao + 2, mensagem.getTexto());
        definirData(comando, posicao + 3, mensagem.getData());
        comando.setString(posicao + 4, mensagem.getHora());
        comando.executeUpdate();
        comando.close();
    }

    private int buscarIdDoChat(Connection conexao, String filtro, int id) throws SQLException {
        PreparedStatement consulta = conexao.prepareStatement("SELECT c.id FROM chats c WHERE " + filtro);
        consulta.setInt(1, id);
        ResultSet resultado = consulta.executeQuery();
        int chatId = 0;
        if (resultado.next()) {
            chatId = resultado.getInt("id");
        }
        resultado.close();
        consulta.close();
        if (chatId == 0) {
            throw new RegraDeNegocioException("Chat nao encontrado no banco.");
        }
        return chatId;
    }
}
