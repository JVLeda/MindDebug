package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoVincularObjetoAAula implements EventHandler<ActionEvent> {
    private TelaAulas tela;

    public AcaoVincularObjetoAAula(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.vincularObjeto();
    }
}
