package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverMonitor implements EventHandler<ActionEvent> {
    private TelaMonitoresDaMateria tela;

    public AcaoConfirmarRemoverMonitor(TelaMonitoresDaMateria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.remover();
    }
}
