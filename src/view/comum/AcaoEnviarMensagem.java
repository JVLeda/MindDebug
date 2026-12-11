package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEnviarMensagem implements EventHandler<ActionEvent> {
    private PainelChat painel;

    public AcaoEnviarMensagem(PainelChat painel) {
        this.painel = painel;
    }

    @Override
    public void handle(ActionEvent evento) {
        painel.enviar();
    }
}
