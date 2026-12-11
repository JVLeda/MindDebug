package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCriarAula implements EventHandler<ActionEvent> {
    private TelaAulas tela;

    public AcaoCriarAula(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.criar();
    }
}
