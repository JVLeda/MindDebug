package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverAlunoDoGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEstudo tela;

    public AcaoRemoverAlunoDoGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.removerAluno();
    }
}
