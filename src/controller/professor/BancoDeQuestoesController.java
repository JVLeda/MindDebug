package controller.professor;

import controller.ControllerBase;
import dao.BancoDados;
import dao.ItemDao;
import excecao.DadoInvalidoException;
import excecao.MindDebugException;
import excecao.RegraDeNegocioException;
import model.AlternativaItem;
import model.CompetenciaEnade;
import model.ComponenteEnade;
import model.Dificuldade;
import model.ItemAvaliacao;
import model.Materia;
import model.ObjetoConhecimento;
import model.QuestaoDiscursiva;
import model.QuestaoObjetiva;
import model.Simulado;
import model.Usuario;

import java.util.ArrayList;

public class BancoDeQuestoesController extends ControllerBase {
    private ItemDao itemDao = new ItemDao();

    public BancoDeQuestoesController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<CompetenciaEnade> listarCompetencias(ComponenteEnade componente) {
        return banco.getMatrizEnade().competenciasDo(componente);
    }

    public ArrayList<ObjetoConhecimento> listarObjetos(ComponenteEnade componente) {
        return banco.getMatrizEnade().objetosDo(componente);
    }

    public ArrayList<ObjetoConhecimento> listarTodosOsObjetos() {
        return banco.getMatrizEnade().getObjetos();
    }

    public ArrayList<CompetenciaEnade> listarCompetencias(Materia materia, ComponenteEnade componente) {
        ArrayList<CompetenciaEnade> lista = new ArrayList<>();
        for (CompetenciaEnade competencia : listarCompetencias(componente)) {
            if (competencia.getFonte().permiteArea(areaDaMateria(materia), competencia.getComponente())) {
                lista.add(competencia);
            }
        }
        return lista;
    }

    public ArrayList<ObjetoConhecimento> listarObjetos(Materia materia, ComponenteEnade componente) {
        ArrayList<ObjetoConhecimento> lista = new ArrayList<>();
        for (ObjetoConhecimento objeto : listarObjetos(componente)) {
            if (objeto.getFonte().permiteArea(areaDaMateria(materia), objeto.getComponente())) {
                lista.add(objeto);
            }
        }
        return lista;
    }

    public void exigirArea(Materia materia, CompetenciaEnade competencia, ObjetoConhecimento objeto) {
        String area = areaDaMateria(materia);
        if (!competencia.getFonte().permiteArea(area, competencia.getComponente()) || !objeto.getFonte().permiteArea(area, objeto.getComponente())) {
            throw new RegraDeNegocioException("A competencia e o objeto devem ser de Formacao Geral ou da area do curso.");
        }
    }

    public boolean itemDaArea(Materia materia, ItemAvaliacao item) {
        String area = areaDaMateria(materia);
        return item.getCompetencia().getFonte().permiteArea(area, item.getCompetencia().getComponente())
                && item.getObjeto().getFonte().permiteArea(area, item.getObjeto().getComponente());
    }

    private String areaDaMateria(Materia materia) {
        for (model.Curso curso : banco.getCursos()) {
            for (model.Periodo periodo : curso.getPeriodos()) {
                if (periodo.getMaterias().contains(materia)) {
                    return curso.getArea();
                }
            }
        }
        return "";
    }

    public QuestaoObjetiva cadastrarObjetiva(Usuario usuarioLogado, Materia materia, CompetenciaEnade competencia,
            ObjetoConhecimento objeto, Dificuldade dificuldade, String textoBase, String enunciado, String fonte,
            String[] alternativas, String[] justificativas, int indiceCorreta) {
        exigirProfessorDaMateria(usuarioLogado, materia, "cadastrar questao");
        validarClassificacao(competencia, objeto, dificuldade);
        exigirArea(materia, competencia, objeto);
        if (alternativas == null || justificativas == null || alternativas.length != QuestaoObjetiva.ALTERNATIVAS
                || justificativas.length != QuestaoObjetiva.ALTERNATIVAS) {
            throw new DadoInvalidoException("Preencha as cinco alternativas e as justificativas.");
        }
        if (indiceCorreta < 0 || indiceCorreta >= QuestaoObjetiva.ALTERNATIVAS) {
            throw new DadoInvalidoException("Escolha a alternativa correta.");
        }
        QuestaoObjetiva questao = new QuestaoObjetiva(usuarioLogado, competencia, objeto, dificuldade, validador.textoOpcional(textoBase),
                validador.texto(enunciado, "Enunciado"), validador.textoOpcional(fonte));
        for (int i = 0; i < QuestaoObjetiva.ALTERNATIVAS; i++) {
            char letra = (char) ('A' + i);
            questao.adicionarAlternativa(new AlternativaItem(letra, validador.texto(alternativas[i], "Alternativa " + letra),
                    validador.texto(justificativas[i], "Justificativa da alternativa " + letra), i == indiceCorreta));
        }
        itemDao.inserir(materia, questao);
        materia.getItens().add(questao);
        return questao;
    }

    public QuestaoDiscursiva cadastrarDiscursiva(Usuario usuarioLogado, Materia materia, CompetenciaEnade competencia,
            ObjetoConhecimento objeto, Dificuldade dificuldade, String textoBase, String enunciado, String fonte) {
        exigirProfessorDaMateria(usuarioLogado, materia, "cadastrar questao");
        validarClassificacao(competencia, objeto, dificuldade);
        exigirArea(materia, competencia, objeto);
        QuestaoDiscursiva questao = new QuestaoDiscursiva(usuarioLogado, competencia, objeto, dificuldade,
                validador.textoOpcional(textoBase), validador.texto(enunciado, "Enunciado"), validador.textoOpcional(fonte));
        itemDao.inserir(materia, questao);
        materia.getItens().add(questao);
        return questao;
    }

    public void aprovar(Usuario usuarioLogado, Materia materia, ItemAvaliacao item) {
        exigirProfessorDaMateria(usuarioLogado, materia, "aprovar questao");
        exigirQuestaoDaMateria(materia, item);
        item.aprovar();
        try {
            itemDao.definirAprovado(item, true);
        } catch (MindDebugException erro) {
            item.voltarParaRascunho();
            throw erro;
        }
    }

    // Questao de simulado publicado nao pode voltar para rascunho.
    public void voltarParaRascunho(Usuario usuarioLogado, Materia materia, ItemAvaliacao item) {
        exigirProfessorDaMateria(usuarioLogado, materia, "voltar questao para rascunho");
        exigirQuestaoDaMateria(materia, item);
        for (Simulado simulado : materia.getSimulados()) {
            if (!simulado.isRascunho() && simulado.getItens().contains(item)) {
                throw new RegraDeNegocioException("A questao esta num simulado publicado e nao volta para rascunho.");
            }
        }
        itemDao.definirAprovado(item, false);
        item.voltarParaRascunho();
    }

    // Questao vinculada a simulado nao pode ser excluida.
    public void remover(Usuario usuarioLogado, Materia materia, ItemAvaliacao item) {
        exigirProfessorDaMateria(usuarioLogado, materia, "remover questao");
        exigirQuestaoDaMateria(materia, item);
        itemDao.remover(item);
        materia.getItens().remove(item);
    }

    private void validarClassificacao(CompetenciaEnade competencia, ObjetoConhecimento objeto, Dificuldade dificuldade) {
        if (competencia == null || objeto == null) {
            throw new DadoInvalidoException("Escolha a competencia e o objeto de conhecimento da matriz.");
        }
        if (competencia.getComponente() != objeto.getComponente()) {
            throw new RegraDeNegocioException("A competencia e o objeto precisam ser do mesmo componente da prova.");
        }
        if (dificuldade == null) {
            throw new DadoInvalidoException("Escolha a dificuldade.");
        }
    }

    private void exigirQuestaoDaMateria(Materia materia, ItemAvaliacao item) {
        if (item == null || !materia.getItens().contains(item)) {
            throw new DadoInvalidoException("Escolha uma questao do banco da disciplina.");
        }
    }
}
