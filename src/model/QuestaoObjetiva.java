package model;

import excecao.DadoInvalidoException;

import java.util.ArrayList;

public class QuestaoObjetiva extends ItemAvaliacao {
    public static final int ALTERNATIVAS = 5;

    private ArrayList<AlternativaItem> alternativas = new ArrayList<>();

    public QuestaoObjetiva(Usuario autor, CompetenciaEnade competencia, ObjetoConhecimento objeto, Dificuldade dificuldade,
            String textoBase, String enunciado, String fonte) {
        super(autor, competencia, objeto, dificuldade, textoBase, enunciado, fonte);
    }

    // As alternativas seguem A a E e apenas uma pode ser correta.
    @Override
    public void adicionarAlternativa(AlternativaItem alternativa) {
        if (alternativa == null) {
            throw new DadoInvalidoException("Alternativa obrigatoria.");
        }
        exigir(alternativas.size() < ALTERNATIVAS, "A questao ja tem as cinco alternativas.");
        exigir(alternativa.getLetra() == (char) ('A' + alternativas.size()), "As alternativas entram em ordem, de A a E.");
        exigir(!alternativa.isCorreta() || getAlternativaCorreta() == null, "A questao ja tem uma alternativa correta.");
        alternativas.add(alternativa);
    }

    public AlternativaItem getAlternativaCorreta() {
        for (AlternativaItem alternativa : alternativas) {
            if (alternativa.isCorreta()) {
                return alternativa;
            }
        }
        return null;
    }

    @Override
    public String getTipo() {
        return "Objetiva";
    }

    @Override
    public ArrayList<AlternativaItem> getAlternativas() {
        return alternativas;
    }

    @Override
    protected void validarParaAprovacao() {
        exigir(alternativas.size() == ALTERNATIVAS, "A questao precisa das cinco alternativas para ser aprovada.");
        exigir(getAlternativaCorreta() != null, "A questao precisa de uma alternativa correta.");
    }
}
