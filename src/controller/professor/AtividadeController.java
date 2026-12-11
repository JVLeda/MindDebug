package controller.professor;

import controller.ControllerBase;
import dao.AtividadeDao;
import dao.BancoDados;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Atividade;
import model.EntregaAtividade;
import model.GrupoEstudo;
import model.Materia;
import model.Usuario;

import java.util.Date;

public class AtividadeController extends ControllerBase {
    private AtividadeDao atividadeDao = new AtividadeDao();

    public AtividadeController(BancoDados banco) {
        super(banco);
    }

    public Atividade atribuir(Usuario usuarioLogado, Materia materia, GrupoEstudo grupo, String titulo,
            String descricao, String prazo) {
        exigirProfessorDaMateria(usuarioLogado, materia, "atribuir atividade");
        exigirGrupoDaMateria(materia, grupo);
        String texto = "";
        if (descricao != null) {
            texto = descricao.trim();
        }
        Atividade atividade = new Atividade(validador.texto(titulo, "Titulo da atividade"), texto,
                validador.data(prazo, "Prazo"));
        if (atividade.prazoEncerrado(new Date())) {
            throw new RegraDeNegocioException("O prazo nao pode ser uma data que ja passou.");
        }
        atividadeDao.inserir(grupo, atividade);
        grupo.adicionarAtividade(atividade);
        return atividade;
    }

    // Atividade com entregas nao pode ser excluida.
    public void remover(Usuario usuarioLogado, Materia materia, GrupoEstudo grupo, Atividade atividade) {
        exigirProfessorDaMateria(usuarioLogado, materia, "remover atividade");
        exigirGrupoDaMateria(materia, grupo);
        if (atividade == null || !grupo.getAtividades().contains(atividade)) {
            throw new DadoInvalidoException("Escolha uma atividade do grupo.");
        }
        if (!atividade.getEntregas().isEmpty()) {
            throw new RegraDeNegocioException("A atividade ja tem entregas e nao pode ser removida.");
        }
        atividadeDao.remover(atividade);
        grupo.removerAtividade(atividade);
    }

    public void avaliar(Usuario usuarioLogado, Materia materia, Atividade atividade, EntregaAtividade entrega,
            int nota, String comentario) {
        exigirProfessorDaMateria(usuarioLogado, materia, "avaliar entrega");
        if (atividade == null || entrega == null || !atividade.getEntregas().contains(entrega)) {
            throw new DadoInvalidoException("Escolha uma entrega da atividade.");
        }
        int notaValidada = validador.nota(nota);
        String texto = "";
        if (comentario != null) {
            texto = comentario.trim();
        }
        atividadeDao.avaliar(entrega, notaValidada, texto);
        entrega.avaliar(notaValidada, texto);
    }

    private void exigirGrupoDaMateria(Materia materia, GrupoEstudo grupo) {
        if (grupo == null || !materia.getGrupos().contains(grupo)) {
            throw new DadoInvalidoException("Escolha um grupo de estudo da disciplina.");
        }
    }
}
