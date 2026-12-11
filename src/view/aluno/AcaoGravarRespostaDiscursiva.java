package view.aluno;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoGravarRespostaDiscursiva implements EventHandler<ActionEvent> {
    private TelaMeusSimulados tela;

    public AcaoGravarRespostaDiscursiva(TelaMeusSimulados tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.gravarDiscursiva();
    }
}
