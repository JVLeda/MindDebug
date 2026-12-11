package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import model.ItemMenu;

public class AcaoAbrirItemMenu implements EventHandler<ActionEvent> {
    private JanelaPrincipal janela;
    private ItemMenu item;

    public AcaoAbrirItemMenu(JanelaPrincipal janela, ItemMenu item) {
        this.janela = janela;
        this.item = item;
    }

    @Override
    public void handle(ActionEvent evento) {
        janela.abrir(item);
    }
}
