package model;

public enum FinalidadeSimulado {
    DIAGNOSTICO("Diagnostico", false),
    REVISAO_TEMATICA("Revisao tematica", false),
    SIMULADO_COMPLETO("Simulado completo", false),
    REAVALIACAO("Reavaliacao", false),
    VALE_NOTA("Vale nota", true);

    private String nome;
    private boolean valeNota;

    FinalidadeSimulado(String nome, boolean valeNota) {
        this.nome = nome;
        this.valeNota = valeNota;
    }

    public String getNome() {
        return nome;
    }

    public boolean isValeNota() {
        return valeNota;
    }

    public static FinalidadeSimulado buscarPorNome(String nome) {
        for (FinalidadeSimulado finalidade : values()) {
            if (finalidade.nome.equals(nome)) {
                return finalidade;
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return nome;
    }
}
