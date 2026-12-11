package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverHorario implements EventHandler<ActionEvent> {
    private TelaHorariosDosMonitores tela;

    public AcaoConfirmarRemoverHorario(TelaHorariosDosMonitores tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.remover();
    }
}
