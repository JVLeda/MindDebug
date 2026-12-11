package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSairDaTrocaDeSenha implements EventHandler<ActionEvent> {
    private TelaTrocaSenha tela;

    public AcaoSairDaTrocaDeSenha(TelaTrocaSenha tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.sair();
    }
}
