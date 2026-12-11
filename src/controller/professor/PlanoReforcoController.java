package controller.professor;

import controller.ControllerBase;
import dao.BancoDados;
import dao.PlanoReforcoDao;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Aula;
import model.GrupoEstudo;
import model.Materia;
import model.Monitor;
import model.ObjetoConhecimento;
import model.PlanoReforco;
import model.Simulado;
import model.Usuario;

import java.util.ArrayList;
import java.util.Date;

public class PlanoReforcoController extends ControllerBase {

    public static final double META_DE_ACERTOS = 60;

    private PlanoReforcoDao planoReforcoDao = new PlanoReforcoDao();

    public PlanoReforcoController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<ObjetoConhecimento> listarObjetosAbaixoDaMeta(Simulado simulado) {
        ArrayList<ObjetoConhecimento> lista = new ArrayList<>();
        if (simulado == null) {
            return lista;
        }
        for (ObjetoConhecimento objeto : banco.getMatrizEnade().getObjetos()) {
            double media = simulado.mediaNos(simulado.itensDoObjeto(objeto));
            if (media >= 0 && media < META_DE_ACERTOS) {
                lista.add(objeto);
            }
        }
        return lista;
    }

    public PlanoReforco abrirPlano(Usuario usuarioLogado, Materia materia, Simulado diagnostico, ObjetoConhecimento objeto,
            Aula aula, GrupoEstudo grupo, String descricao) {
        exigirProfessorDaMateria(usuarioLogado, materia, "abrir plano de reforco");
        exigirSimuladoAplicado(materia, diagnostico, objeto, "diagnostico");
        if (aula != null) {
            validarAulaDaMateria(materia, aula);
        }
        if (grupo != null && !materia.getGrupos().contains(grupo)) {
            throw new RegraDeNegocioException("O grupo de estudo nao pertence a esta disciplina.");
        }
        for (PlanoReforco existente : materia.getPlanos()) {
            if (!existente.isConcluido() && existente.getObjeto() == objeto) {
                throw new RegraDeNegocioException("Ja existe um plano aberto para este objeto de conhecimento.");
            }
        }
        PlanoReforco plano = new PlanoReforco(objeto, aula, grupo, diagnostico, validador.texto(descricao, "Descricao do plano"),
                new Date());
        planoReforcoDao.inserir(materia, plano);
        materia.getPlanos().add(plano);
        return plano;
    }

    public void concluirPlano(Usuario usuarioLogado, Materia materia, PlanoReforco plano, Simulado reavaliacao) {
        exigirProfessorDaMateria(usuarioLogado, materia, "concluir plano de reforco");
        if (plano == null || !materia.getPlanos().contains(plano)) {
            throw new DadoInvalidoException("Escolha um plano da disciplina.");
        }
        if (plano.isConcluido()) {
            throw new RegraDeNegocioException("O plano ja foi concluido.");
        }
        exigirSimuladoAplicado(materia, reavaliacao, plano.getObjeto(), "reavaliacao");
        if (reavaliacao == plano.getDiagnostico()) {
            throw new RegraDeNegocioException("A reavaliacao precisa ser um simulado diferente do diagnostico.");
        }
        Date hoje = new Date();
        planoReforcoDao.concluir(plano, reavaliacao, hoje);
        plano.concluir(reavaliacao, hoje);
    }

    public ArrayList<PlanoReforco> listarPlanos(Usuario usuarioLogado, Materia materia) {
        if (usuarioLogado == null || materia == null) {
            throw new DadoInvalidoException("Dados invalidos.");
        }
        boolean monitorDaMateria = false;
        for (Monitor monitor : materia.getMonitores()) {
            if (monitor.ehOMesmoUsuario(usuarioLogado)) {
                monitorDaMateria = true;
            }
        }
        if (!monitorDaMateria && !usuarioLogado.podeGerenciarMateria(materia) && !usuarioLogado.podeGerenciarEstrutura()) {
            negarAcesso("ver os planos de reforco");
        }
        return materia.getPlanos();
    }

    private void exigirSimuladoAplicado(Materia materia, Simulado simulado, ObjetoConhecimento objeto, String papel) {
        if (simulado == null || !materia.getSimulados().contains(simulado)) {
            throw new DadoInvalidoException("Escolha o simulado de " + papel + " da disciplina.");
        }
        if (simulado.isRascunho()) {
            throw new RegraDeNegocioException("O simulado de " + papel + " precisa ter sido publicado.");
        }
        if (objeto == null) {
            throw new DadoInvalidoException("Escolha o objeto de conhecimento do plano.");
        }
        if (simulado.itensDoObjeto(objeto).isEmpty()) {
            throw new RegraDeNegocioException("O simulado de " + papel + " nao tem questao deste objeto de conhecimento.");
        }
    }
}
