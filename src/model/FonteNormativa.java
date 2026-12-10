package model;

import java.util.Date;

public class FonteNormativa extends Entidade {
    private String titulo;
    private String area;
    private String url;
    private String situacao;
    private String observacao;
    private Date dataVerificacao;

    public FonteNormativa(String titulo, String url, String situacao, String observacao, Date dataVerificacao) {
        this.titulo = titulo;
        this.url = url;
        this.situacao = situacao;
        this.observacao = observacao;
        this.dataVerificacao = dataVerificacao;
    }

    public String getArea() {
        return area;
    }

    public void setArea(String area) {
        this.area = area;
    }

    public boolean permiteArea(String areaCurso, ComponenteEnade componente) {
        if (area == null) {
            return componente == ComponenteEnade.FORMACAO_GERAL;
        }
        return area.equals(areaCurso);
    }

    public String getTitulo() {
        return titulo;
    }

    public String getUrl() {
        return url;
    }

    public String getSituacao() {
        return situacao;
    }

    public String getObservacao() {
        return observacao;
    }

    public Date getDataVerificacao() {
        return dataVerificacao;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
