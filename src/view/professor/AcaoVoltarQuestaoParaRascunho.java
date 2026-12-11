package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoVoltarQuestaoParaRascunho implements EventHandler<ActionEvent> {
    private TelaBancoDeQuestoes tela;

    public AcaoVoltarQuestaoParaRascunho(TelaBancoDeQuestoes tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.voltarParaRascunho();
    }
}
