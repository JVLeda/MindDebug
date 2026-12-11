package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEditarPeriodo implements EventHandler<ActionEvent> {
    private TelaPeriodos tela;

    public AcaoEditarPeriodo(TelaPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.editarSelecionado();
    }
}
