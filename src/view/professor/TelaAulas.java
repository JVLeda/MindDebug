package view.professor;

import excecao.MindDebugException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.Aula;
import model.ComponenteEnade;
import model.ObjetoConhecimento;
import util.Validador;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

public class TelaAulas extends TelaBase {
    private Validador validador = new Validador();
    private TabelaSimples<Aula> aulas;
    private Aula emEdicao;
    private Label modo;
    private TextField titulo;
    private TextField data;
    private TextArea descricao;
    private TextField mediaEsperada;
    private Label aulaDosObjetos;
    private ListView<ObjetoConhecimento> objetosDaAula;
    private ComboBox<ObjetoConhecimento> objetosDaMatriz;
    private VBox formulario;
    private Button botaoNovaAula;
    private Label simboloNovaAula;

    public TelaAulas(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Planejamento de aulas";
    }

    @Override
    protected Node montarConteudo() {
        aulas = new TabelaSimples<>();
        aulas.adicionarColuna("Titulo", "titulo");
        aulas.adicionarColuna("Data", "data");
        aulas.adicionarColuna("Media esperada", "mediaEsperada");
        aulas.adicionarColunaDeSituacao("Situacao", "status");
        aulas.setOnMouseClicked(new AcaoSelecionarAulaDosObjetos(this));
        Button editar = new Button("Editar selecionada", icone("✎"));
        editar.setOnAction(new AcaoEditarAula(this));
        Button remover = new Button("Remover aula", icone("🗑"));
        remover.getStyleClass().add("botao-perigo-contorno");
        remover.setOnAction(new AcaoRemoverAula(this));
        HBox acoes = new HBox(8);
        acoes.getChildren().addAll(editar, remover);

        VBox cartaoAulas = new VBox();
        cartaoAulas.getStyleClass().add("cartao");
        cartaoAulas.getChildren().addAll(montarCabecalhoDasAulas(), montarFormulario(), aulas, acoes);

        Label explicacao = new Label("Quando a media dos feedbacks fica abaixo da media esperada, "
                + "a aula aparece no alerta do dashboard.", icone("ⓘ"));
        explicacao.setWrapText(true);
        explicacao.getStyleClass().add("texto-secundario");

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cartaoAulas,
                cartao("Objetos de conhecimento da matriz ENADE", montarObjetos()), explicacao);
        atualizar();
        fecharFormulario();
        atualizarObjetos();
        return conteudo;
    }

    // Titulo do cartao a esquerda e o botao "+ Nova aula" a direita.
    private HBox montarCabecalhoDasAulas() {
        Label tituloDoCartao = new Label("Aulas da disciplina");
        tituloDoCartao.getStyleClass().add("titulo-cartao");
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        simboloNovaAula = new Label("+");
        simboloNovaAula.getStyleClass().add("icone-alternar");
        botaoNovaAula = new Button("Nova aula", simboloNovaAula);
        botaoNovaAula.getStyleClass().add("botao-principal");
        botaoNovaAula.setOnAction(new AcaoNovaAula(this));
        HBox cabecalho = new HBox(8);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        cabecalho.getChildren().addAll(tituloDoCartao, espaco, botaoNovaAula);
        return cabecalho;
    }

    private Label icone(String simbolo) {
        Label icone = new Label(simbolo);
        icone.getStyleClass().add("icone-botao");
        return icone;
    }

    // O "+" do botao gira ate virar "x" (transicao no minddebug.css) enquanto o formulario esta aberto.
    public void alternarFormulario() {
        if (formulario.isVisible()) {
            fecharFormulario();
        } else {
            nova();
            abrirFormulario();
        }
    }

    private void abrirFormulario() {
        formulario.setVisible(true);
        formulario.setManaged(true);
        if (!simboloNovaAula.getStyleClass().contains("aberto")) {
            simboloNovaAula.getStyleClass().add("aberto");
        }
        botaoNovaAula.setAccessibleText("Fechar o formulario de aula");
        titulo.requestFocus();
    }

    public void fecharFormulario() {
        nova();
        formulario.setVisible(false);
        formulario.setManaged(false);
        simboloNovaAula.getStyleClass().remove("aberto");
        botaoNovaAula.setAccessibleText("Abrir o formulario de nova aula");
    }

    public void atualizarObjetos() {
        Aula aula = aulas.getSelecionado();
        if (aula == null) {
            aulaDosObjetos.setText("Clique numa aula da tabela para ver e ligar os objetos de conhecimento.");
            objetosDaAula.getItems().clear();
            return;
        }
        aulaDosObjetos.setText("Objetos trabalhados em \"" + aula.getTitulo() + "\":");
        objetosDaAula.getItems().setAll(aula.getObjetos());
    }

    public void vincularObjeto() {
        try {
            getSistema().getAulas().vincularObjeto(getUsuarioLogado(), getMateriaAberta(), aulas.getSelecionado(),
                    objetosDaMatriz.getValue());
            atualizarObjetos();
            mostrarSucesso("Objeto ligado a aula.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void desvincularObjeto() {
        try {
            getSistema().getAulas().desvincularObjeto(getUsuarioLogado(), getMateriaAberta(), aulas.getSelecionado(),
                    objetosDaAula.getSelectionModel().getSelectedItem());
            atualizarObjetos();
            mostrarSucesso("Objeto desligado da aula.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void criar() {
        try {
            double media = validador.decimal(mediaEsperada.getText(), "Media esperada");
            if (emEdicao == null) {
                Aula aula = getSistema().getAulas().criarAula(getUsuarioLogado(), getMateriaAberta(), titulo.getText(),
                        data.getText(), descricao.getText(), media);
                mostrarSucesso("Aula \"" + aula.getTitulo() + "\" planejada.");
            } else {
                getSistema().getAulas().atualizarAula(getUsuarioLogado(), getMateriaAberta(), emEdicao, titulo.getText(),
                        data.getText(), descricao.getText(), media);
                mostrarSucesso("Aula \"" + emEdicao.getTitulo() + "\" alterada.");
            }
            atualizar();
            fecharFormulario();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void editarSelecionada() {
        Aula aula = aulas.getSelecionado();
        if (aula == null) {
            mostrarErro("Escolha uma aula na tabela.");
            return;
        }
        abrirFormulario();
        emEdicao = aula;
        modo.setText("Editar aula");
        titulo.setText(aula.getTitulo());
        data.setText(aula.getData());
        descricao.setText(aula.getDescricao());
        mediaEsperada.setText(String.valueOf(aula.getMediaEsperada()));
    }

    public void nova() {
        emEdicao = null;
        modo.setText("Nova aula");
        titulo.setText("");
        data.setText("");
        descricao.setText("");
        mediaEsperada.setText("7");
    }

    public void pedirParaRemover() {
        Aula aula = aulas.getSelecionado();
        if (aula == null) {
            mostrarErro("Escolha uma aula na tabela.");
            return;
        }
        pedirConfirmacao("Remover a aula \"" + aula.getTitulo() + "\"?", new AcaoConfirmarRemoverAula(this));
    }

    public void remover() {
        try {
            Aula aula = aulas.getSelecionado();
            getSistema().getAulas().removerAula(getUsuarioLogado(), getMateriaAberta(), aula);
            if (aula == emEdicao) {
                fecharFormulario();
            }
            atualizar();
            atualizarObjetos();
            mostrarSucesso("Aula removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    // Formulario dentro do cartao, acima da tabela; so aparece ao clicar em "Nova aula" ou "Editar selecionada".
    private VBox montarFormulario() {
        modo = new Label();
        modo.getStyleClass().add("titulo-formulario");
        titulo = new TextField();
        data = new TextField();
        data.setPromptText("dd/mm/aaaa");
        data.setPrefColumnCount(8);
        mediaEsperada = new TextField();
        mediaEsperada.setPromptText("0 a 10");
        mediaEsperada.setPrefColumnCount(6);
        descricao = new TextArea();
        descricao.setPrefRowCount(2);
        descricao.setWrapText(true);
        descricao.setPromptText("Conteudo da aula");
        Button cancelar = new Button("Cancelar");
        cancelar.getStyleClass().add("botao-texto");
        cancelar.setOnAction(new AcaoCancelarAula(this));
        Button salvar = new Button("Salvar aula");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoCriarAula(this));

        VBox campoTitulo = campo("Titulo da aula", titulo);
        HBox.setHgrow(campoTitulo, Priority.ALWAYS);
        HBox primeiraLinha = new HBox(12);
        primeiraLinha.getChildren().addAll(campoTitulo, campo("Data", data), campo("Media esperada", mediaEsperada));

        VBox campoDescricao = campo("Descricao da aula", descricao);
        HBox.setHgrow(campoDescricao, Priority.ALWAYS);
        HBox botoes = new HBox(8);
        botoes.setAlignment(Pos.BOTTOM_RIGHT);
        botoes.getChildren().addAll(cancelar, salvar);
        HBox segundaLinha = new HBox(12);
        segundaLinha.setAlignment(Pos.BOTTOM_LEFT);
        segundaLinha.getChildren().addAll(campoDescricao, botoes);

        formulario = new VBox(10);
        formulario.getStyleClass().add("painel-formulario");
        formulario.getChildren().addAll(modo, primeiraLinha, segundaLinha);
        return formulario;
    }

    private VBox campo(String rotulo, Control controle) {
        Label nome = new Label(rotulo);
        nome.getStyleClass().add("rotulo");
        nome.setLabelFor(controle);
        VBox caixa = new VBox(4);
        caixa.getChildren().addAll(nome, controle);
        return caixa;
    }

    private VBox montarObjetos() {
        aulaDosObjetos = new Label();
        aulaDosObjetos.getStyleClass().add("texto-secundario");
        objetosDaAula = new ListView<>();
        objetosDaAula.setPrefHeight(130);
        objetosDaMatriz = new ComboBox<>();
        objetosDaMatriz.setPrefWidth(520);
        objetosDaMatriz.setPromptText("Objeto de conhecimento da matriz");
        objetosDaMatriz.getItems().setAll(getSistema().getBancoDeQuestoes()
                .listarObjetos(getMateriaAberta(), ComponenteEnade.FORMACAO_GERAL));
        objetosDaMatriz.getItems().addAll(getSistema().getBancoDeQuestoes()
                .listarObjetos(getMateriaAberta(), ComponenteEnade.ESPECIFICO));
        Button ligar = new Button("Ligar a aula");
        ligar.getStyleClass().add("botao-principal");
        ligar.setOnAction(new AcaoVincularObjetoAAula(this));
        Button desligar = new Button("Desligar objeto selecionado");
        desligar.setOnAction(new AcaoDesvincularObjetoDaAula(this));
        HBox linha = new HBox(8);
        linha.getChildren().addAll(objetosDaMatriz, ligar, desligar);
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(aulaDosObjetos, objetosDaAula, linha);
        return caixa;
    }

    private void atualizar() {
        aulas.setItens(getMateriaAberta().getAulas());
        aulas.refresh();
    }
}
