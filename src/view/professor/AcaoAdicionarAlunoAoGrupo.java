package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAdicionarAlunoAoGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEstudo tela;

    public AcaoAdicionarAlunoAoGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.adicionarAluno();
    }
}
