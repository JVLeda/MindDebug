package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherPeriodo implements EventHandler<ActionEvent> {
    private TelaEscolherDisciplina tela;

    public AcaoEscolherPeriodo(TelaEscolherDisciplina tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarMaterias();
    }
}
