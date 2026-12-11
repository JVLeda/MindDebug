package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoLimparBusca implements EventHandler<ActionEvent> {
    private TabelaComBusca<?> tabela;

    public AcaoLimparBusca(TabelaComBusca<?> tabela) {
        this.tabela = tabela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tabela.limparBusca();
    }
}
