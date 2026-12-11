package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoReativarUsuario implements EventHandler<ActionEvent> {
    private TelaUsuarios tela;

    public AcaoReativarUsuario(TelaUsuarios tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.reativar();
    }
}
