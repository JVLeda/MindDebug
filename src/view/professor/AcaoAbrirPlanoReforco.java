package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAbrirPlanoReforco implements EventHandler<ActionEvent> {
    private TelaPlanosReforco tela;

    public AcaoAbrirPlanoReforco(TelaPlanosReforco tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.abrirPlano();
    }
}
