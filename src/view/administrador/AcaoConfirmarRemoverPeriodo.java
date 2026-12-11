package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverPeriodo implements EventHandler<ActionEvent> {
    private TelaPeriodos tela;

    public AcaoConfirmarRemoverPeriodo(TelaPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.remover();
    }
}
