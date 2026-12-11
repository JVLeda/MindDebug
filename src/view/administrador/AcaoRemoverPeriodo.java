package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverPeriodo implements EventHandler<ActionEvent> {
    private TelaPeriodos tela;

    public AcaoRemoverPeriodo(TelaPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
