package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherSimuladoDosResultados implements EventHandler<ActionEvent> {
    private TelaResultadosSimulados tela;

    public AcaoEscolherSimuladoDosResultados(TelaResultadosSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizar();
    }
}
