package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoDesignarProfessor implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoDesignarProfessor(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.designarProfessor();
    }
}
