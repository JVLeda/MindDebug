package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarDesativarUsuario implements EventHandler<ActionEvent> {
    private TelaUsuarios tela;

    public AcaoConfirmarDesativarUsuario(TelaUsuarios tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.desativar();
    }
}
