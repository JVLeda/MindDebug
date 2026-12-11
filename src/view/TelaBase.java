package view;

import controller.SistemaMindDebug;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Materia;
import model.Usuario;

public abstract class TelaBase {
    protected JanelaPrincipal janela;
    private BarraMensagem mensagem;
    private VBox areaConfirmacao;

    public TelaBase(JanelaPrincipal janela) {
        this.janela = janela;
    }

    public abstract String getTitulo();

    protected abstract Node montarConteudo();

    public Parent montarTela() {
        Label titulo = new Label(getTitulo());
        titulo.getStyleClass().add("titulo-tela");
        mensagem = new BarraMensagem();
        areaConfirmacao = new VBox();
        areaConfirmacao.setManaged(false);

        VBox raiz = new VBox();
        raiz.getStyleClass().add("tela");
        raiz.getChildren().addAll(titulo, mensagem, areaConfirmacao, montarConteudo());

        ScrollPane rolagem = new ScrollPane(raiz);
        rolagem.setFitToWidth(true);
        rolagem.getStyleClass().add("rolagem-tela");
        return rolagem;
    }

    public SistemaMindDebug getSistema() {
        return janela.getSistema();
    }

    public Usuario getUsuarioLogado() {
        return janela.getUsuarioLogado();
    }

    public Materia getMateriaAberta() {
        return janela.getMateriaAberta();
    }

    public void mostrarSucesso(String texto) {
        fecharConfirmacao();
        mensagem.mostrarSucesso(texto);
    }

    public void mostrarErro(String texto) {
        fecharConfirmacao();
        mensagem.mostrarErro(texto);
    }

    public void mostrarAviso(String texto) {
        mensagem.mostrarAviso(texto);
    }

    public BarraMensagem getBarraMensagem() {
        return mensagem;
    }

    public String getMensagemAtual() {
        return mensagem.getText();
    }

    public void pedirConfirmacao(String pergunta, EventHandler<ActionEvent> acaoConfirmar) {
        mensagem.limpar();
        areaConfirmacao.getChildren().setAll(new CaixaConfirmacao(this, pergunta, acaoConfirmar));
        areaConfirmacao.setManaged(true);
    }

    public void fecharConfirmacao() {
        areaConfirmacao.getChildren().clear();
        areaConfirmacao.setManaged(false);
    }

    protected HBox ladoALado(Node principal, Region lateral) {
        lateral.setMinWidth(Region.USE_PREF_SIZE);
        HBox linha = new HBox(16);
        linha.getChildren().addAll(principal, lateral);
        HBox.setHgrow(principal, Priority.ALWAYS);
        return linha;
    }

    protected VBox cartao(String titulo, Node conteudo) {
        Label rotulo = new Label(titulo);
        rotulo.getStyleClass().add("titulo-cartao");
        VBox caixa = new VBox();
        caixa.getStyleClass().add("cartao");
        caixa.getChildren().addAll(rotulo, conteudo);
        return caixa;
    }
}
