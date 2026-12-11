package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEntregarAtividade implements EventHandler<ActionEvent> {
    private TelaMinhasAtividades tela;

    public AcaoEntregarAtividade(TelaMinhasAtividades tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.entregar();
    }
}
