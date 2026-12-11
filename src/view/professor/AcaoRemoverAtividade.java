package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoRemoverAtividade implements EventHandler<ActionEvent> {
    private TelaAtividadesDosGrupos tela;

    public AcaoRemoverAtividade(TelaAtividadesDosGrupos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.pedirParaRemover();
    }
}
