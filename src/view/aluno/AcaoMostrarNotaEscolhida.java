package view.aluno;

import javafx.event.EventHandler;
import javafx.scene.input.InputEvent;

public class AcaoMostrarNotaEscolhida implements EventHandler<InputEvent> {
    private TelaFeedback tela;

    public AcaoMostrarNotaEscolhida(TelaFeedback tela) {
        this.tela = tela;
    }

    @Override
    public void handle(InputEvent evento) {
        tela.mostrarNotaEscolhida();
    }
}
