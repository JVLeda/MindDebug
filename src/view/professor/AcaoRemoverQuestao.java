package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverQuestao implements EventHandler<ActionEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoRemoverQuestao(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
