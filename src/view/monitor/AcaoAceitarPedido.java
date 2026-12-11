package view.monitor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAceitarPedido implements EventHandler<ActionEvent> {
    private TelaMonitoria tela;

    public AcaoAceitarPedido(TelaMonitoria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.aceitar();
    }
}
