package model;

import java.util.Date;

// Depois de avaliada, a entrega nao pode ser alterada.
public class EntregaAtividade extends Entidade {
    private Estudante estudante;
    private String resposta;
    private Date dataEntrega;
    private boolean avaliada;
    private int nota;
    private String comentario = "";

    public EntregaAtividade(Estudante estudante, String resposta, Date dataEntrega) {
        this.estudante = estudante;
        this.resposta = resposta;
        this.dataEntrega = dataEntrega;
    }

    public void substituirResposta(String novaResposta, Date data) {
        this.resposta = novaResposta;
        this.dataEntrega = data;
    }

    public void avaliar(int nota, String comentario) {
        this.avaliada = true;
        this.nota = nota;
        this.comentario = comentario;
    }

    public Estudante getEstudante() {
        return estudante;
    }

    public String getResposta() {
        return resposta;
    }

    public Date getDataEntrega() {
        return dataEntrega;
    }

    public boolean isAvaliada() {
        return avaliada;
    }

    public int getNota() {
        return nota;
    }

    public String getComentario() {
        return comentario;
    }
}
