package view.monitor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRecusarPedido implements EventHandler<ActionEvent> {
    private TelaMonitoria tela;

    public AcaoRecusarPedido(TelaMonitoria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.recusar();
    }
}
