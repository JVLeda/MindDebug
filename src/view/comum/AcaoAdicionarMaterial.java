package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAdicionarMaterial implements EventHandler<ActionEvent> {
    private TelaMateriais tela;

    public AcaoAdicionarMaterial(TelaMateriais tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.adicionar();
    }
}
