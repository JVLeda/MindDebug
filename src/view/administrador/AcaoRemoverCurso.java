package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverCurso implements EventHandler<ActionEvent> {
    private TelaCursos tela;

    public AcaoRemoverCurso(TelaCursos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
