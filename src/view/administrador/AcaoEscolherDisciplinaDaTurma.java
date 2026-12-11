package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherDisciplinaDaTurma implements EventHandler<ActionEvent> {
    private TelaEnturmacao tela;

    public AcaoEscolherDisciplinaDaTurma(TelaEnturmacao tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarIntegrantes();
    }
}
