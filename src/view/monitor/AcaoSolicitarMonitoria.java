package view.monitor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSolicitarMonitoria implements EventHandler<ActionEvent> {
    private TelaMonitoria tela;

    public AcaoSolicitarMonitoria(TelaMonitoria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.solicitar();
    }
}
