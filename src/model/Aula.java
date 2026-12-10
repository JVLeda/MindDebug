package model;

import java.util.ArrayList;

public class Aula extends Entidade {
    public static final double MEDIA_ESPERADA_PADRAO = 7.0;
    public static final double FAIXA_REGULAR = 3.0;

    private String titulo;
    private String data;
    private String descricao;
    private double mediaEsperada = MEDIA_ESPERADA_PADRAO;
    private ArrayList<ObjetoConhecimento> objetos = new ArrayList<>();
    private ArrayList<Feedback> feedbacks = new ArrayList<>();
    private Chat chat = new Chat("Chat da aula");

    public Aula(String titulo, String data, String descricao) {
        this.titulo = titulo;
        this.data = data;
        this.descricao = descricao;
    }

    public void registrarFeedback(Feedback novoFeedback) {
        for (Feedback feedback : feedbacks) {
            if (feedback.getEstudante() == novoFeedback.getEstudante()) {
                feedback.setNota(novoFeedback.getNota());
                feedback.setComentario(novoFeedback.getComentario());
                return;
            }
        }
        feedbacks.add(novoFeedback);
    }

    public void copiarDadosDe(Aula outra) {
        titulo = outra.titulo;
        data = outra.data;
        descricao = outra.descricao;
        mediaEsperada = outra.mediaEsperada;
    }

    public ArrayList<ObjetoConhecimento> getObjetos() {
        return objetos;
    }

    public Feedback buscarFeedbackDe(Usuario estudante) {
        for (Feedback feedback : feedbacks) {
            if (feedback.getEstudante().ehOMesmoUsuario(estudante)) {
                return feedback;
            }
        }
        return null;
    }

    public double calcularMedia() {
        if (feedbacks.isEmpty()) {
            return 0;
        }
        int soma = 0;
        for (Feedback feedback : feedbacks) {
            soma += feedback.getNota();
        }
        return soma / (double) feedbacks.size();
    }

    public StatusAula getStatusAula() {
        if (feedbacks.isEmpty()) {
            return StatusAula.SEM_DADOS;
        }
        double media = calcularMedia();
        if (media >= mediaEsperada) {
            return StatusAula.SATISFATORIO;
        }
        if (media >= mediaEsperada - FAIXA_REGULAR) {
            return StatusAula.REGULAR;
        }
        return StatusAula.CRITICO;
    }

    public String getStatus() {
        return getStatusAula().getNome();
    }

    public String getAcaoPedagogica() {
        if (feedbacks.isEmpty()) {
            return "Aguardar feedback da turma";
        }
        if (precisaAcaoDeReforco()) {
            return "Planejar acao de reforco";
        }
        return "Manter acompanhamento";
    }

    public boolean precisaAcaoDeReforco() {
        return !feedbacks.isEmpty() && calcularMedia() < mediaEsperada;
    }

    public String getParticipacaoDaTurma(int totalEstudantes) {
        if (totalEstudantes <= 0) {
            return "0%";
        }
        // Divisao inteira; somar metade do divisor arredonda para o inteiro mais proximo.
        int percentual = (feedbacks.size() * 100 + totalEstudantes / 2) / totalEstudantes;
        return percentual + "%";
    }

    public String getTitulo() {
        return titulo;
    }

    public String getData() {
        return data;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getMediaEsperada() {
        return mediaEsperada;
    }

    public void setMediaEsperada(double mediaEsperada) {
        this.mediaEsperada = mediaEsperada;
    }

    public ArrayList<Feedback> getFeedbacks() {
        return feedbacks;
    }

    public Chat getChat() {
        return chat;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
