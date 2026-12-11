package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRestaurarPermissoes implements EventHandler<ActionEvent> {
    private TelaPermissoes tela;

    public AcaoConfirmarRestaurarPermissoes(TelaPermissoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.restaurarPadrao();
    }
}
