package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCadastrarAluno implements EventHandler<ActionEvent> {
    private TelaCadastroAluno tela;

    public AcaoCadastrarAluno(TelaCadastroAluno tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.cadastrar();
    }
}
