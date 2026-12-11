package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverAula implements EventHandler<ActionEvent> {
    private TelaAulas tela;

    public AcaoRemoverAula(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
