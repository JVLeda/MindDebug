package view.aluno;

import model.Participacao;
import model.Simulado;
import view.Formato;

public class LinhaMeuSimulado {
    private Simulado simulado;
    private Participacao participacao;

    public LinhaMeuSimulado(Simulado simulado, Participacao participacao) {
        this.simulado = simulado;
        this.participacao = participacao;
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

    public int getQuestoes() {
        return simulado.getItens().size();
    }

    public String getMinhaSituacao() {
        if (participacao == null) {
            return "Nao iniciado";
        }
        if (participacao.isFinalizada()) {
            return "Finalizado: " + Formato.percentual(participacao.percentualDeAcertos()) + " de acertos";
        }
        return "Em andamento (" + participacao.contarSemResposta() + " sem resposta)";
    }
}
