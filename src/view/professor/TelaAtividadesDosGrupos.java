package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Atividade;
import model.EntregaAtividade;
import model.GrupoEstudo;
import util.Validador;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaAtividadesDosGrupos extends TelaBase {
    private Validador validador = new Validador();
    private ComboBox<GrupoEstudo> grupos;
    private TabelaSimples<LinhaAtividade> atividades;
    private TabelaSimples<LinhaEntrega> entregas;
    private Label atividadeEscolhida;
    private TextField titulo;
    private TextArea descricao;
    private TextField prazo;
    private TextField nota;
    private TextField comentario;

    public TelaAtividadesDosGrupos(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Atividades dos grupos";
    }

    @Override
    protected Node montarConteudo() {
        grupos = new ComboBox<>();
        grupos.getItems().setAll(getMateriaAberta().getGrupos());
        grupos.setOnAction(new AcaoEscolherGrupoDasAtividades(this));
        Formulario escolha = new Formulario();
        escolha.adicionarCampo("Grupo", grupos);

        atividades = new TabelaSimples<>();
        atividades.adicionarColuna("Atividade", "titulo");
        atividades.adicionarColuna("Prazo", "prazo");
        atividades.adicionarColuna("Entregas", "entregas");
        atividades.setPrefHeight(180);
        atividades.setOnMouseClicked(new AcaoSelecionarAtividade(this));
        Button remover = new Button("Remover atividade");
        remover.setOnAction(new AcaoRemoverAtividade(this));
        VBox listaDeAtividades = new VBox(10);
        listaDeAtividades.getChildren().addAll(escolha, atividades, remover);

        HBox topo = ladoALado(cartao("Atividades do grupo", listaDeAtividades), cartao("Nova atividade", montarNovaAtividade()));
        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(topo, cartao("Entregas", montarEntregas()));
        grupos.getSelectionModel().selectFirst();
        atualizarAtividades();
        return conteudo;
    }

    public void atualizarAtividades() {
        ArrayList<LinhaAtividade> linhas = new ArrayList<>();
        if (grupos.getValue() != null) {
            for (Atividade atividade : grupos.getValue().getAtividades()) {
                linhas.add(new LinhaAtividade(atividade));
            }
        }
        atividades.setItens(linhas);
        atualizarEntregas();
    }

    public void atualizarEntregas() {
        Atividade atividade = atividadeSelecionada();
        ArrayList<LinhaEntrega> linhas = new ArrayList<>();
        if (atividade == null) {
            atividadeEscolhida.setText("Clique numa atividade para ver as entregas.");
        } else {
            atividadeEscolhida.setText("Entregas de \"" + atividade.getTitulo() + "\": " + atividade.getDescricao());
            for (EntregaAtividade entrega : atividade.getEntregas()) {
                linhas.add(new LinhaEntrega(entrega));
            }
        }
        entregas.setItens(linhas);
    }

    public void atribuir() {
        try {
            Atividade atividade = getSistema().getAtividades().atribuir(getUsuarioLogado(), getMateriaAberta(),
                    grupos.getValue(), titulo.getText(), descricao.getText(), prazo.getText());
            titulo.setText("");
            descricao.setText("");
            prazo.setText("");
            atualizarAtividades();
            mostrarSucesso("Atividade \"" + atividade.getTitulo() + "\" atribuida ao grupo " + grupos.getValue().getNome() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Atividade atividade = atividadeSelecionada();
        if (atividade == null) {
            mostrarErro("Escolha uma atividade na tabela.");
            return;
        }
        pedirConfirmacao("Remover a atividade \"" + atividade.getTitulo() + "\"?", new AcaoConfirmarRemoverAtividade(this));
    }

    public void remover() {
        try {
            getSistema().getAtividades().remover(getUsuarioLogado(), getMateriaAberta(), grupos.getValue(),
                    atividadeSelecionada());
            atualizarAtividades();
            mostrarSucesso("Atividade removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void avaliar() {
        LinhaEntrega linha = entregas.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha uma entrega na tabela.");
            return;
        }
        try {
            int valor = validador.inteiro(nota.getText(), "Nota");
            getSistema().getAtividades().avaliar(getUsuarioLogado(), getMateriaAberta(), atividadeSelecionada(),
                    linha.getEntrega(), valor, comentario.getText());
            nota.setText("");
            comentario.setText("");
            atualizarEntregas();
            mostrarSucesso("Entrega de " + linha.getAluno() + " avaliada com nota " + valor + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private Formulario montarNovaAtividade() {
        titulo = new TextField();
        descricao = new TextArea();
        descricao.setPrefRowCount(3);
        descricao.setPrefColumnCount(24);
        descricao.setWrapText(true);
        prazo = new TextField();
        prazo.setPromptText("Data (dd/mm/aaaa)");
        Button atribuir = new Button("Atribuir ao grupo");
        atribuir.getStyleClass().add("botao-principal");
        atribuir.setOnAction(new AcaoAtribuirAtividade(this));
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Titulo", titulo);
        formulario.adicionarCampo("Descricao", descricao);
        formulario.adicionarCampo("Prazo", prazo);
        formulario.adicionarBotoes(atribuir);
        return formulario;
    }

    private VBox montarEntregas() {
        atividadeEscolhida = new Label("Clique numa atividade para ver as entregas.");
        atividadeEscolhida.getStyleClass().add("texto-secundario");
        entregas = new TabelaSimples<>();
        entregas.adicionarColuna("Aluno", "aluno");
        entregas.adicionarColuna("Data", "data");
        entregas.adicionarColuna("Resposta", "resposta");
        entregas.adicionarColuna("Avaliacao", "avaliacao");
        entregas.setPrefHeight(180);

        nota = new TextField();
        nota.setPromptText("0 a 10");
        nota.setPrefColumnCount(4);
        comentario = new TextField();
        Button avaliar = new Button("Avaliar entrega selecionada");
        avaliar.getStyleClass().add("botao-principal");
        avaliar.setOnAction(new AcaoAvaliarEntrega(this));
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nota", nota);
        formulario.adicionarCampo("Comentario", comentario);
        formulario.adicionarBotoes(avaliar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(atividadeEscolhida, entregas, formulario);
        return caixa;
    }

    private Atividade atividadeSelecionada() {
        LinhaAtividade linha = atividades.getSelecionado();
        if (linha == null) {
            return null;
        }
        return linha.getAtividade();
    }
}
