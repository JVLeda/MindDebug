package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarExcluirGrupo implements EventHandler<ActionEvent> {
    private TelaGruposEstudo tela;

    public AcaoConfirmarExcluirGrupo(TelaGruposEstudo tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.excluir();
    }
}
