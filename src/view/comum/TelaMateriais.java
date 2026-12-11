package view.comum;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Material;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

public class TelaMateriais extends TelaBase {
    private TabelaSimples<Material> materiais;
    private TextField titulo;
    private ComboBox<String> tipo;
    private TextField referencia;

    public TelaMateriais(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Materiais";
    }

    @Override
    protected Node montarConteudo() {
        materiais = new TabelaSimples<>();
        materiais.adicionarColuna("Titulo", "titulo");
        materiais.adicionarColuna("Tipo", "tipo");
        materiais.adicionarColuna("Endereco ou arquivo", "referencia");
        materiais.adicionarColuna("Enviado por", "autor");
        Button apagar = new Button("Remover selecionado");
        apagar.setOnAction(new AcaoApagarMaterial(this));
        VBox lista = new VBox(10);
        lista.getChildren().addAll(materiais, apagar);

        titulo = new TextField();
        tipo = new ComboBox<>();
        tipo.getItems().addAll("Link", "Arquivo");
        tipo.getSelectionModel().selectFirst();
        referencia = new TextField();
        referencia.setPromptText("Endereco (https://...) ou nome do arquivo");
        Button adicionar = new Button("Adicionar material");
        adicionar.getStyleClass().add("botao-principal");
        adicionar.setOnAction(new AcaoAdicionarMaterial(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Titulo", titulo);
        formulario.adicionarCampo("Tipo", tipo);
        formulario.adicionarCampo("Endereco ou arquivo", referencia);
        formulario.adicionarBotoes(adicionar);

        HBox conteudo = ladoALado(cartao("Materiais da disciplina", lista), cartao("Novo material", formulario));
        atualizar();
        return conteudo;
    }

    public void adicionar() {
        try {
            getSistema().getMateriais().adicionarMaterial(getMateriaAberta(), getUsuarioLogado(),
                    titulo.getText(), tipo.getValue(), referencia.getText());
            titulo.setText("");
            referencia.setText("");
            atualizar();
            mostrarSucesso("Material adicionado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaApagar() {
        Material material = materiais.getSelecionado();
        if (material == null) {
            mostrarErro("Escolha um material na tabela.");
            return;
        }
        pedirConfirmacao("Remover o material \"" + material.getTitulo() + "\"?", new AcaoConfirmarApagarMaterial(this));
    }

    public void apagar() {
        try {
            getSistema().getMateriais().removerMaterial(getMateriaAberta(), getUsuarioLogado(), materiais.getSelecionado());
            atualizar();
            mostrarSucesso("Material removido.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        materiais.setItens(getMateriaAberta().getMateriais());
    }
}
