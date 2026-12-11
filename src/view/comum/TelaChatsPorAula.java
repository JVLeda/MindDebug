package view.comum;

import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.layout.VBox;
import model.Aula;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaChatsPorAula extends TelaBase {
    private ComboBox<Aula> aulas;
    private VBox areaDoChat;

    public TelaChatsPorAula(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Chats por aula";
    }

    @Override
    protected Node montarConteudo() {
        aulas = new ComboBox<>();
        aulas.getItems().setAll(getMateriaAberta().getAulas());
        aulas.setOnAction(new AcaoEscolherAulaDoChat(this));
        areaDoChat = new VBox();

        Formulario filtro = new Formulario();
        filtro.adicionarCampo("Aula", aulas);

        VBox conteudo = new VBox(12);
        conteudo.getChildren().addAll(filtro, areaDoChat);
        aulas.getSelectionModel().selectFirst();
        mostrarChatDaAula();
        return conteudo;
    }

    public void mostrarChatDaAula() {
        Aula aula = aulas.getValue();
        if (aula == null) {
            areaDoChat.getChildren().clear();
            return;
        }
        areaDoChat.getChildren().setAll(new PainelChat(this, aula.getChat()));
    }
}
