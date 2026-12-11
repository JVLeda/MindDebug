package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherAlternativa implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;
    private int posicao;

    public AcaoEscolherAlternativa(TelaMeusSimulados tela, int posicao) {
        this.tela = tela;
        this.posicao = posicao;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.escolherAlternativa(posicao);
    }
}
