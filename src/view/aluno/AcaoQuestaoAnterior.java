package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoQuestaoAnterior implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;

    public AcaoQuestaoAnterior(TelaMeusSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.questaoAnterior();
    }
}
