package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherDiagnostico implements EventHandler<ActionEvent> {
    private TelaPlanosReforco tela;

    public AcaoEscolherDiagnostico(TelaPlanosReforco tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarSugestao();
    }
}
