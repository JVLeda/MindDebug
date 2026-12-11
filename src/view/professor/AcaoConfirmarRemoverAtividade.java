package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoConfirmarRemoverAtividade implements EventHandler<ActionEvent> {
    private TelaAtividadesDosGrupos tela;

    public AcaoConfirmarRemoverAtividade(TelaAtividadesDosGrupos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.remover();
    }
}
