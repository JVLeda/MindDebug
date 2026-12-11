package view.professor;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoEscolherGrupoDasAtividades implements EventHandler<ActionEvent> {
    private TelaAtividadesDosGrupos tela;

    public AcaoEscolherGrupoDasAtividades(TelaAtividadesDosGrupos tela) {
        this.tela = tela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tela.atualizarAtividades();
    }
}
