package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoAtribuirAtividade implements EventHandler<ActionEvent> {
    private TelaAtividadesDosGrupos tela;

    public AcaoAtribuirAtividade(TelaAtividadesDosGrupos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atribuir();
    }
}
