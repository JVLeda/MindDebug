package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEntrarNoGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEConversas tela;

    public AcaoEntrarNoGrupo(TelaGruposEConversas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.entrarNoGrupo();
    }
}
