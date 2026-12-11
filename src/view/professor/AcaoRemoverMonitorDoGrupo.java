package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverMonitorDoGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEstudo tela;

    public AcaoRemoverMonitorDoGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.removerMonitor();
    }
}
