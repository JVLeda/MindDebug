package view.aluno;

import model.CandidaturaMonitoria;
import view.Formato;

public class LinhaMinhaCandidatura {
    private CandidaturaMonitoria candidatura;

    public LinhaMinhaCandidatura(CandidaturaMonitoria candidatura) {
        this.candidatura = candidatura;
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
