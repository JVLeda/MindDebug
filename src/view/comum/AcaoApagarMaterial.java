package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoApagarMaterial implements EventHandler<ActionEvent> {
    private TelaMateriais tela;

    public AcaoApagarMaterial(TelaMateriais tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaApagar();
    }
}
