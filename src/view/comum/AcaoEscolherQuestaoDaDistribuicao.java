package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherQuestaoDaDistribuicao implements EventHandler<ActionEvent> {
    private TelaResultadosSimulados tela;

    public AcaoEscolherQuestaoDaDistribuicao(TelaResultadosSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarDistribuicao();
    }
}
