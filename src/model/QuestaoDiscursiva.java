package model;

import excecao.RegraDeNegocioException;

import java.util.ArrayList;

public class QuestaoDiscursiva extends ItemAvaliacao {

    public QuestaoDiscursiva(Usuario autor, CompetenciaEnade competencia, ObjetoConhecimento objeto, Dificuldade dificuldade,
            String textoBase, String enunciado, String fonte) {
        super(autor, competencia, objeto, dificuldade, textoBase, enunciado, fonte);
    }

    @Override
    public String getTipo() {
        return "Discursiva";
    }

    @Override
    public ArrayList<AlternativaItem> getAlternativas() {
        return new ArrayList<>();
    }

    @Override
    public void adicionarAlternativa(AlternativaItem alternativa) {
        throw new RegraDeNegocioException("Questao discursiva nao tem alternativas.");
    }

    @Override
    protected void validarParaAprovacao() {
        exigir(getEnunciado().length() >= 20, "O enunciado da questao discursiva precisa explicar o que se espera.");
    }
}
