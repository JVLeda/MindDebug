package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverProfessorDaDisciplina implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoRemoverProfessorDaDisciplina(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.removerProfessor();
    }
}
