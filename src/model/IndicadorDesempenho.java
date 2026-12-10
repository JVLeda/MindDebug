package model;

public class IndicadorDesempenho {
    private String descricao;
    private int respostas;
    private int acertos;

    public IndicadorDesempenho(String descricao, int respostas, int acertos) {
        this.descricao = descricao;
        this.respostas = respostas;
        this.acertos = acertos;
    }

    public String getDescricao() {
        return descricao;
    }

    public int getRespostas() {
        return respostas;
    }

    public int getAcertos() {
        return acertos;
    }

    // O percentual e -1 quando nao ha respostas para calcular.
    public double getPercentual() {
        if (respostas == 0) {
            return -1;
        }
        return acertos * 100.0 / respostas;
    }
}
