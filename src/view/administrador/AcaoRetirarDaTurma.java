package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRetirarDaTurma implements EventHandler<ActionEvent> {
    private TelaEnturmacao tela;

    public AcaoRetirarDaTurma(TelaEnturmacao tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRetirar();
    }
}
