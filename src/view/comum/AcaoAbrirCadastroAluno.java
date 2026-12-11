package view.comum;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAbrirCadastroAluno implements EventHandler<ActionEvent> {
    private TelaLogin tela;

    public AcaoAbrirCadastroAluno(TelaLogin tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.abrirCadastroAluno();
    }
}
