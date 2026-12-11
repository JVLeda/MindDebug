package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;

public class AcaoBuscarNaTabela implements EventHandler<ActionEvent> {
    private TabelaComBusca<?> tabela;

    public AcaoBuscarNaTabela(TabelaComBusca<?> tabela) {
        this.tabela = tabela;
    }

    @Override
    public void handle(ActionEvent evento) {
        tabela.filtrar();
    }
}
