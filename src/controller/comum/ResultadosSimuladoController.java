package controller.comum;

import controller.ControllerBase;
import dao.BancoDados;
import dao.PainelSimuladoDao;
import excecao.DadoInvalidoException;
import model.IndicadorDesempenho;
import model.ItemAvaliacao;
import model.Materia;
import model.Monitor;
import model.Permissao;
import model.Simulado;
import model.Usuario;

import java.util.ArrayList;

public class ResultadosSimuladoController extends ControllerBase {
    private PainelSimuladoDao painelDao = new PainelSimuladoDao();

    public ResultadosSimuladoController(BancoDados banco) {
        super(banco);
    }

    public boolean podeVerResultados(Usuario usuarioLogado, Materia materia) {
        if (usuarioLogado == null || materia == null) {
            return false;
        }
        if (usuarioLogado.podeGerenciarMateria(materia) && matrizPermite(usuarioLogado, Permissao.GERENCIAR_MATERIA)) {
            return true;
        }
        if (usuarioLogado.podeGerenciarEstrutura() && matrizPermite(usuarioLogado, Permissao.GERENCIAR_ESTRUTURA)) {
            return true;
        }
        for (Monitor monitor : materia.getMonitores()) {
            if (monitor.ehOMesmoUsuario(usuarioLogado)) {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Simulado> listarSimuladosComResultado(Usuario usuarioLogado, Materia materia) {
        exigirVerResultados(usuarioLogado, materia);
        ArrayList<Simulado> lista = new ArrayList<>();
        for (Simulado simulado : materia.getSimulados()) {
            if (!simulado.isRascunho()) {
                lista.add(simulado);
            }
        }
        return lista;
    }

    public double calcularMediaDaTurma(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirSimulado(usuarioLogado, materia, simulado);
        return simulado.mediaNos(simulado.getItens());
    }

    public double calcularParticipacao(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirSimulado(usuarioLogado, materia, simulado);
        int alunos = materia.getEstudantes().size();
        if (alunos == 0) {
            return 0;
        }
        return simulado.contarFinalizadas() * 100.0 / alunos;
    }

    public ArrayList<IndicadorDesempenho> acertosPorObjeto(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirSimulado(usuarioLogado, materia, simulado);
        return painelDao.acertosPorObjeto(simulado);
    }

    public ArrayList<IndicadorDesempenho> acertosPorCompetencia(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirSimulado(usuarioLogado, materia, simulado);
        return painelDao.acertosPorCompetencia(simulado);
    }

    public ArrayList<IndicadorDesempenho> distribuicaoDasAlternativas(Usuario usuarioLogado, Materia materia,
            Simulado simulado, ItemAvaliacao item) {
        exigirSimulado(usuarioLogado, materia, simulado);
        if (item == null || !simulado.getItens().contains(item) || !item.isObjetiva()) {
            throw new DadoInvalidoException("Escolha uma questao objetiva do simulado.");
        }
        return painelDao.distribuicaoDasAlternativas(simulado, item);
    }

    public ArrayList<IndicadorDesempenho> coberturaDaMatriz(Usuario usuarioLogado, Materia materia) {
        exigirVerResultados(usuarioLogado, materia);
        return painelDao.coberturaDaMatriz(materia);
    }

    private void exigirVerResultados(Usuario usuarioLogado, Materia materia) {
        if (!podeVerResultados(usuarioLogado, materia)) {
            negarAcesso("ver os resultados dos simulados");
        }
    }

    private void exigirSimulado(Usuario usuarioLogado, Materia materia, Simulado simulado) {
        exigirVerResultados(usuarioLogado, materia);
        if (simulado == null || !materia.getSimulados().contains(simulado)) {
            throw new DadoInvalidoException("Escolha um simulado da disciplina.");
        }
    }
}
