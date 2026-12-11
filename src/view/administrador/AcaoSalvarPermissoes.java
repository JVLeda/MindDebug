package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSalvarPermissoes implements EventHandler<ActionEvent> {
    private TelaPermissoes tela;

    public AcaoSalvarPermissoes(TelaPermissoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.salvar();
    }
}
