package view.administrador;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoMostrarMaisAcoes implements EventHandler<ActionEvent> {
    private TelaPainelAdministrador tela;

    public AcaoMostrarMaisAcoes(TelaPainelAdministrador tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.mostrarMaisAcoes();
    }
}
