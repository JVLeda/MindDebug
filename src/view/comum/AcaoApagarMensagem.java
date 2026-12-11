package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoApagarMensagem implements EventHandler<ActionEvent> {
    private PainelChat painel;

    public AcaoApagarMensagem(PainelChat painel) {
        this.painel = painel;
    }

    @Override
    public void handle(ActionEvent evento) {
        painel.pedirParaApagar();
    }
}
