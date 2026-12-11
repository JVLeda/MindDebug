package view.professor;

import model.Simulado;
import view.Formato;

public class LinhaSimulado {
    private Simulado simulado;

    public LinhaSimulado(Simulado simulado) {
        this.simulado = simulado;
    }

    public Simulado getSimulado() {
        return simulado;
    }

    public String getTitulo() {
        return simulado.getTitulo();
    }

    public String getFinalidade() {
        return simulado.getFinalidade().getNome();
    }

    public String getValeNota() {
        return Formato.simOuNao(simulado.getFinalidade().isValeNota());
    }

    public String getSituacao() {
        return simulado.getSituacao().getNome();
    }

    public int getQuestoes() {
        return simulado.getItens().size();
    }

    public int getFinalizaram() {
        return simulado.contarFinalizadas();
    }
}
