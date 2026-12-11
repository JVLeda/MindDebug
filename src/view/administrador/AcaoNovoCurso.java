package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoNovoCurso implements EventHandler<ActionEvent> {
    private TelaCursos tela;

    public AcaoNovoCurso(TelaCursos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.novo();
    }
}
