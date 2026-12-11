package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAdicionarQuestaoAoSimulado implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoAdicionarQuestaoAoSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.adicionarQuestao();
    }
}
