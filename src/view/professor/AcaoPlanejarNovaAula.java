package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoPlanejarNovaAula implements EventHandler<ActionEvent> {
    private TelaDashboard tela;

    public AcaoPlanejarNovaAula(TelaDashboard tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.abrirPlanejamento();
    }
}
