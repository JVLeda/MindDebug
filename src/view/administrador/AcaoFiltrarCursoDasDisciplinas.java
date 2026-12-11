package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoFiltrarCursoDasDisciplinas implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoFiltrarCursoDasDisciplinas(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarPeriodos();
    }
}
