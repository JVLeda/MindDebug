package controller.aluno;

import controller.ControllerBase;
import dao.AtividadeDao;
import dao.BancoDados;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Atividade;
import model.EntregaAtividade;
import model.Estudante;
import model.GrupoEstudo;
import model.Materia;
import model.Usuario;

import java.util.ArrayList;
import java.util.Date;

public class EntregaController extends ControllerBase {
    private AtividadeDao atividadeDao = new AtividadeDao();

    public EntregaController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<GrupoEstudo> listarMeusGrupos(Usuario usuarioLogado, Materia materia) {
        ArrayList<GrupoEstudo> grupos = new ArrayList<>();
        if (materia == null) {
            return grupos;
        }
        for (GrupoEstudo grupo : materia.getGrupos()) {
            if (buscarAlunoDoGrupo(grupo, usuarioLogado) != null) {
                grupos.add(grupo);
            }
        }
        return grupos;
    }

    public EntregaAtividade entregar(Usuario usuarioLogado, Materia materia, GrupoEstudo grupo, Atividade atividade,
            String resposta) {
        if (materia == null || grupo == null || !materia.getGrupos().contains(grupo)) {
            throw new DadoInvalidoException("Escolha um grupo da disciplina.");
        }
        Estudante aluno = buscarAlunoDoGrupo(grupo, usuarioLogado);
        if (aluno == null) {
            throw new AcessoNegadoException("So os alunos do grupo entregam as atividades dele.");
        }
        if (atividade == null || !grupo.getAtividades().contains(atividade)) {
            throw new DadoInvalidoException("Escolha uma atividade do grupo.");
        }
        String texto = validador.texto(resposta, "Resposta");
        Date hoje = new Date();
        if (atividade.prazoEncerrado(hoje)) {
            throw new RegraDeNegocioException("O prazo desta atividade ja terminou.");
        }

        EntregaAtividade anterior = atividade.buscarEntregaDe(aluno);
        if (anterior == null) {
            EntregaAtividade entrega = new EntregaAtividade(aluno, texto, hoje);
            atividadeDao.registrarEntrega(atividade, entrega);
            atividade.adicionarEntrega(entrega);
            return entrega;
        }
        if (anterior.isAvaliada()) {
            throw new RegraDeNegocioException("A entrega ja foi avaliada e nao pode mudar.");
        }
        EntregaAtividade nova = new EntregaAtividade(aluno, texto, hoje);
        nova.setId(anterior.getId());
        atividadeDao.registrarEntrega(atividade, nova);
        anterior.substituirResposta(texto, hoje);
        return anterior;
    }

    private Estudante buscarAlunoDoGrupo(GrupoEstudo grupo, Usuario usuario) {
        for (Estudante estudante : grupo.getEstudantes()) {
            if (estudante.ehOMesmoUsuario(usuario)) {
                return estudante;
            }
        }
        return null;
    }
}
