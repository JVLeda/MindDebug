package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEncerrarSimulado implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoEncerrarSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaEncerrar();
    }
}
