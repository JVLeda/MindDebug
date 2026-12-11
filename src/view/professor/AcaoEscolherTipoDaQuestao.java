package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherTipoDaQuestao implements EventHandler<ActionEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoEscolherTipoDaQuestao(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarTipo();
    }
}
