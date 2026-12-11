package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherCursoDosPeriodos implements EventHandler<ActionEvent> {
    private TelaPeriodos tela;

    public AcaoEscolherCursoDosPeriodos(TelaPeriodos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizar();
    }
}
