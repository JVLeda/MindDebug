package model;

import excecao.RegraDeNegocioException;

import java.util.ArrayList;
import java.util.Date;

public class Participacao extends Entidade {
    private Simulado simulado;
    private Estudante estudante;
    private Date dataInicio;
    private boolean finalizada;
    private boolean percepcaoEnviada;
    private ArrayList<RespostaObjetiva> respostasObjetivas = new ArrayList<>();
    private ArrayList<RespostaDiscursiva> respostasDiscursivas = new ArrayList<>();

    public Participacao(Simulado simulado, Estudante estudante, Date dataInicio) {
        this.simulado = simulado;
        this.estudante = estudante;
        this.dataInicio = dataInicio;
    }

    public RespostaObjetiva responderObjetiva(ItemAvaliacao item, AlternativaItem alternativa) {
        exigirAberta();
        RespostaObjetiva anterior = buscarRespostaObjetiva(item);
        if (anterior != null) {
            anterior.trocarAlternativa(alternativa);
            return anterior;
        }
        RespostaObjetiva resposta = new RespostaObjetiva(item, alternativa);
        respostasObjetivas.add(resposta);
        return resposta;
    }

    public RespostaDiscursiva responderDiscursiva(ItemAvaliacao item, String texto) {
        exigirAberta();
        RespostaDiscursiva anterior = buscarRespostaDiscursiva(item);
        if (anterior != null) {
            anterior.trocarTexto(texto);
            return anterior;
        }
        RespostaDiscursiva resposta = new RespostaDiscursiva(item, texto);
        respostasDiscursivas.add(resposta);
        return resposta;
    }

    public void carregarResposta(RespostaObjetiva resposta) {
        respostasObjetivas.add(resposta);
    }

    public void carregarResposta(RespostaDiscursiva resposta) {
        respostasDiscursivas.add(resposta);
    }

    public void finalizar() {
        exigirAberta();
        finalizada = true;
    }

    public void marcarFinalizada() {
        finalizada = true;
    }

    public void marcarPercepcaoEnviada() {
        percepcaoEnviada = true;
    }

    public RespostaObjetiva buscarRespostaObjetiva(ItemAvaliacao item) {
        for (RespostaObjetiva resposta : respostasObjetivas) {
            if (resposta.getItem() == item) {
                return resposta;
            }
        }
        return null;
    }

    public RespostaDiscursiva buscarRespostaDiscursiva(ItemAvaliacao item) {
        for (RespostaDiscursiva resposta : respostasDiscursivas) {
            if (resposta.getItem() == item) {
                return resposta;
            }
        }
        return null;
    }

    public int contarSemResposta() {
        int faltam = 0;
        for (ItemAvaliacao item : simulado.getItens()) {
            if (buscarRespostaObjetiva(item) == null && buscarRespostaDiscursiva(item) == null) {
                faltam++;
            }
        }
        return faltam;
    }

    // O percentual e -1 quando nao ha respostas para calcular.
    public double percentualNos(ArrayList<ItemAvaliacao> itens) {
        int objetivas = 0;
        int acertos = 0;
        for (ItemAvaliacao item : itens) {
            if (item.isObjetiva()) {
                objetivas++;
                RespostaObjetiva resposta = buscarRespostaObjetiva(item);
                if (resposta != null && resposta.isAcertou()) {
                    acertos++;
                }
            }
        }
        if (objetivas == 0) {
            return -1;
        }
        return acertos * 100.0 / objetivas;
    }

    public double percentualDeAcertos() {
        return percentualNos(simulado.getItens());
    }

    public Simulado getSimulado() {
        return simulado;
    }

    public Estudante getEstudante() {
        return estudante;
    }

    public Date getDataInicio() {
        return dataInicio;
    }

    public boolean isFinalizada() {
        return finalizada;
    }

    public boolean isPercepcaoEnviada() {
        return percepcaoEnviada;
    }

    public ArrayList<RespostaObjetiva> getRespostasObjetivas() {
        return respostasObjetivas;
    }

    public ArrayList<RespostaDiscursiva> getRespostasDiscursivas() {
        return respostasDiscursivas;
    }

    private void exigirAberta() {
        if (finalizada) {
            throw new RegraDeNegocioException("O simulado ja foi finalizado; as respostas nao mudam mais.");
        }
    }
}
