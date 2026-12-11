package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherComponenteDaQuestao implements EventHandler<ActionEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoEscolherComponenteDaQuestao(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarMatriz();
    }
}
