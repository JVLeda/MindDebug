package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAprovarQuestao implements EventHandler<ActionEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoAprovarQuestao(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.aprovar();
    }
}
