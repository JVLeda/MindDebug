package view;

import javafx.scene.control.TableCell;

// Celula da coluna Situacao: o texto ganha a cor do status (a cor sempre acompanha o nome).
public class CelulaSituacao<T> extends TableCell<T, Object> {

    @Override
    protected void updateItem(Object item, boolean vazia) {
        super.updateItem(item, vazia);
        getStyleClass().removeAll("situacao-critico", "situacao-regular", "situacao-satisfatorio", "situacao-sem-dados");
        if (vazia || item == null) {
            setText(null);
            return;
        }
        String situacao = item.toString();
        setText(situacao);
        if (situacao.equals("Critico")) {
            getStyleClass().add("situacao-critico");
        } else if (situacao.equals("Regular")) {
            getStyleClass().add("situacao-regular");
        } else if (situacao.equals("Satisfatorio")) {
            getStyleClass().add("situacao-satisfatorio");
        } else {
            getStyleClass().add("situacao-sem-dados");
        }
    }
}
