package view.professor;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

public class AcaoSelecionarAtividade implements EventHandler<MouseEvent> {
    private TelaAtividadesDosGrupos tela;

    public AcaoSelecionarAtividade(TelaAtividadesDosGrupos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.atualizarEntregas();
    }
}
