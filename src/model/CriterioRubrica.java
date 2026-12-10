package model;

public enum CriterioRubrica {
    COMPREENSAO("COMPREENSAO", "Compreensao da situacao-problema"),
    DOMINIO_TECNICO("DOMINIO_TECNICO", "Dominio tecnico"),
    ARGUMENTACAO("ARGUMENTACAO", "Argumentacao"),
    CLAREZA("CLAREZA", "Clareza e coesao");

    private String codigo;
    private String nome;

    CriterioRubrica(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public static CriterioRubrica buscarPorCodigo(String codigo) {
        for (CriterioRubrica criterio : values()) {
            if (criterio.codigo.equals(codigo)) {
                return criterio;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return nome;
    }
}
