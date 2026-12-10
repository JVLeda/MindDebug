package model;

public class RespostaObjetiva {
    private ItemAvaliacao item;
    private AlternativaItem alternativa;

    public RespostaObjetiva(ItemAvaliacao item, AlternativaItem alternativa) {
        this.item = item;
        this.alternativa = alternativa;
    }

    public void trocarAlternativa(AlternativaItem nova) {
        this.alternativa = nova;
    }

    public boolean isAcertou() {
        return alternativa.isCorreta();
    }

    public ItemAvaliacao getItem() {
        return item;
    }

    public AlternativaItem getAlternativa() {
        return alternativa;
    }
}
