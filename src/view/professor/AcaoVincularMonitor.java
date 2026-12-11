package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoVincularMonitor implements EventHandler<ActionEvent> {
    private TelaMonitoresDaMateria tela;

    public AcaoVincularMonitor(TelaMonitoresDaMateria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.vincular();
    }
}
