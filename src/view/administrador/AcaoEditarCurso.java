package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEditarCurso implements EventHandler<ActionEvent> {
    private TelaCursos tela;

    public AcaoEditarCurso(TelaCursos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.editarSelecionado();
    }
}
