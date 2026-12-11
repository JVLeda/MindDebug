package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverCurso implements EventHandler<ActionEvent> {
    private TelaCursos tela;

    public AcaoConfirmarRemoverCurso(TelaCursos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.remover();
    }
}
