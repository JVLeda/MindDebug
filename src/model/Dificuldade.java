package model;

public enum Dificuldade {
    FACIL("Facil"),
    MEDIO("Medio"),
    DIFICIL("Dificil");

    private String nome;

    Dificuldade(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public static Dificuldade buscarPorNome(String nome) {
        for (Dificuldade dificuldade : values()) {
            if (dificuldade.nome.equals(nome)) {
                return dificuldade;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return nome;
    }
}
