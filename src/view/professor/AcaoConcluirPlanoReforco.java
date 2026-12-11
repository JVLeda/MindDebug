package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConcluirPlanoReforco implements EventHandler<ActionEvent> {
    private TelaPlanosReforco tela;

    public AcaoConcluirPlanoReforco(TelaPlanosReforco tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.concluirPlano();
    }
}
