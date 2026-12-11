package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

public class AcaoSelecionarAulaDosObjetos implements EventHandler<MouseEvent> {
    private TelaAulas tela;

    public AcaoSelecionarAulaDosObjetos(TelaAulas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.atualizarObjetos();
    }
}
