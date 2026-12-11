package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarPublicarSimulado implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoConfirmarPublicarSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.publicar();
    }
}
