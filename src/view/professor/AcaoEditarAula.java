package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEditarAula implements EventHandler<ActionEvent> {
    private TelaAulas tela;

    public AcaoEditarAula(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.editarSelecionada();
    }
}
