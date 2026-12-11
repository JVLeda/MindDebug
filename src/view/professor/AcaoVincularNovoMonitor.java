package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoVincularNovoMonitor implements EventHandler<ActionEvent> {
    private TelaDashboard tela;

    public AcaoVincularNovoMonitor(TelaDashboard tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.abrirMonitores();
    }
}
