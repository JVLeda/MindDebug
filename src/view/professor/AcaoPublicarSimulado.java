package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoPublicarSimulado implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoPublicarSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaPublicar();
    }
}
