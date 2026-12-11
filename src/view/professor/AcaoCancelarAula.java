package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCancelarAula implements EventHandler<ActionEvent> {
    private TelaAulas tela;

    public AcaoCancelarAula(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.fecharFormulario();
    }
}
