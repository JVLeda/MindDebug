package view.aluno;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.AlternativaItem;
import model.ItemAvaliacao;
import model.Participacao;
import model.RespostaDiscursiva;
import model.RespostaObjetiva;
import model.Simulado;
import view.Formato;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaMeusSimulados extends TelaBase {
    private TabelaSimples<LinhaMeuSimulado> simulados;
    private VBox areaQuestao;
    private Label posicao;
    private Label textoBase;
    private Label enunciado;
    private RadioButton[] alternativas = new RadioButton[5];
    private ToggleGroup grupoAlternativas = new ToggleGroup();
    private VBox areaAlternativas;
    private TextArea discursiva;
    private VBox areaDiscursiva;
    private Label situacaoResposta;
    private VBox areaRelatorio;
    private Label resumo;
    private TabelaSimples<LinhaRelatorioQuestao> relatorio;
    private VBox areaPercepcao;
    private ComboBox<Integer> dificuldade;
    private ComboBox<Integer> preparo;
    private CheckBox tempoSuficiente;
    private TextField comentario;
    private Participacao participacao;
    private int indice;

    public TelaMeusSimulados(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Simulados ENADE";
    }

    @Override
    protected Node montarConteudo() {
        simulados = new TabelaSimples<>();
        simulados.adicionarColuna("Simulado", "titulo");
        simulados.adicionarColuna("Finalidade", "finalidade");
        simulados.adicionarColuna("Vale nota", "valeNota");
        simulados.adicionarColuna("Questoes", "questoes");
        simulados.adicionarColuna("Minha situacao", "minhaSituacao");
        simulados.setPrefHeight(170);
        Button comecar = new Button("Comecar ou continuar");
        comecar.getStyleClass().add("botao-principal");
        comecar.setOnAction(new AcaoComecarSimulado(this));
        Button verRelatorio = new Button("Ver meu relatorio");
        verRelatorio.setOnAction(new AcaoVerRelatorioDoSimulado(this));
        HBox botoes = new HBox(8);
        botoes.getChildren().addAll(verRelatorio, comecar);
        Label aviso = new Label("Confira a finalidade antes de comecar: so o simulado marcado \"Vale nota\" conta na nota"
                + " da disciplina. O resultado individual so aparece para voce.");
        aviso.setWrapText(true);
        aviso.getStyleClass().add("texto-secundario");
        VBox lista = new VBox(10);
        lista.getChildren().addAll(simulados, botoes, aviso);

        areaQuestao = cartao("Questao", montarQuestao());
        areaRelatorio = cartao("Meu relatorio", montarRelatorio());
        areaPercepcao = cartao("Percepcao do simulado (anonima)", montarPercepcao());
        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cartao("Simulados da disciplina", lista), areaQuestao, areaRelatorio, areaPercepcao);
        atualizarSimulados();
        mostrarSo(null);
        return conteudo;
    }

    public void atualizarSimulados() {
        ArrayList<LinhaMeuSimulado> linhas = new ArrayList<>();
        try {
            for (Simulado simulado : getSistema().getSimuladosDoAluno().listarSimulados(getUsuarioLogado(), getMateriaAberta())) {
                linhas.add(new LinhaMeuSimulado(simulado, simulado.buscarParticipacaoDe(getUsuarioLogado())));
            }
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
        simulados.setItens(linhas);
    }

    public void comecar() {
        LinhaMeuSimulado linha = simulados.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um simulado na tabela.");
            return;
        }
        try {
            participacao = getSistema().getSimuladosDoAluno().iniciar(getUsuarioLogado(), getMateriaAberta(), linha.getSimulado());
            if (participacao.isFinalizada()) {
                mostrarRelatorio();
                return;
            }
            indice = 0;
            mostrarSo(areaQuestao);
            mostrarQuestao();
            atualizarSimulados();
            mostrarAviso("Simulado \"" + linha.getTitulo() + "\" (" + linha.getFinalidade() + "). Cada resposta e gravada na hora.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void escolherAlternativa(int posicaoDaAlternativa) {
        ItemAvaliacao item = participacao.getSimulado().getItens().get(indice);
        try {
            getSistema().getSimuladosDoAluno().responderObjetiva(getUsuarioLogado(), participacao, item,
                    item.getAlternativas().get(posicaoDaAlternativa));
            atualizarSituacaoDaResposta(item);
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
            mostrarQuestao();
        }
    }

    public void gravarDiscursiva() {
        ItemAvaliacao item = participacao.getSimulado().getItens().get(indice);
        try {
            getSistema().getSimuladosDoAluno().responderDiscursiva(getUsuarioLogado(), participacao, item, discursiva.getText());
            atualizarSituacaoDaResposta(item);
            mostrarSucesso("Resposta gravada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void questaoAnterior() {
        if (indice > 0) {
            indice--;
            mostrarQuestao();
        }
    }

    public void proximaQuestao() {
        if (indice < participacao.getSimulado().getItens().size() - 1) {
            indice++;
            mostrarQuestao();
        }
    }

    public void pedirParaFinalizar() {
        int faltam = participacao.contarSemResposta();
        String pergunta = "Finalizar o simulado? Depois disso as respostas nao mudam mais.";
        if (faltam > 0) {
            pergunta = "Ainda ha " + faltam + " questao(oes) sem resposta, que contam como erro. " + pergunta;
        }
        pedirConfirmacao(pergunta, new AcaoConfirmarFinalizarSimulado(this));
    }

    public void finalizar() {
        try {
            getSistema().getSimuladosDoAluno().finalizar(getUsuarioLogado(), participacao);
            atualizarSimulados();
            mostrarRelatorio();
            mostrarSucesso("Simulado finalizado. Confira o seu relatorio abaixo.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void verRelatorio() {
        LinhaMeuSimulado linha = simulados.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um simulado na tabela.");
            return;
        }
        try {
            participacao = getSistema().getSimuladosDoAluno().buscarRelatorio(getUsuarioLogado(), linha.getSimulado());
            mostrarRelatorio();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void enviarPercepcao() {
        if (dificuldade.getValue() == null || preparo.getValue() == null) {
            mostrarErro("Escolha a dificuldade e o seu preparo, de 1 a 5.");
            return;
        }
        try {
            getSistema().getSimuladosDoAluno().enviarPercepcao(getUsuarioLogado(), participacao, dificuldade.getValue(),
                    tempoSuficiente.isSelected(), preparo.getValue(), comentario.getText());
            areaPercepcao.setVisible(false);
            areaPercepcao.setManaged(false);
            mostrarSucesso("Percepcao enviada. Obrigado!");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private VBox montarQuestao() {
        posicao = new Label();
        posicao.getStyleClass().add("texto-secundario");
        textoBase = new Label();
        textoBase.setWrapText(true);
        enunciado = new Label();
        enunciado.setWrapText(true);
        enunciado.getStyleClass().add("enunciado");

        montarAlternativas();
        discursiva = new TextArea();
        discursiva.setPrefRowCount(6);
        discursiva.setWrapText(true);
        Button gravar = new Button("Salvar resposta");
        gravar.getStyleClass().add("botao-principal");
        gravar.setOnAction(new AcaoGravarRespostaDiscursiva(this));
        areaDiscursiva = new VBox(8);
        areaDiscursiva.getChildren().addAll(discursiva, gravar);

        situacaoResposta = new Label();
        situacaoResposta.getStyleClass().add("texto-secundario");
        Button anterior = new Button("Anterior");
        anterior.setOnAction(new AcaoQuestaoAnterior(this));
        Button proxima = new Button("Proxima");
        proxima.setOnAction(new AcaoProximaQuestao(this));
        Button finalizar = new Button("Finalizar simulado");
        finalizar.getStyleClass().add("botao-principal");
        finalizar.setOnAction(new AcaoFinalizarSimulado(this));
        HBox navegacao = new HBox(8);
        navegacao.getChildren().addAll(anterior, proxima, finalizar);

        VBox caixa = new VBox(12);
        caixa.getChildren().addAll(posicao, textoBase, enunciado, areaAlternativas, areaDiscursiva, situacaoResposta, navegacao);
        return caixa;
    }

    private VBox montarRelatorio() {
        resumo = new Label();
        resumo.setWrapText(true);
        relatorio = new TabelaSimples<>();
        relatorio.adicionarColuna("N.", "numero");
        relatorio.adicionarColuna("Objeto de conhecimento", "objeto");
        relatorio.adicionarColuna("Sua resposta", "suaResposta");
        relatorio.adicionarColuna("Correta", "correta");
        relatorio.adicionarColuna("Resultado", "resultado");
        relatorio.adicionarColuna("Por que", "justificativa");
        relatorio.setPrefHeight(240);
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(resumo, relatorio);
        return caixa;
    }

    private VBox montarPercepcao() {
        dificuldade = new ComboBox<>();
        preparo = new ComboBox<>();
        for (int i = 1; i <= 5; i++) {
            dificuldade.getItems().add(i);
            preparo.getItems().add(i);
        }
        tempoSuficiente = new CheckBox("O tempo foi suficiente");
        comentario = new TextField();
        Button enviar = new Button("Enviar percepcao");
        enviar.getStyleClass().add("botao-principal");
        enviar.setOnAction(new AcaoEnviarPercepcao(this));
        Label explicacao = new Label("A percepcao e gravada sem o seu nome. O professor so ve o resumo da turma"
                + " quando houver pelo menos " + Simulado.MINIMO_PERCEPCOES + " respostas.");
        explicacao.setWrapText(true);
        explicacao.getStyleClass().add("texto-secundario");
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Dificuldade (1 a 5)", dificuldade);
        formulario.adicionarCampo("Meu preparo (1 a 5)", preparo);
        formulario.adicionarLinhaInteira(tempoSuficiente);
        formulario.adicionarCampo("Comentario", comentario);
        formulario.adicionarLinhaInteira(explicacao);
        formulario.adicionarBotoes(enviar);
        return new VBox(formulario);
    }

    private void mostrarQuestao() {
        ArrayList<ItemAvaliacao> itens = participacao.getSimulado().getItens();
        ItemAvaliacao item = itens.get(indice);
        posicao.setText("Questao " + (indice + 1) + " de " + itens.size() + " - " + item.getObjeto() + " - "
                + item.getDificuldade().getNome());
        textoBase.setText(item.getTextoBase());
        textoBase.setVisible(item.getTextoBase().length() > 0);
        textoBase.setManaged(item.getTextoBase().length() > 0);
        enunciado.setText(item.getEnunciado());
        boolean objetiva = item.isObjetiva();
        areaAlternativas.setVisible(objetiva);
        areaAlternativas.setManaged(objetiva);
        areaDiscursiva.setVisible(!objetiva);
        areaDiscursiva.setManaged(!objetiva);
        grupoAlternativas.selectToggle(null);
        discursiva.setText("");
        if (objetiva) {
            RespostaObjetiva resposta = participacao.buscarRespostaObjetiva(item);
            for (int i = 0; i < 5; i++) {
                AlternativaItem alternativa = item.getAlternativas().get(i);
                alternativas[i].setText(alternativa.toString());
                if (resposta != null && resposta.getAlternativa() == alternativa) {
                    alternativas[i].setSelected(true);
                }
            }
        } else {
            RespostaDiscursiva resposta = participacao.buscarRespostaDiscursiva(item);
            if (resposta != null) {
                discursiva.setText(resposta.getTexto());
            }
        }
        atualizarSituacaoDaResposta(item);
    }

    private void atualizarSituacaoDaResposta(ItemAvaliacao item) {
        boolean respondida = participacao.buscarRespostaObjetiva(item) != null
                || participacao.buscarRespostaDiscursiva(item) != null;
        String texto = "Sem resposta.";
        if (respondida) {
            texto = "Resposta gravada. Voce pode trocar ate finalizar.";
        }
        situacaoResposta.setText(texto + " Faltam " + participacao.contarSemResposta() + " questao(oes).");
    }

    private void mostrarRelatorio() {
        Simulado simulado = participacao.getSimulado();
        resumo.setText(simulado.getTitulo() + ": " + Formato.percentual(participacao.percentualDeAcertos())
                + " de acertos nas questoes objetivas. Desempenho no simulado da disciplina, nao e o Conceito Enade.");
        ArrayList<LinhaRelatorioQuestao> linhas = new ArrayList<>();
        for (int i = 0; i < simulado.getItens().size(); i++) {
            linhas.add(new LinhaRelatorioQuestao(i + 1, simulado.getItens().get(i), participacao));
        }
        relatorio.setItens(linhas);
        mostrarSo(areaRelatorio);
        boolean podeMandarPercepcao = !participacao.isPercepcaoEnviada();
        areaPercepcao.setVisible(podeMandarPercepcao);
        areaPercepcao.setManaged(podeMandarPercepcao);
    }

    private void mostrarSo(VBox area) {
        areaQuestao.setVisible(area == areaQuestao);
        areaQuestao.setManaged(area == areaQuestao);
        areaRelatorio.setVisible(area == areaRelatorio);
        areaRelatorio.setManaged(area == areaRelatorio);
        areaPercepcao.setVisible(false);
        areaPercepcao.setManaged(false);
    }

    private void montarAlternativas() {
        areaAlternativas = new VBox(8);
        for (int i = 0; i < 5; i++) {
            alternativas[i] = new RadioButton();
            alternativas[i].setWrapText(true);
            alternativas[i].setMnemonicParsing(false);
            alternativas[i].getStyleClass().add("alternativa");
            alternativas[i].setToggleGroup(grupoAlternativas);
            alternativas[i].setOnAction(new AcaoEscolherAlternativa(this, i));
            areaAlternativas.getChildren().add(alternativas[i]);
        }
    }
}
