package model;

import java.util.HashMap;

public class RespostaDiscursiva extends Entidade {
    private ItemAvaliacao item;
    private String texto;
    private boolean corrigida;
    private HashMap<CriterioRubrica, Integer> notas = new HashMap<>();
    private String comentario = "";

    public RespostaDiscursiva(ItemAvaliacao item, String texto) {
        this.item = item;
        this.texto = texto;
    }

    public void trocarTexto(String novoTexto) {
        this.texto = novoTexto;
    }

    public void corrigir(HashMap<CriterioRubrica, Integer> notasPorCriterio, String comentarioGeral) {
        notas = new HashMap<>(notasPorCriterio);
        comentario = comentarioGeral;
        corrigida = true;
    }

    // A nota e a media dos criterios da rubrica; sem correcao, vale zero.
    public double calcularNota() {
        if (!corrigida || notas.isEmpty()) {
            return 0;
        }
        int soma = 0;
        for (CriterioRubrica criterio : CriterioRubrica.values()) {
            soma += getNota(criterio);
        }
        return soma / (double) CriterioRubrica.values().length;
    }

    public int getNota(CriterioRubrica criterio) {
        Integer nota = notas.get(criterio);
        if (nota == null) {
            return 0;
        }
        return nota;
    }

    public ItemAvaliacao getItem() {
        return item;
    }

    public String getTexto() {
        return texto;
    }

    public boolean isCorrigida() {
        return corrigida;
    }

    public String getComentario() {
        return comentario;
    }
}
