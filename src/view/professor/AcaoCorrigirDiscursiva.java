package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoCorrigirDiscursiva implements EventHandler<ActionEvent> {
    private TelaSimulados tela;

    public AcaoCorrigirDiscursiva(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.corrigir();
    }
}
