package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCadastrarMonitor implements EventHandler<ActionEvent> {
    private TelaMonitoresDaMateria tela;

    public AcaoCadastrarMonitor(TelaMonitoresDaMateria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.cadastrar();
    }
}
