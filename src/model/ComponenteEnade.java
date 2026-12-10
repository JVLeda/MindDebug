package model;

public enum ComponenteEnade {
    FORMACAO_GERAL("Formacao Geral"),
    ESPECIFICO("Componente Especifico");

    private String nome;

    ComponenteEnade(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public static ComponenteEnade buscarPorNome(String nome) {
        for (ComponenteEnade componente : values()) {
            if (componente.nome.equals(nome)) {
                return componente;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return nome;
    }
}
