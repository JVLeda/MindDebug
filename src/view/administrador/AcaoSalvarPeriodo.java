package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSalvarPeriodo implements EventHandler<ActionEvent> {
    private TelaPeriodos tela;

    public AcaoSalvarPeriodo(TelaPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.salvar();
    }
}
