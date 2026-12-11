package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverDisciplina implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoConfirmarRemoverDisciplina(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.remover();
    }
}
