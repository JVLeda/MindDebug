package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoExcluirGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEstudo tela;

    public AcaoExcluirGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaExcluir();
    }
}
