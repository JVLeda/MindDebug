package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherPeriodoDaTurma implements EventHandler<ActionEvent> {
    private TelaEnturmacao tela;

    public AcaoEscolherPeriodoDaTurma(TelaEnturmacao tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarDisciplinas();
    }
}
