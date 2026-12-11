package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.AlternativaItem;
import model.CompetenciaEnade;
import model.ComponenteEnade;
import model.Dificuldade;
import model.ItemAvaliacao;
import model.ObjetoConhecimento;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaBancoDeQuestoes extends TelaBase {
    private static final String OBJETIVA = "Objetiva";
    private static final String DISCURSIVA = "Discursiva";

    private TabelaSimples<LinhaQuestao> questoes;
    private Label detalhe;
    private ComboBox<String> tipo;
    private ComboBox<ComponenteEnade> componente;
    private ComboBox<CompetenciaEnade> competencia;
    private ComboBox<ObjetoConhecimento> objeto;
    private ComboBox<Dificuldade> dificuldade;
    private TextArea textoBase;
    private TextArea enunciado;
    private TextField fonte;
    private TextField[] alternativas = new TextField[5];
    private TextField[] justificativas = new TextField[5];
    private RadioButton[] corretas = new RadioButton[5];
    private ToggleGroup grupoCorreta = new ToggleGroup();
    private VBox areaAlternativas;

    public TelaBancoDeQuestoes(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Banco de questoes";
    }

    @Override
    protected Node montarConteudo() {
        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cartao("Questoes da disciplina", montarLista()),
                cartao("Nova questao", montarNovaQuestao()));
        atualizarQuestoes();
        return conteudo;
    }

    public void atualizarMatriz() {
        ComponenteEnade escolhido = componente.getValue();
        competencia.getItems().setAll(getSistema().getBancoDeQuestoes().listarCompetencias(getMateriaAberta(), escolhido));
        objeto.getItems().setAll(getSistema().getBancoDeQuestoes().listarObjetos(getMateriaAberta(), escolhido));
    }

    // Questao discursiva nao tem alternativas.
    public void atualizarTipo() {
        boolean objetiva = OBJETIVA.equals(tipo.getValue());
        areaAlternativas.setVisible(objetiva);
        areaAlternativas.setManaged(objetiva);
    }

    public void atualizarQuestoes() {
        ArrayList<LinhaQuestao> linhas = new ArrayList<>();
        for (ItemAvaliacao item : getMateriaAberta().getItens()) {
            linhas.add(new LinhaQuestao(item));
        }
        questoes.setItens(linhas);
        mostrarDetalhe();
    }

    public void mostrarDetalhe() {
        ItemAvaliacao item = questaoSelecionada();
        if (item == null) {
            detalhe.setText("Clique numa questao para ver as alternativas e as justificativas.");
            return;
        }
        String texto = item.getEnunciado();
        if (item.getTextoBase().length() > 0) {
            texto = item.getTextoBase() + "\n" + texto;
        }
        for (AlternativaItem alternativa : item.getAlternativas()) {
            String marca = "";
            if (alternativa.isCorreta()) {
                marca = " (correta)";
            }
            texto = texto + "\n" + alternativa + marca + " - " + alternativa.getJustificativa();
        }
        detalhe.setText(texto);
    }

    public void cadastrar() {
        try {
            ItemAvaliacao item;
            if (OBJETIVA.equals(tipo.getValue())) {
                String[] textos = new String[5];
                String[] porques = new String[5];
                int indiceCorreta = -1;
                for (int i = 0; i < 5; i++) {
                    textos[i] = alternativas[i].getText();
                    porques[i] = justificativas[i].getText();
                    if (corretas[i].isSelected()) {
                        indiceCorreta = i;
                    }
                }
                item = getSistema().getBancoDeQuestoes().cadastrarObjetiva(getUsuarioLogado(), getMateriaAberta(),
                        competencia.getValue(), objeto.getValue(), dificuldade.getValue(), textoBase.getText(),
                        enunciado.getText(), fonte.getText(), textos, porques, indiceCorreta);
            } else {
                item = getSistema().getBancoDeQuestoes().cadastrarDiscursiva(getUsuarioLogado(), getMateriaAberta(),
                        competencia.getValue(), objeto.getValue(), dificuldade.getValue(), textoBase.getText(),
                        enunciado.getText(), fonte.getText());
            }
            limparFormulario();
            atualizarQuestoes();
            mostrarSucesso("Questao " + item.getTipo().toLowerCase() + " cadastrada como rascunho. Aprove para usar num simulado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void aprovar() {
        ItemAvaliacao item = questaoSelecionada();
        if (item == null) {
            mostrarErro("Escolha uma questao na tabela.");
            return;
        }
        try {
            getSistema().getBancoDeQuestoes().aprovar(getUsuarioLogado(), getMateriaAberta(), item);
            atualizarQuestoes();
            mostrarSucesso("Questao aprovada: ja pode entrar num simulado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void voltarParaRascunho() {
        ItemAvaliacao item = questaoSelecionada();
        if (item == null) {
            mostrarErro("Escolha uma questao na tabela.");
            return;
        }
        try {
            getSistema().getBancoDeQuestoes().voltarParaRascunho(getUsuarioLogado(), getMateriaAberta(), item);
            atualizarQuestoes();
            mostrarSucesso("A questao voltou para rascunho.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        ItemAvaliacao item = questaoSelecionada();
        if (item == null) {
            mostrarErro("Escolha uma questao na tabela.");
            return;
        }
        pedirConfirmacao("Remover a questao \"" + item + "\"?", new AcaoConfirmarRemoverQuestao(this));
    }

    public void remover() {
        try {
            getSistema().getBancoDeQuestoes().remover(getUsuarioLogado(), getMateriaAberta(), questaoSelecionada());
            atualizarQuestoes();
            mostrarSucesso("Questao removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private VBox montarLista() {
        questoes = new TabelaSimples<>();
        questoes.adicionarColuna("Tipo", "tipo");
        questoes.adicionarColuna("Objeto de conhecimento", "objeto");
        questoes.adicionarColuna("Competencia", "competencia");
        questoes.adicionarColuna("Dificuldade", "dificuldade");
        questoes.adicionarColuna("Situacao", "situacao");
        questoes.adicionarColuna("Enunciado", "enunciado");
        questoes.setPrefHeight(220);
        questoes.setOnMouseClicked(new AcaoSelecionarQuestao(this));

        detalhe = new Label("Clique numa questao para ver as alternativas e as justificativas.");
        detalhe.setWrapText(true);
        detalhe.getStyleClass().add("texto-secundario");

        Button aprovar = new Button("Aprovar");
        aprovar.getStyleClass().add("botao-principal");
        aprovar.setOnAction(new AcaoAprovarQuestao(this));
        Button rascunho = new Button("Voltar para rascunho");
        rascunho.setOnAction(new AcaoVoltarQuestaoParaRascunho(this));
        Button remover = new Button("Remover");
        remover.getStyleClass().add("botao-perigo");
        remover.setOnAction(new AcaoRemoverQuestao(this));
        HBox botoes = new HBox(8);
        botoes.getChildren().addAll(remover, rascunho, aprovar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(questoes, botoes, detalhe);
        return caixa;
    }

    private VBox montarNovaQuestao() {
        montarCamposDaQuestao();
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Tipo", tipo);
        formulario.adicionarCampo("Componente", componente);
        formulario.adicionarCampo("Competencia", competencia);
        formulario.adicionarCampo("Objeto", objeto);
        formulario.adicionarCampo("Dificuldade", dificuldade);
        formulario.adicionarCampo("Texto-base", textoBase);
        formulario.adicionarCampo("Enunciado", enunciado);
        formulario.adicionarCampo("Fonte", fonte);

        montarAlternativas();
        Button cadastrar = new Button("Cadastrar questao");
        cadastrar.getStyleClass().add("botao-principal");
        cadastrar.setOnAction(new AcaoCadastrarQuestao(this));
        Formulario botoes = new Formulario();
        botoes.adicionarBotoes(cadastrar);

        VBox caixa = new VBox(12);
        caixa.getChildren().addAll(formulario, areaAlternativas, botoes);
        tipo.getSelectionModel().selectFirst();
        componente.getSelectionModel().select(ComponenteEnade.ESPECIFICO);
        atualizarMatriz();
        return caixa;
    }

    private void limparFormulario() {
        textoBase.setText("");
        enunciado.setText("");
        fonte.setText("");
        for (int i = 0; i < 5; i++) {
            alternativas[i].setText("");
            justificativas[i].setText("");
            corretas[i].setSelected(false);
        }
    }

    private ItemAvaliacao questaoSelecionada() {
        LinhaQuestao linha = questoes.getSelecionado();
        if (linha == null) {
            return null;
        }
        return linha.getItem();
    }

    private void montarAlternativas() {
        areaAlternativas = new VBox(8);
        Label instrucao = new Label("Alternativas: escreva o texto e a justificativa de cada uma e marque a correta.");
        instrucao.getStyleClass().add("texto-secundario");
        areaAlternativas.getChildren().add(instrucao);
        for (int i = 0; i < 5; i++) {
            char letra = (char) ('A' + i);
            corretas[i] = new RadioButton(letra + ")");
            corretas[i].setToggleGroup(grupoCorreta);
            alternativas[i] = new TextField();
            alternativas[i].setPromptText("Texto da alternativa " + letra);
            alternativas[i].setPrefColumnCount(26);
            justificativas[i] = new TextField();
            justificativas[i].setPromptText("Por que esta alternativa esta certa ou errada");
            justificativas[i].setPrefColumnCount(30);
            HBox linha = new HBox(8);
            linha.getChildren().addAll(corretas[i], alternativas[i], justificativas[i]);
            areaAlternativas.getChildren().add(linha);
        }
    }

    private void montarCamposDaQuestao() {
        tipo = new ComboBox<>();
        tipo.getItems().addAll(OBJETIVA, DISCURSIVA);
        tipo.setOnAction(new AcaoEscolherTipoDaQuestao(this));
        componente = new ComboBox<>();
        componente.getItems().setAll(ComponenteEnade.values());
        componente.setOnAction(new AcaoEscolherComponenteDaQuestao(this));
        competencia = new ComboBox<>();
        competencia.setPrefWidth(520);
        objeto = new ComboBox<>();
        objeto.setPrefWidth(520);
        dificuldade = new ComboBox<>();
        dificuldade.getItems().setAll(Dificuldade.values());
        textoBase = new TextArea();
        textoBase.setPrefRowCount(3);
        textoBase.setWrapText(true);
        textoBase.setPromptText("Situacao-problema, texto ou caso usado pela questao (opcional)");
        enunciado = new TextArea();
        enunciado.setPrefRowCount(2);
        enunciado.setWrapText(true);
        fonte = new TextField();
        fonte.setPromptText("Autoria ou referencia (opcional)");
    }
}
