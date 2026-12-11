package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCriarSimulado implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoCriarSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.criar();
    }
}
