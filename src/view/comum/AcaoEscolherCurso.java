package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherCurso implements EventHandler<ActionEvent> {
    private TelaEscolherDisciplina tela;

    public AcaoEscolherCurso(TelaEscolherDisciplina tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarPeriodos();
    }
}
