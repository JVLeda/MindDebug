package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCancelarConfirmacao implements EventHandler<ActionEvent> {
    private TelaBase tela;

    public AcaoCancelarConfirmacao(TelaBase tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.fecharConfirmacao();
    }
}
