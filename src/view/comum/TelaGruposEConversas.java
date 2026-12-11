package view.comum;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Estudante;
import model.GrupoEstudo;
import model.Monitor;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaGruposEConversas extends TelaBase {
    private ListView<GrupoEstudo> grupos;
    private Label integrantes;
    private Button entrar;
    private VBox areaDoChat;

    public TelaGruposEConversas(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Grupos e conversas";
    }

    @Override
    protected Node montarConteudo() {
        grupos = new ListView<>();
        grupos.setPrefSize(300, 260);
        grupos.setOnMouseClicked(new AcaoSelecionarGrupoDaConversa(this));
        grupos.getItems().setAll(getSistema().getGrupos().listarGruposVisiveis(getUsuarioLogado(), getMateriaAberta()));
        Label vazio = new Label("Nenhum grupo para mostrar.");
        grupos.setPlaceholder(vazio);

        integrantes = new Label("Clique num grupo para ver os integrantes e a conversa.");
        integrantes.setWrapText(true);
        integrantes.setMaxWidth(300);
        integrantes.getStyleClass().add("texto-secundario");
        entrar = new Button("Entrar no grupo para ajudar");
        entrar.setOnAction(new AcaoEntrarNoGrupo(this));
        entrar.setVisible(ehMonitorDaDisciplina());
        entrar.setManaged(ehMonitorDaDisciplina());

        VBox esquerda = new VBox(10);
        esquerda.getChildren().addAll(grupos, integrantes, entrar);

        areaDoChat = new VBox();
        Label instrucao = new Label("Escolha um grupo.");
        instrucao.getStyleClass().add("texto-secundario");
        areaDoChat.getChildren().add(instrucao);

        HBox conteudo = ladoALado(cartao("Conversa do grupo", areaDoChat), cartao("Grupos", esquerda));
        return conteudo;
    }

    public void mostrarGrupo() {
        GrupoEstudo grupo = grupos.getSelectionModel().getSelectedItem();
        if (grupo == null) {
            return;
        }
        String texto = "Alunos: ";
        for (int i = 0; i < grupo.getEstudantes().size(); i++) {
            Estudante estudante = grupo.getEstudantes().get(i);
            if (i > 0) {
                texto = texto + ", ";
            }
            texto = texto + estudante.getNome();
        }
        texto = texto + ". Monitores: ";
        for (int i = 0; i < grupo.getMonitores().size(); i++) {
            Monitor monitor = grupo.getMonitores().get(i);
            if (i > 0) {
                texto = texto + ", ";
            }
            texto = texto + monitor.getNome();
        }
        integrantes.setText(texto + ".");
        areaDoChat.getChildren().setAll(new PainelChat(this, grupo.getChat()));
    }

    public void entrarNoGrupo() {
        GrupoEstudo grupo = grupos.getSelectionModel().getSelectedItem();
        if (grupo == null) {
            mostrarErro("Escolha um grupo na lista.");
            return;
        }
        try {
            getSistema().getGrupos().entrarNoGrupoComoMonitor(getUsuarioLogado(), getMateriaAberta(), grupo);
            grupos.refresh();
            mostrarGrupo();
            mostrarSucesso("Voce entrou no grupo " + grupo.getNome() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private boolean ehMonitorDaDisciplina() {
        for (Monitor monitor : getMateriaAberta().getMonitores()) {
            if (monitor.ehOMesmoUsuario(getUsuarioLogado())) {
                return true;
            }
        }
        return false;
    }
}
