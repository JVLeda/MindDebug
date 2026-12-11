package view.professor;

import model.CandidaturaMonitoria;
import view.Formato;

public class LinhaCandidatura {
    private CandidaturaMonitoria candidatura;

    public LinhaCandidatura(CandidaturaMonitoria candidatura) {
        this.candidatura = candidatura;
    }

    public CandidaturaMonitoria getCandidatura() {
        return candidatura;
    }

    public String getAluno() {
        return candidatura.getEstudante().getNome();
    }

    public String getData() {
        return Formato.data(candidatura.getData());
    }

    public String getMotivacao() {
        return candidatura.getMotivacao();
    }

    public String getStatus() {
        return candidatura.getStatus();
    }
}
