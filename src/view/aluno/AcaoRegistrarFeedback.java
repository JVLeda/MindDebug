package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRegistrarFeedback implements EventHandler<ActionEvent> {
    private TelaFeedback tela;

    public AcaoRegistrarFeedback(TelaFeedback tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.registrar();
    }
}
