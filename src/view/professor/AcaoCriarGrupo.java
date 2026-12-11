package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCriarGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEstudo tela;

    public AcaoCriarGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.criar();
    }
}
