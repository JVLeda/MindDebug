package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoNovaAula implements EventHandler<ActionEvent> {
    private TelaAulas tela;

    public AcaoNovaAula(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.alternarFormulario();
    }
}
