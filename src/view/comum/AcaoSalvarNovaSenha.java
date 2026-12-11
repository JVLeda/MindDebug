package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSalvarNovaSenha implements EventHandler<ActionEvent> {
    private TelaTrocaSenha tela;

    public AcaoSalvarNovaSenha(TelaTrocaSenha tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.salvar();
    }
}
