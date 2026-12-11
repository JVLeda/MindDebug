package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoComecarSimulado implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;

    public AcaoComecarSimulado(TelaMeusSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.comecar();
    }
}
