package model;

// A percepcao nao identifica o aluno e so e exibida com cinco ou mais respostas.
public class PercepcaoSimulado extends Entidade {
    private int dificuldade;
    private boolean tempoSuficiente;
    private int preparo;
    private String comentario;

    public PercepcaoSimulado(int dificuldade, boolean tempoSuficiente, int preparo, String comentario) {
        this.dificuldade = dificuldade;
        this.tempoSuficiente = tempoSuficiente;
        this.preparo = preparo;
        this.comentario = comentario;
    }

    // Escala: 1 = muito facil; 5 = muito dificil.
    public int getDificuldade() {
        return dificuldade;
    }

    public boolean isTempoSuficiente() {
        return tempoSuficiente;
    }

    // Escala: 1 = as aulas nao prepararam; 5 = prepararam muito bem.
    public int getPreparo() {
        return preparo;
    }

    public String getComentario() {
        return comentario;
    }
}
