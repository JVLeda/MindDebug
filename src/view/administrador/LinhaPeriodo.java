package view.administrador;

import model.Periodo;
import view.Formato;

public class LinhaPeriodo {
    private Periodo periodo;

    public LinhaPeriodo(Periodo periodo) {
        this.periodo = periodo;
    }

    public Periodo getPeriodo() {
        return periodo;
    }

    public int getNumero() {
        return periodo.getNumero();
    }

    public String getNome() {
        return periodo.getNome();
    }

    public String getAnoSemestre() {
        return periodo.getAnoSemestre();
    }

    public String getInicio() {
        return Formato.data(periodo.getDataInicio());
    }

    public String getTermino() {
        return Formato.data(periodo.getDataFim());
    }

    public String getSituacao() {
        if (periodo.isAtivo()) {
            return "Ativo";
        }
        return "Inativo";
    }

    public int getDisciplinas() {
        return periodo.getMaterias().size();
    }
}
