package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAprovarCandidatura implements EventHandler<ActionEvent> {
    private TelaMonitoresDaMateria tela;

    public AcaoAprovarCandidatura(TelaMonitoresDaMateria tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.aprovarCandidatura();
    }
}
