package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoNovaDisciplina implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoNovaDisciplina(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.novo();
    }
}
