package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarFinalizarSimulado implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;

    public AcaoConfirmarFinalizarSimulado(TelaMeusSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.finalizar();
    }
}
