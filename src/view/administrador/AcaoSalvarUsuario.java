package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSalvarUsuario implements EventHandler<ActionEvent> {
    private TelaUsuarios tela;

    public AcaoSalvarUsuario(TelaUsuarios tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.salvar();
    }
}
