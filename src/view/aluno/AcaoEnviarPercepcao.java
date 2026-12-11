package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEnviarPercepcao implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;

    public AcaoEnviarPercepcao(TelaMeusSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.enviarPercepcao();
    }
}
