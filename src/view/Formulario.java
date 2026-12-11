package view;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

public class Formulario extends GridPane {
    private int linha;

    public Formulario() {
        setHgap(12);
        setVgap(10);
    }

    public void adicionarCampo(String rotulo, Node campo) {
        Label texto = new Label(rotulo);
        texto.getStyleClass().add("rotulo");
        add(texto, 0, linha);
        add(campo, 1, linha);
        GridPane.setHgrow(campo, Priority.ALWAYS);
        linha++;
    }

    // Sobrecarga (POO 1.5/1.6): um, dois ou tres botoes alinhados a direita.
    public void adicionarBotoes(Button botao) {
        HBox caixa = criarLinhaDeBotoes();
        caixa.getChildren().add(botao);
    }

    public void adicionarBotoes(Button primeiro, Button segundo) {
        HBox caixa = criarLinhaDeBotoes();
        caixa.getChildren().addAll(primeiro, segundo);
    }

    public void adicionarBotoes(Button primeiro, Button segundo, Button terceiro) {
        HBox caixa = criarLinhaDeBotoes();
        caixa.getChildren().addAll(primeiro, segundo, terceiro);
    }

    private HBox criarLinhaDeBotoes() {
        HBox caixa = new HBox(8);
        caixa.setAlignment(Pos.CENTER_RIGHT);
        add(caixa, 0, linha, 2, 1);
        linha++;
        return caixa;
    }

    public void adicionarLinhaInteira(Node conteudo) {
        add(conteudo, 0, linha, 2, 1);
        linha++;
    }
}
