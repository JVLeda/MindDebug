package view.comum;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

public class AcaoSelecionarGrupoDaConversa implements EventHandler<MouseEvent> {
    private TelaGruposEConversas tela;

    public AcaoSelecionarGrupoDaConversa(TelaGruposEConversas tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.mostrarGrupo();
    }
}
