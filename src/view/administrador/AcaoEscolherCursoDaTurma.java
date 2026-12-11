package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherCursoDaTurma implements EventHandler<ActionEvent> {
    private TelaEnturmacao tela;

    public AcaoEscolherCursoDaTurma(TelaEnturmacao tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarPeriodos();
    }
}
