package controller.monitor;

import controller.ControllerBase;
import dao.BancoDados;
import dao.HorarioMonitorDao;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.DiaSemana;
import model.HorarioMonitor;
import model.Materia;
import model.Monitor;
import model.Usuario;

import java.util.ArrayList;

public class HorarioMonitorController extends ControllerBase {
    private HorarioMonitorDao horarioDao = new HorarioMonitorDao();

    public HorarioMonitorController(BancoDados banco) {
        super(banco);
    }

    public ArrayList<HorarioMonitor> listarDaMateria(Materia materia) {
        ArrayList<HorarioMonitor> horarios = new ArrayList<>();
        if (materia == null) {
            return horarios;
        }
        for (Monitor monitor : materia.getMonitores()) {
            horarios.addAll(monitor.getHorariosDa(materia));
        }
        return horarios;
    }

    public ArrayList<HorarioMonitor> listarMeusHorarios(Usuario usuarioLogado) {
        ArrayList<Monitor> monitores = new ArrayList<>();
        for (Usuario usuario : banco.getUsuarios()) {
            usuario.incluirEmMonitores(monitores);
        }
        ArrayList<HorarioMonitor> horarios = new ArrayList<>();
        for (Monitor monitor : monitores) {
            if (monitor.ehOMesmoUsuario(usuarioLogado)) {
                horarios.addAll(monitor.getHorarios());
            }
        }
        return horarios;
    }

    public HorarioMonitor designar(Usuario usuarioLogado, Materia materia, Monitor monitor, DiaSemana dia,
            String horaInicio, String horaFim) {
        exigirProfessorDaMateriaOuAdministrador(usuarioLogado, materia, "designar horario");
        if (monitor == null) {
            throw new DadoInvalidoException("Escolha um monitor.");
        }
        if (!materia.getMonitores().contains(monitor)) {
            throw new RegraDeNegocioException("O monitor precisa atender a disciplina antes de receber horario.");
        }
        HorarioMonitor horario = new HorarioMonitor(materia, dia, horaInicio, horaFim);
        for (HorarioMonitor existente : monitor.getHorarios()) {
            if (existente.conflitaCom(horario)) {
                throw new RegraDeNegocioException("O monitor ja tem um horario nesse dia e nessa hora.");
            }
        }
        horarioDao.inserir(monitor, horario);
        monitor.adicionarHorario(horario);
        return horario;
    }

    public void remover(Usuario usuarioLogado, Materia materia, HorarioMonitor horario) {
        exigirProfessorDaMateriaOuAdministrador(usuarioLogado, materia, "remover horario");
        if (horario == null || horario.getMateria() != materia) {
            throw new DadoInvalidoException("Escolha um horario desta disciplina.");
        }
        horarioDao.remover(horario);
        for (Monitor monitor : materia.getMonitores()) {
            monitor.removerHorario(horario);
        }
    }
}
