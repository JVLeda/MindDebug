package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRestaurarPermissoesPadrao implements EventHandler<ActionEvent> {
    private TelaPermissoes tela;

    public AcaoRestaurarPermissoesPadrao(TelaPermissoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRestaurar();
    }
}
