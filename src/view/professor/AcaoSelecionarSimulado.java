package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

public class AcaoSelecionarSimulado implements EventHandler<MouseEvent> {
    private TelaSimulados tela;

    public AcaoSelecionarSimulado(TelaSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.atualizarDetalhes();
    }
}
