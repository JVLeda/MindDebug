package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoDesvincularObjetoDaAula implements EventHandler<ActionEvent> {
    private TelaAulas tela;

    public AcaoDesvincularObjetoDaAula(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.desvincularObjeto();
    }
}
