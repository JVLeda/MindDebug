package model;

public class AlternativaItem extends Entidade {
    private char letra;
    private String texto;
    private String justificativa;
    private boolean correta;

    public AlternativaItem(char letra, String texto, String justificativa, boolean correta) {
        this.letra = letra;
        this.texto = texto;
        this.justificativa = justificativa;
        this.correta = correta;
    }

    public char getLetra() {
        return letra;
    }

    public String getTexto() {
        return texto;
    }

    public String getJustificativa() {
        return justificativa;
    }

    public boolean isCorreta() {
        return correta;
    }

    @Override
    public String toString() {
        return letra + ") " + texto;
    }
}
