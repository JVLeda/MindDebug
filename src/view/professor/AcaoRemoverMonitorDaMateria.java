package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverMonitorDaMateria implements EventHandler<ActionEvent> {
    private TelaMonitoresDaMateria tela;

    public AcaoRemoverMonitorDaMateria(TelaMonitoresDaMateria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
