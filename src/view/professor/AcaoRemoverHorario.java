package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverHorario implements EventHandler<ActionEvent> {
    private TelaHorariosDosMonitores tela;

    public AcaoRemoverHorario(TelaHorariosDosMonitores tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
