package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAdicionarMonitorAoGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEstudo tela;

    public AcaoAdicionarMonitorAoGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.adicionarMonitor();
    }
}
