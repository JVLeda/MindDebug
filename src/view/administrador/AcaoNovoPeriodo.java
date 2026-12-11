package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoNovoPeriodo implements EventHandler<ActionEvent> {
    private TelaPeriodos tela;

    public AcaoNovoPeriodo(TelaPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.novo();
    }
}
