package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverDisciplina implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoRemoverDisciplina(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
