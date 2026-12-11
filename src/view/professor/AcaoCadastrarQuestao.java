package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCadastrarQuestao implements EventHandler<ActionEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoCadastrarQuestao(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.cadastrar();
    }
}
