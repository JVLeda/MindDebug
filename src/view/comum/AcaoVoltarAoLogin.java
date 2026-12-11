package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoVoltarAoLogin implements EventHandler<ActionEvent> {
    private TelaCadastroAluno tela;

    public AcaoVoltarAoLogin(TelaCadastroAluno tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.voltarAoLogin();
    }
}
