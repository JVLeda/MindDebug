package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarApagarMensagem implements EventHandler<ActionEvent> {
    private PainelChat painel;

    public AcaoConfirmarApagarMensagem(PainelChat painel) {
        this.painel = painel;
    }

    @Override
    public void handle(ActionEvent evento) {
        painel.apagar();
    }
}
