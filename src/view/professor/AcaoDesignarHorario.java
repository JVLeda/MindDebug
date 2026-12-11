package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoDesignarHorario implements EventHandler<ActionEvent> {
    private TelaHorariosDosMonitores tela;

    public AcaoDesignarHorario(TelaHorariosDosMonitores tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.designar();
    }
}
