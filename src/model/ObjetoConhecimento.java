package model;

public class ObjetoConhecimento extends Entidade {
    private int edicao;
    private ComponenteEnade componente;
    private int numero;
    private String descricao;
    private FonteNormativa fonte;

    public ObjetoConhecimento(int edicao, ComponenteEnade componente, int numero, String descricao, FonteNormativa fonte) {
        this.edicao = edicao;
        this.componente = componente;
        this.numero = numero;
        this.descricao = descricao;
        this.fonte = fonte;
    }

    public int getEdicao() {
        return edicao;
    }

    public ComponenteEnade getComponente() {
        return componente;
    }

    public int getNumero() {
        return numero;
    }

    public String getDescricao() {
        return descricao;
    }

    public FonteNormativa getFonte() {
        return fonte;
    }

    @Override
    public String toString() {
        String sigla = "CE";
        if (componente == ComponenteEnade.FORMACAO_GERAL) {
            sigla = "FG";
        }
        return sigla + " " + numero + ". " + descricao;
    }
}
