package view.aluno;

import javafx.event.EventHandler;
import javafx.scene.input.MouseEvent;

public class AcaoSelecionarMinhaAtividade implements EventHandler<MouseEvent> {
    private TelaMinhasAtividades tela;

    public AcaoSelecionarMinhaAtividade(TelaMinhasAtividades tela) {
        this.tela = tela;
    }

    @Override
    public void handle(MouseEvent evento) {
        tela.mostrarAtividade();
    }
}
