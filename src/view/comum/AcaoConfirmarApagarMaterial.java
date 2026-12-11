package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarApagarMaterial implements EventHandler<ActionEvent> {
    private TelaMateriais tela;

    public AcaoConfirmarApagarMaterial(TelaMateriais tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.apagar();
    }
}
