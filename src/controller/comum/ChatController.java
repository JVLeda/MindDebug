package controller.comum;

import controller.ControllerBase;
import dao.BancoDados;
import dao.ChatDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Aula;
import model.Chat;
import model.Curso;
import model.GrupoEstudo;
import model.Materia;
import model.Mensagem;
import model.Periodo;
import model.Permissao;
import model.Usuario;

import java.util.ArrayList;

public class ChatController extends ControllerBase {
    private ChatDao chatDao = new ChatDao();

    public ChatController(BancoDados banco) {
        super(banco);
    }

    public void enviarMensagem(Chat chat, Usuario autor, String texto) {
        Mensagem mensagem = new Mensagem(autor, validador.texto(texto, "Mensagem"));
        gravarMensagem(chat, autor, mensagem);
        chat.adicionarMensagem(mensagem);
    }

    public void apagarMensagem(Chat chat, Usuario usuarioLogado, Mensagem mensagem) {
        if (mensagem == null) {
            throw new DadoInvalidoException("Escolha uma mensagem.");
        }
        if (chat == null || !chat.getMensagens().contains(mensagem)) {
            throw new DadoInvalidoException("A mensagem nao pertence a este chat.");
        }
        if (!podeApagarNaMateria(usuarioLogado, mensagem.getAutor(), buscarMateriaDoChat(chat))) {
            throw new AcessoNegadoException("Sem permissao para remover esta mensagem.");
        }
        chatDao.removerMensagem(mensagem);
        chat.apagar(mensagem);
    }

    private void gravarMensagem(Chat chat, Usuario autor, Mensagem mensagem) {
        for (Materia materia : listarTodasAsMaterias()) {
            if (materia.getChatGeral() == chat) {
                exigirAcessoAoChat(autor, materia, false);
                chatDao.enviarNoChatGeral(materia, mensagem);
                return;
            }
            if (materia.getChatEquipe() == chat) {
                exigirAcessoAoChat(autor, materia, true);
                chatDao.enviarNoChatEquipe(materia, mensagem);
                return;
            }
            for (Aula aula : materia.getAulas()) {
                if (aula.getChat() == chat) {
                    exigirAcessoAoChat(autor, materia, false);
                    chatDao.enviarNoChatDaAula(aula, mensagem);
                    return;
                }
            }
            for (GrupoEstudo grupo : materia.getGrupos()) {
                if (grupo.getChat() == chat) {
                    exigirAcessoAoChat(autor, materia, false);
                    if (!grupo.temIntegrante(autor) && !autor.podeGerenciarMateria(materia)) {
                        throw new AcessoNegadoException("So os integrantes do grupo e o professor conversam neste chat.");
                    }
                    chatDao.enviarNoChatDoGrupo(grupo, mensagem);
                    return;
                }
            }
        }
        throw new RegraDeNegocioException("Chat nao encontrado.");
    }

    private ArrayList<Materia> listarTodasAsMaterias() {
        ArrayList<Materia> materias = new ArrayList<>();
        for (Curso curso : banco.getCursos()) {
            for (Periodo periodo : curso.getPeriodos()) {
                materias.addAll(periodo.getMaterias());
            }
        }
        return materias;
    }

    // RN01J: administrador acompanha os chats; os demais precisam de vinculo.
    private void exigirAcessoAoChat(Usuario usuario, Materia materia, boolean equipe) {
        if (usuario != null && usuario.podeGerenciarEstrutura()
                && matrizPermite(usuario, Permissao.GERENCIAR_ESTRUTURA)) {
            return;
        }
        boolean temVinculo;
        if (equipe) {
            temVinculo = atuaNaMateria(usuario, materia);
        } else {
            temVinculo = participaDaMateria(usuario, materia);
        }
        if (!temVinculo) {
            negarAcesso("enviar mensagem neste chat");
        }
    }

    private Materia buscarMateriaDoChat(Chat chat) {
        for (Materia materia : listarTodasAsMaterias()) {
            if (materia.getChatGeral() == chat || materia.getChatEquipe() == chat) {
                return materia;
            }
            for (Aula aula : materia.getAulas()) {
                if (aula.getChat() == chat) {
                    return materia;
                }
            }
            for (GrupoEstudo grupo : materia.getGrupos()) {
                if (grupo.getChat() == chat) {
                    return materia;
                }
            }
        }
        return null;
    }
}
