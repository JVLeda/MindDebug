package view.aluno;

import model.AlternativaItem;
import model.ItemAvaliacao;
import model.Participacao;
import model.RespostaDiscursiva;
import model.RespostaObjetiva;

public class LinhaRelatorioQuestao {
    private int numero;
    private ItemAvaliacao item;
    private Participacao participacao;

    public LinhaRelatorioQuestao(int numero, ItemAvaliacao item, Participacao participacao) {
        this.numero = numero;
        this.item = item;
        this.participacao = participacao;
    }

    public int getNumero() {
        return numero;
    }

    public String getObjeto() {
        return item.getObjeto().toString();
    }

    public String getSuaResposta() {
        RespostaObjetiva objetiva = participacao.buscarRespostaObjetiva(item);
        if (objetiva != null) {
            return "" + objetiva.getAlternativa().getLetra();
        }
        if (participacao.buscarRespostaDiscursiva(item) != null) {
            return "Texto enviado";
        }
        return "Sem resposta";
    }

    public String getCorreta() {
        AlternativaItem correta = alternativaCorreta();
        if (correta == null) {
            return "Discursiva";
        }
        return "" + correta.getLetra();
    }

    public String getResultado() {
        if (!item.isObjetiva()) {
            RespostaDiscursiva resposta = participacao.buscarRespostaDiscursiva(item);
            if (resposta == null) {
                return "Sem resposta";
            }
            if (!resposta.isCorrigida()) {
                return "Aguardando correcao";
            }
            return "Nota " + String.format("%.1f", resposta.calcularNota());
        }
        RespostaObjetiva resposta = participacao.buscarRespostaObjetiva(item);
        if (resposta != null && resposta.isAcertou()) {
            return "Acertou";
        }
        return "Errou";
    }

    public String getJustificativa() {
        if (!item.isObjetiva()) {
            RespostaDiscursiva resposta = participacao.buscarRespostaDiscursiva(item);
            if (resposta == null || !resposta.isCorrigida()) {
                return "";
            }
            return resposta.getComentario();
        }
        RespostaObjetiva resposta = participacao.buscarRespostaObjetiva(item);
        if (resposta == null) {
            return "Correta: " + alternativaCorreta().getJustificativa();
        }
        if (resposta.isAcertou()) {
            return resposta.getAlternativa().getJustificativa();
        }
        return resposta.getAlternativa().getJustificativa() + " Correta: " + alternativaCorreta().getJustificativa();
    }

    private AlternativaItem alternativaCorreta() {
        for (AlternativaItem alternativa : item.getAlternativas()) {
            if (alternativa.isCorreta()) {
                return alternativa;
            }
        }
        return null;
    }
}
