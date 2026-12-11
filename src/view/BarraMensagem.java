package view;

import javafx.scene.control.Label;

public class BarraMensagem extends Label {
    private static final String SUCESSO = "mensagem-sucesso";
    private static final String ERRO = "mensagem-erro";
    private static final String AVISO = "mensagem-aviso";

    public BarraMensagem() {
        setWrapText(true);
        setMaxWidth(Double.MAX_VALUE);
        limpar();
    }

    public void mostrarSucesso(String texto) {
        mostrar(texto, SUCESSO);
    }

    public void mostrarErro(String texto) {
        mostrar(texto, ERRO);
    }

    public void mostrarAviso(String texto) {
        mostrar(texto, AVISO);
    }

    public void limpar() {
        setText("");
        setVisible(false);
        setManaged(false);
    }

    private void mostrar(String texto, String estilo) {
        getStyleClass().removeAll(SUCESSO, ERRO, AVISO);
        getStyleClass().add(estilo);
        setText(texto);
        setVisible(true);
        setManaged(true);
    }
}
