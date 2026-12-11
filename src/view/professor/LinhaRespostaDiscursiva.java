package view.professor;

import model.Participacao;
import model.RespostaDiscursiva;

public class LinhaRespostaDiscursiva {
    private Participacao participacao;
    private RespostaDiscursiva resposta;

    public LinhaRespostaDiscursiva(Participacao participacao, RespostaDiscursiva resposta) {
        this.participacao = participacao;
        this.resposta = resposta;
    }

    public RespostaDiscursiva getResposta() {
        return resposta;
    }

    public String getAluno() {
        return participacao.getEstudante().getNome();
    }

    public String getQuestao() {
        return resposta.getItem().toString();
    }

    public String getSituacao() {
        if (resposta.isCorrigida()) {
            return "Corrigida";
        }
        return "Aguardando correcao";
    }

    public String getNota() {
        if (!resposta.isCorrigida()) {
            return "-";
        }
        return String.format("%.1f", resposta.calcularNota());
    }
}
