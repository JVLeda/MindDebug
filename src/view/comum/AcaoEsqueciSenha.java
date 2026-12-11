package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEsqueciSenha implements EventHandler<ActionEvent> {
    private TelaLogin tela;

    public AcaoEsqueciSenha(TelaLogin tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.mostrarAjudaDaSenha();
    }
}
