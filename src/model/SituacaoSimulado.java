package model;

public enum SituacaoSimulado {
    RASCUNHO("Rascunho"),
    PUBLICADO("Publicado"),
    ENCERRADO("Encerrado");

    private String nome;

    SituacaoSimulado(String nome) {
        this.nome = nome;
    }

    public String getNome() {
        return nome;
    }

    public static SituacaoSimulado buscarPorNome(String nome) {
        for (SituacaoSimulado situacao : values()) {
            if (situacao.nome.equals(nome)) {
                return situacao;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return nome;
    }
}
