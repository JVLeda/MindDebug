package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoSalvarCurso implements EventHandler<ActionEvent> {
    private TelaCursos tela;

    public AcaoSalvarCurso(TelaCursos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.salvar();
    }
}
