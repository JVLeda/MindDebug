package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRecusarCandidatura implements EventHandler<ActionEvent> {
    private TelaMonitoresDaMateria tela;

    public AcaoRecusarCandidatura(TelaMonitoresDaMateria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.recusarCandidatura();
    }
}
