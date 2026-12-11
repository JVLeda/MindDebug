package view.professor;

import model.ItemAvaliacao;

public class LinhaQuestao {
    private ItemAvaliacao item;

    public LinhaQuestao(ItemAvaliacao item) {
        this.item = item;
    }

    public ItemAvaliacao getItem() {
        return item;
    }

    public String getTipo() {
        return item.getTipo();
    }

    public String getObjeto() {
        return item.getObjeto().toString();
    }

    public String getCompetencia() {
        return item.getCompetencia().getCodigo();
    }

    public String getDificuldade() {
        return item.getDificuldade().getNome();
    }

    public String getSituacao() {
        return item.getSituacao();
    }

    public String getEnunciado() {
        return item.toString();
    }
}
