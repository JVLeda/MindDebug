package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEditarUsuario implements EventHandler<ActionEvent> {
    private TelaUsuarios tela;

    public AcaoEditarUsuario(TelaUsuarios tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.editarSelecionado();
    }
}
