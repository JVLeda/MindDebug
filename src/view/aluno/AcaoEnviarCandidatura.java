package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEnviarCandidatura implements EventHandler<ActionEvent> {
    private TelaCandidatura tela;

    public AcaoEnviarCandidatura(TelaCandidatura tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.enviar();
    }
}
