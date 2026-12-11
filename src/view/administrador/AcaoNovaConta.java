package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoNovaConta implements EventHandler<ActionEvent> {
    private TelaUsuarios tela;

    public AcaoNovaConta(TelaUsuarios tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.novo();
    }
}
