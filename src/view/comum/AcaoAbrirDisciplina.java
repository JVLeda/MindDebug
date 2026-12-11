package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAbrirDisciplina implements EventHandler<ActionEvent> {
    private TelaEscolherDisciplina tela;

    public AcaoAbrirDisciplina(TelaEscolherDisciplina tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.abrirDisciplina();
    }
}
