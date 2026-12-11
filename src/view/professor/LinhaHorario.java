package view.professor;

import model.HorarioMonitor;
import model.Monitor;

public class LinhaHorario {
    private Monitor monitor;
    private HorarioMonitor horario;

    public LinhaHorario(Monitor monitor, HorarioMonitor horario) {
        this.monitor = monitor;
        this.horario = horario;
    }

    public HorarioMonitor getHorario() {
        return horario;
    }

    public String getMonitor() {
        return monitor.getNome();
    }

    public String getDisciplina() {
        return horario.getMateria().getNome();
    }

    public String getDia() {
        return horario.getDia().getNome();
    }

    public String getInicio() {
        return horario.getHoraInicio();
    }

    public String getTermino() {
        return horario.getHoraFim();
    }
}
