package controller.professor;

import controller.ControllerBase;
import dao.BancoDados;
import dao.SimuladoDao;
import excecao.DadoInvalidoException;
import excecao.MindDebugException;
import excecao.RegraDeNegocioException;
import model.CriterioRubrica;
import model.FinalidadeSimulado;
import model.ItemAvaliacao;
import model.Materia;
import model.Participacao;
import model.RespostaDiscursiva;
import model.Simulado;
import model.SituacaoSimulado;
import model.Usuario;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;

public class SimuladoController extends ControllerBase {
    private SimuladoDao simuladoDao = new SimuladoDao();

    public SimuladoController(BancoDados banco) {
        super(banco);
    }

    public Simulado criarSimulado(Usuario usuarioLogado, Materia materia, String titulo, FinalidadeSimulado finalidade) {
        exigirProfessorDaMateria(usuarioLogado, materia, "criar simulado");
        if (finalidade == null) {
            throw new DadoInvalidoException("Escolha a finalidade do simulado.");
        }
        String tituloValidado = validador.texto(titulo, "Titulo do simulado");
        for (Simulado existente : materia.getSimulados()) {
            if (existente.getTitulo().equalsIgnoreCase(tituloValidado)) {
                throw new RegraDeNegocioException("Ja existe um simulado com este titulo.");
            }
        }
        Simulado simulado = new Simulado(tituloValidado, finalidade, new Date());
        simuladoDao.inserir(materia, simulado);
        materia.getSimulados().add(simulado);
        return simulado;
    }

    public ArrayList<ItemAvaliacao> listarQuestoesDisponiveis(Materia materia, Simulado simulado) {
        ArrayList<ItemAvaliacao> lista = new ArrayList<>();
        for (ItemAvaliacao item : materia.getItens()) {
            if (item.isAprovado() && !simulado.getItens().contains(item)
                    && new BancoDeQuestoesController(banco).itemDaArea(materia, item)) {
                lista.add(item);
            }
        }
        return lista;
    }

    public void adicionarQuestao(Usuario usuarioLogado, Materia materia, Simulado simulado, ItemAvaliacao item) {
        exigirSimuladoDaMateria(usuarioLogado, materia, simulado, "montar simulado");
        if (item == null || !materia.getItens().contains(item)) {
            throw new DadoInvalidoException("Escolha uma questao do banco da disciplina.");
        }
        new BancoDeQuestoesController(banco).exigirArea(materia, item.getCompetencia(), item.getObjeto());
        simulado.adicionarItem(item);
        try {
            simuladoDao.adicionarQuestao(simulado, item);
        } catch (MindDebugException erro) {
            simulado.removerItem(item);
            throw erro;
        }
    }

    public void removerQuestao(Usuario usuarioLogado, Materia materia, Simulado simulado, ItemAvaliacao item) {
        exigirSimuladoDaMateria(usuarioLogado, materia, simulado, "montar simulado");
        if (item == null || !simulado.getItens().contains(item)) {
            throw new DadoInvalidoException("Escolha uma questao do simulado.");
        }
        if (!simulado.isRascunho()) {
            throw new RegraDeNegocioException("O simulado ja foi publicado: as questoes nao mudam mais.");
        }
        simuladoDao.removerQuestao(simulado, item);
        simulado.removerItem(item);
    }

    public void publicar(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirSimuladoDaMateria(usuarioLogado, materia, simulado, "publicar simulado");
        for (ItemAvaliacao item : simulado.getItens()) {
            new BancoDeQuestoesController(banco).exigirArea(materia, item.getCompetencia(), item.getObjeto());
        }
        simulado.publicar();
        try {
            simuladoDao.atualizarSituacao(simulado, SituacaoSimulado.PUBLICADO);
        } catch (MindDebugException erro) {
            simulado.definirSituacao(SituacaoSimulado.RASCUNHO);
            throw erro;
        }
    }

    public void encerrar(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirSimuladoDaMateria(usuarioLogado, materia, simulado, "encerrar simulado");
        simulado.encerrar();
        try {
            simuladoDao.atualizarSituacao(simulado, SituacaoSimulado.ENCERRADO);
        } catch (MindDebugException erro) {
            simulado.definirSituacao(SituacaoSimulado.PUBLICADO);
            throw erro;
        }
    }

    public ArrayList<RespostaDiscursiva> listarDiscursivasParaCorrigir(Usuario usuarioLogado, Materia materia,
            Simulado simulado) {
        exigirSimuladoDaMateria(usuarioLogado, materia, simulado, "corrigir simulado");
        ArrayList<RespostaDiscursiva> lista = new ArrayList<>();
        for (Participacao participacao : simulado.getParticipacoes()) {
            if (participacao.isFinalizada()) {
                lista.addAll(participacao.getRespostasDiscursivas());
            }
        }
        return lista;
    }

    public void corrigirDiscursiva(Usuario usuarioLogado, Materia materia, Simulado simulado, RespostaDiscursiva resposta,
            HashMap<CriterioRubrica, Integer> notas, String comentario) {
        if (!listarDiscursivasParaCorrigir(usuarioLogado, materia, simulado).contains(resposta)) {
            throw new DadoInvalidoException("Escolha uma resposta de um aluno que finalizou o simulado.");
        }
        if (notas == null) {
            throw new DadoInvalidoException("Informe a nota de cada criterio.");
        }
        for (CriterioRubrica criterio : CriterioRubrica.values()) {
            Integer nota = notas.get(criterio);
            if (nota == null) {
                throw new DadoInvalidoException("Informe a nota do criterio " + criterio.getNome() + ".");
            }
            validador.nota(nota);
        }
        String texto = validador.textoOpcional(comentario);
        simuladoDao.corrigirDiscursiva(resposta, notas, texto);
        resposta.corrigir(notas, texto);
    }

    private void exigirSimuladoDaMateria(Usuario usuarioLogado, Materia materia, Simulado simulado, String acao) {
        exigirProfessorDaMateria(usuarioLogado, materia, acao);
        if (simulado == null || !materia.getSimulados().contains(simulado)) {
            throw new DadoInvalidoException("Escolha um simulado da disciplina.");
        }
    }
}
