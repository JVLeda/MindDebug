package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoTrocarMinhaSenha implements EventHandler<ActionEvent> {
    private JanelaPrincipal janela;

    public AcaoTrocarMinhaSenha(JanelaPrincipal janela) {
        this.janela = janela;
    }

    @Override
    public void handle(ActionEvent evento) {
        janela.mostrarTrocaDeSenha();
    }
}
