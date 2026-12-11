package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoProximaQuestao implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;

    public AcaoProximaQuestao(TelaMeusSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.proximaQuestao();
    }
}
