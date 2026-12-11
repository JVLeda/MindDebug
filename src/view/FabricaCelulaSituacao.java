package view;

import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.Callback;

// A coluna pede uma celula nova a cada linha; esta classe entrega a CelulaSituacao (POO 1.7 e 1.8).
public class FabricaCelulaSituacao<T> implements Callback<TableColumn<T, Object>, TableCell<T, Object>> {

    @Override
    public TableCell<T, Object> call(TableColumn<T, Object> coluna) {
        return new CelulaSituacao<T>();
    }
}
