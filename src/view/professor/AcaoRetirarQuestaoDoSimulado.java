package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRetirarQuestaoDoSimulado implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoRetirarQuestaoDoSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.retirarQuestao();
    }
}
