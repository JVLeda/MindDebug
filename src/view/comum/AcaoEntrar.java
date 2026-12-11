package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEntrar implements EventHandler<ActionEvent> {
    private TelaLogin tela;

    public AcaoEntrar(TelaLogin tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.entrar();
    }
}
