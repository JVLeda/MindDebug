package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoVerMediaDaTurma implements EventHandler<ActionEvent> {
    private TelaFeedback tela;

    public AcaoVerMediaDaTurma(TelaFeedback tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.mostrarMediaDaTurma();
    }
}
