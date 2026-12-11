package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherAulaDoChat implements EventHandler<ActionEvent> {
    private TelaChatsPorAula tela;

    public AcaoEscolherAulaDoChat(TelaChatsPorAula tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.mostrarChatDaAula();
    }
}
