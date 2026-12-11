package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarEncerrarSimulado implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoConfirmarEncerrarSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.encerrar();
    }
}
