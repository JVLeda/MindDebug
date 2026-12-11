package controller.aluno;

import controller.ControllerBase;
import dao.BancoDados;
import dao.FeedbackDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import model.Aula;
import model.Feedback;
import model.Permissao;
import model.Usuario;

public class FeedbackController extends ControllerBase {
    private FeedbackDao feedbackDao = new FeedbackDao();

    public FeedbackController(BancoDados banco) {
        super(banco);
    }

    public void registrarFeedback(Usuario usuarioLogado, Aula aula, int nota, String comentario) {
        if (aula == null) {
            throw new DadoInvalidoException("Escolha uma aula.");
        }
        if (usuarioLogado == null || !usuarioLogado.podeRegistrarFeedback()
                || !matrizPermite(usuarioLogado, Permissao.REGISTRAR_FEEDBACK)) {
            throw new AcessoNegadoException("Somente aluno registra feedback.");
        }
        if (!participaDaMateria(usuarioLogado, buscarMateriaDaAula(aula))) {
            throw new AcessoNegadoException("Somente aluno matriculado na disciplina registra feedback.");
        }
        Feedback feedback = usuarioLogado.criarFeedback(validador.nota(nota), comentario);
        feedbackDao.registrar(aula, feedback);
        aula.registrarFeedback(feedback);
    }
}
