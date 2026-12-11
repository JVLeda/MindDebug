package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAlternarTema implements EventHandler<ActionEvent> {
    private JanelaPrincipal janela;

    public AcaoAlternarTema(JanelaPrincipal janela) {
        this.janela = janela;
    }

    @Override
    public void handle(ActionEvent evento) {
        janela.alternarTema();
    }
}
