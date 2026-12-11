package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRetirarDaTurma implements EventHandler<ActionEvent> {
    private TelaEnturmacao tela;

    public AcaoConfirmarRetirarDaTurma(TelaEnturmacao tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.retirar();
    }
}
