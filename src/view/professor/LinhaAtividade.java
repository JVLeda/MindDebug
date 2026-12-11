package view.professor;

import model.Atividade;
import view.Formato;

public class LinhaAtividade {
    private Atividade atividade;

    public LinhaAtividade(Atividade atividade) {
        this.atividade = atividade;
    }

    public Atividade getAtividade() {
        return atividade;
    }

    public String getTitulo() {
        return atividade.getTitulo();
    }

    public String getPrazo() {
        return Formato.data(atividade.getPrazo());
    }

    public int getEntregas() {
        return atividade.getEntregas().size();
    }
}
