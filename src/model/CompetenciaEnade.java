package model;

public class CompetenciaEnade extends Entidade {
    private int edicao;
    private ComponenteEnade componente;
    private String codigo;
    private String descricao;
    private FonteNormativa fonte;

    public CompetenciaEnade(int edicao, ComponenteEnade componente, String codigo, String descricao, FonteNormativa fonte) {
        this.edicao = edicao;
        this.componente = componente;
        this.codigo = codigo;
        this.descricao = descricao;
        this.fonte = fonte;
    }

    public int getEdicao() {
        return edicao;
    }

    public ComponenteEnade getComponente() {
        return componente;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getDescricao() {
        return descricao;
    }

    public FonteNormativa getFonte() {
        return fonte;
    }

    @Override
    public String toString() {
        return codigo + " - " + descricao;
    }
}
