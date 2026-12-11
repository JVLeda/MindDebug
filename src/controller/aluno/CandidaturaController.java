package controller.aluno;

import controller.ControllerBase;
import dao.BancoDados;
import dao.CandidaturaDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.CandidaturaMonitoria;
import model.Estudante;
import model.Materia;
import model.Usuario;

import java.util.ArrayList;
import java.util.Date;

public class CandidaturaController extends ControllerBase {
    private CandidaturaDao candidaturaDao = new CandidaturaDao();

    public CandidaturaController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<CandidaturaMonitoria> listarMinhas(Usuario usuarioLogado, Materia materia) {
        ArrayList<CandidaturaMonitoria> minhas = new ArrayList<>();
        if (materia == null) {
            return minhas;
        }
        for (CandidaturaMonitoria candidatura : materia.getCandidaturas()) {
            if (candidatura.getEstudante().ehOMesmoUsuario(usuarioLogado)) {
                minhas.add(candidatura);
            }
        }
        return minhas;
    }

    public CandidaturaMonitoria candidatar(Usuario usuarioLogado, Materia materia, String motivacao) {
        if (materia == null) {
            throw new DadoInvalidoException("Abra uma disciplina.");
        }
        Estudante aluno = buscarAlunoDaMateria(materia, usuarioLogado);
        if (aluno == null) {
            throw new AcessoNegadoException("So alunos da disciplina se candidatam a monitor dela.");
        }
        String texto = validador.texto(motivacao, "Motivacao");
        for (CandidaturaMonitoria candidatura : listarMinhas(usuarioLogado, materia)) {
            if (candidatura.isPendente()) {
                throw new RegraDeNegocioException("Voce ja tem uma candidatura aguardando resposta nesta disciplina.");
            }
        }
        CandidaturaMonitoria candidatura = new CandidaturaMonitoria(aluno, materia, texto, new Date());
        candidaturaDao.inserir(candidatura);
        materia.adicionarCandidatura(candidatura);
        return candidatura;
    }

    public void avaliar(Usuario usuarioLogado, Materia materia, CandidaturaMonitoria candidatura, boolean aprovar) {
        exigirProfessorDaMateriaOuAdministrador(usuarioLogado, materia, "avaliar candidatura");
        if (candidatura == null || !materia.getCandidaturas().contains(candidatura)) {
            throw new DadoInvalidoException("Escolha uma candidatura da disciplina.");
        }
        if (!candidatura.isPendente()) {
            throw new RegraDeNegocioException("Esta candidatura ja foi respondida.");
        }
        String status = CandidaturaMonitoria.RECUSADA;
        if (aprovar) {
            status = CandidaturaMonitoria.APROVADA;
        }
        candidaturaDao.atualizarStatus(candidatura, status);
        candidatura.definirStatus(status);
        registrarAuditoria(usuarioLogado, "Responder candidatura a monitoria",
                candidatura.getEstudante().getNome() + " em " + materia.getNome() + ": " + status);
    }

    private Estudante buscarAlunoDaMateria(Materia materia, Usuario usuario) {
        for (Estudante estudante : materia.getEstudantes()) {
            if (estudante.ehOMesmoUsuario(usuario)) {
                return estudante;
            }
        }
        return null;
    }
}
