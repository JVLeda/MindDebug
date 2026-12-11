package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSair implements EventHandler<ActionEvent> {
    private JanelaPrincipal janela;

    public AcaoSair(JanelaPrincipal janela) {
        this.janela = janela;
    }

    @Override
    public void handle(ActionEvent evento) {
        janela.sair();
    }
}
