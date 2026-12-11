package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoFiltrarPeriodoDasDisciplinas implements EventHandler<ActionEvent> {
    private TelaGestaoDisciplinas tela;

    public AcaoFiltrarPeriodoDasDisciplinas(TelaGestaoDisciplinas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarDisciplinas();
    }
}
