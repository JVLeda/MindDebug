package view;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;

public class CaixaConfirmacao extends HBox {

    public CaixaConfirmacao(TelaBase tela, String pergunta, EventHandler<ActionEvent> acaoConfirmar) {
        super(12);
        getStyleClass().add("caixa-confirmacao");

        Label texto = new Label(pergunta);
        texto.setWrapText(true);

        Button confirmar = new Button("Confirmar");
        confirmar.getStyleClass().add("botao-perigo");
        confirmar.setOnAction(acaoConfirmar);

        Button cancelar = new Button("Cancelar");
        cancelar.setOnAction(new AcaoCancelarConfirmacao(tela));

        getChildren().addAll(texto, confirmar, cancelar);
    }
}
