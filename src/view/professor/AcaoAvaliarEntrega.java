package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAvaliarEntrega implements EventHandler<ActionEvent> {
    private TelaAtividadesDosGrupos tela;

    public AcaoAvaliarEntrega(TelaAtividadesDosGrupos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.avaliar();
    }
}
