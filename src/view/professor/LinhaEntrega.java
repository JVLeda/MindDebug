package view.professor;

import model.EntregaAtividade;
import view.Formato;

public class LinhaEntrega {
    private EntregaAtividade entrega;

    public LinhaEntrega(EntregaAtividade entrega) {
        this.entrega = entrega;
    }

    public EntregaAtividade getEntrega() {
        return entrega;
    }

    public String getAluno() {
        return entrega.getEstudante().getNome();
    }

    public String getData() {
        return Formato.data(entrega.getDataEntrega());
    }

    public String getResposta() {
        return entrega.getResposta();
    }

    public String getAvaliacao() {
        if (!entrega.isAvaliada()) {
            return "Aguardando avaliacao";
        }
        return "Nota " + entrega.getNota();
    }
}
