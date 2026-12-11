package app;

import controller.SistemaMindDebug;
import dao.BancoDao;
import dao.BancoDados;
import excecao.MindDebugException;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import view.JanelaPrincipal;

public class AplicacaoMindDebug extends Application {

    // Chamado pelo app.Main; launch abre a janela e chama start.
    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage palco) {
        try {
            BancoDados banco = new BancoDao().carregar();
            SistemaMindDebug sistema = new SistemaMindDebug(banco);
            new JanelaPrincipal(palco, sistema).mostrar();
        } catch (MindDebugException erro) {
            mostrarFalhaAoAbrir(palco, erro.getMessage());
        }
    }

    private void mostrarFalhaAoAbrir(Stage palco, String motivo) {
        Label titulo = new Label("Nao foi possivel abrir o MindDebug");
        titulo.getStyleClass().add("titulo-tela");
        Label detalhe = new Label(motivo);
        detalhe.setWrapText(true);
        detalhe.getStyleClass().add("mensagem-erro");
        Button fechar = new Button("Fechar");
        fechar.setOnAction(new AcaoFecharSistema(palco));

        VBox raiz = new VBox(16);
        raiz.getStyleClass().add("tela");
        raiz.getChildren().addAll(titulo, detalhe, fechar);

        Scene cena = new Scene(raiz, 640, 280);
        JanelaPrincipal.aplicarEstilo(cena);
        JanelaPrincipal.aplicarIcone(palco);
        palco.setTitle("MindDebug");
        palco.setScene(cena);
        palco.show();
    }
}
