package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverQuestao implements EventHandler<ActionEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoConfirmarRemoverQuestao(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.remover();
    }
}
