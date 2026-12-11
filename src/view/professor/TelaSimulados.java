package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.CriterioRubrica;
import model.FinalidadeSimulado;
import model.ItemAvaliacao;
import model.Participacao;
import model.RespostaDiscursiva;
import model.Simulado;
import util.Validador;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;
import java.util.HashMap;

public class TelaSimulados extends TelaBase {
    private Validador validador = new Validador();
    private TabelaSimples<LinhaSimulado> simulados;
    private TextField titulo;
    private ComboBox<FinalidadeSimulado> finalidade;
    private Label simuladoEscolhido;
    private TabelaSimples<LinhaQuestao> questoesDoSimulado;
    private ComboBox<ItemAvaliacao> disponiveis;
    private TabelaSimples<LinhaRespostaDiscursiva> respostas;
    private Label textoDaResposta;
    private TextField[] notas = new TextField[CriterioRubrica.values().length];
    private TextField comentario;

    public TelaSimulados(JanelaPrincipal janela) {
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
        simulados.adicionarColuna("Situacao", "situacao");
        simulados.adicionarColuna("Questoes", "questoes");
        simulados.adicionarColuna("Finalizaram", "finalizaram");
        simulados.setPrefHeight(180);
        simulados.setOnMouseClicked(new AcaoSelecionarSimulado(this));
        Button publicar = new Button("Publicar");
        publicar.getStyleClass().add("botao-principal");
        publicar.setOnAction(new AcaoPublicarSimulado(this));
        Button encerrar = new Button("Encerrar");
        encerrar.setOnAction(new AcaoEncerrarSimulado(this));
        HBox botoes = new HBox(8);
        botoes.getChildren().addAll(encerrar, publicar);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(simulados, botoes);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(ladoALado(cartao("Simulados da disciplina", lista), cartao("Novo simulado", montarNovo())),
                cartao("Questoes do simulado", montarQuestoes()), cartao("Correcao das discursivas", montarCorrecao()));
        atualizarSimulados();
        return conteudo;
    }

    public void atualizarSimulados() {
        Simulado escolhido = simuladoSelecionado();
        ArrayList<LinhaSimulado> linhas = new ArrayList<>();
        LinhaSimulado linhaEscolhida = null;
        for (Simulado simulado : getMateriaAberta().getSimulados()) {
            LinhaSimulado linha = new LinhaSimulado(simulado);
            linhas.add(linha);
            if (simulado == escolhido) {
                linhaEscolhida = linha;
            }
        }
        simulados.setItens(linhas);
        if (linhaEscolhida != null) {
            simulados.getSelectionModel().select(linhaEscolhida);
        }
        atualizarDetalhes();
    }

    public void atualizarDetalhes() {
        Simulado simulado = simuladoSelecionado();
        ArrayList<LinhaQuestao> linhas = new ArrayList<>();
        ArrayList<LinhaRespostaDiscursiva> discursivas = new ArrayList<>();
        if (simulado == null) {
            simuladoEscolhido.setText("Clique num simulado para ver e montar as questoes.");
            disponiveis.getItems().clear();
        } else {
            simuladoEscolhido.setText(simulado.getTitulo() + ": " + simulado.getItens().size() + " questao(oes), "
                    + simulado.getSituacao().getNome().toLowerCase() + ".");
            for (ItemAvaliacao item : simulado.getItens()) {
                linhas.add(new LinhaQuestao(item));
            }
            disponiveis.getItems().setAll(getSistema().getSimulados().listarQuestoesDisponiveis(getMateriaAberta(), simulado));
            for (Participacao participacao : simulado.getParticipacoes()) {
                if (participacao.isFinalizada()) {
                    for (RespostaDiscursiva resposta : participacao.getRespostasDiscursivas()) {
                        discursivas.add(new LinhaRespostaDiscursiva(participacao, resposta));
                    }
                }
            }
        }
        questoesDoSimulado.setItens(linhas);
        respostas.setItens(discursivas);
        mostrarResposta();
    }

    public void criar() {
        try {
            Simulado simulado = getSistema().getSimulados().criarSimulado(getUsuarioLogado(), getMateriaAberta(),
                    titulo.getText(), finalidade.getValue());
            titulo.setText("");
            atualizarSimulados();
            mostrarSucesso("Simulado \"" + simulado.getTitulo() + "\" criado como rascunho. Escolha as questoes e publique.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void adicionarQuestao() {
        try {
            getSistema().getSimulados().adicionarQuestao(getUsuarioLogado(), getMateriaAberta(), simuladoSelecionado(),
                    disponiveis.getValue());
            atualizarSimulados();
            mostrarSucesso("Questao adicionada ao simulado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void retirarQuestao() {
        LinhaQuestao linha = questoesDoSimulado.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha uma questao do simulado na tabela.");
            return;
        }
        try {
            getSistema().getSimulados().removerQuestao(getUsuarioLogado(), getMateriaAberta(), simuladoSelecionado(),
                    linha.getItem());
            atualizarSimulados();
            mostrarSucesso("Questao retirada do simulado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaPublicar() {
        Simulado simulado = simuladoSelecionado();
        if (simulado == null) {
            mostrarErro("Escolha um simulado na tabela.");
            return;
        }
        pedirConfirmacao("Publicar \"" + simulado.getTitulo() + "\" para a turma? Depois disso as questoes e a finalidade ("
                + simulado.getFinalidade().getNome() + ") nao mudam.", new AcaoConfirmarPublicarSimulado(this));
    }

    public void publicar() {
        try {
            getSistema().getSimulados().publicar(getUsuarioLogado(), getMateriaAberta(), simuladoSelecionado());
            atualizarSimulados();
            mostrarSucesso("Simulado publicado: os alunos da disciplina ja podem responder.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaEncerrar() {
        Simulado simulado = simuladoSelecionado();
        if (simulado == null) {
            mostrarErro("Escolha um simulado na tabela.");
            return;
        }
        pedirConfirmacao("Encerrar \"" + simulado.getTitulo() + "\"? Os alunos nao poderao mais responder.",
                new AcaoConfirmarEncerrarSimulado(this));
    }

    public void encerrar() {
        try {
            getSistema().getSimulados().encerrar(getUsuarioLogado(), getMateriaAberta(), simuladoSelecionado());
            atualizarSimulados();
            mostrarSucesso("Simulado encerrado. O resultado continua no painel de resultados.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void mostrarResposta() {
        LinhaRespostaDiscursiva linha = respostas.getSelecionado();
        CriterioRubrica[] criterios = CriterioRubrica.values();
        if (linha == null) {
            textoDaResposta.setText("Clique numa resposta para ler o texto do aluno.");
            for (int i = 0; i < criterios.length; i++) {
                notas[i].setText("");
            }
            comentario.setText("");
            return;
        }
        RespostaDiscursiva resposta = linha.getResposta();
        textoDaResposta.setText(resposta.getItem().getEnunciado() + "\n\nResposta: " + resposta.getTexto());
        for (int i = 0; i < criterios.length; i++) {
            if (resposta.isCorrigida()) {
                notas[i].setText("" + resposta.getNota(criterios[i]));
            } else {
                notas[i].setText("");
            }
        }
        comentario.setText(resposta.getComentario());
    }

    public void corrigir() {
        LinhaRespostaDiscursiva linha = respostas.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha uma resposta na tabela.");
            return;
        }
        try {
            HashMap<CriterioRubrica, Integer> valores = new HashMap<>();
            CriterioRubrica[] criterios = CriterioRubrica.values();
            for (int i = 0; i < criterios.length; i++) {
                valores.put(criterios[i], validador.inteiro(notas[i].getText(), criterios[i].getNome()));
            }
            getSistema().getSimulados().corrigirDiscursiva(getUsuarioLogado(), getMateriaAberta(), simuladoSelecionado(),
                    linha.getResposta(), valores, comentario.getText());
            atualizarDetalhes();
            mostrarSucesso("Correcao de " + linha.getAluno() + " salva.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private Formulario montarNovo() {
        titulo = new TextField();
        finalidade = new ComboBox<>();
        finalidade.getItems().setAll(FinalidadeSimulado.values());
        finalidade.getSelectionModel().selectFirst();
        Button criar = new Button("Criar simulado");
        criar.getStyleClass().add("botao-principal");
        criar.setOnAction(new AcaoCriarSimulado(this));
        Label aviso = new Label("Depois de publicado, as questoes e a finalidade nao mudam.");
        aviso.getStyleClass().add("texto-secundario");
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Titulo", titulo);
        formulario.adicionarCampo("Finalidade", finalidade);
        formulario.adicionarLinhaInteira(aviso);
        formulario.adicionarBotoes(criar);
        return formulario;
    }

    private VBox montarQuestoes() {
        simuladoEscolhido = new Label();
        simuladoEscolhido.getStyleClass().add("texto-secundario");
        questoesDoSimulado = new TabelaSimples<>();
        questoesDoSimulado.adicionarColuna("Tipo", "tipo");
        questoesDoSimulado.adicionarColuna("Objeto de conhecimento", "objeto");
        questoesDoSimulado.adicionarColuna("Competencia", "competencia");
        questoesDoSimulado.adicionarColuna("Dificuldade", "dificuldade");
        questoesDoSimulado.adicionarColuna("Enunciado", "enunciado");
        questoesDoSimulado.setPrefHeight(180);
        disponiveis = new ComboBox<>();
        disponiveis.setPrefWidth(520);
        Button adicionar = new Button("Adicionar");
        adicionar.getStyleClass().add("botao-principal");
        adicionar.setOnAction(new AcaoAdicionarQuestaoAoSimulado(this));
        Button retirar = new Button("Retirar questao selecionada");
        retirar.setOnAction(new AcaoRetirarQuestaoDoSimulado(this));
        HBox botoes = new HBox(8);
        botoes.getChildren().add(retirar);
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Questao aprovada", disponiveis);
        formulario.adicionarBotoes(adicionar);
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(simuladoEscolhido, questoesDoSimulado, botoes, formulario);
        return caixa;
    }

    private VBox montarCorrecao() {
        respostas = new TabelaSimples<>();
        respostas.adicionarColuna("Aluno", "aluno");
        respostas.adicionarColuna("Questao", "questao");
        respostas.adicionarColuna("Situacao", "situacao");
        respostas.adicionarColuna("Nota", "nota");
        respostas.setPrefHeight(160);
        respostas.setOnMouseClicked(new AcaoSelecionarRespostaDiscursiva(this));
        textoDaResposta = new Label("Clique numa resposta para ler o texto do aluno.");
        textoDaResposta.setWrapText(true);
        Formulario formulario = new Formulario();
        CriterioRubrica[] criterios = CriterioRubrica.values();
        for (int i = 0; i < criterios.length; i++) {
            notas[i] = new TextField();
            notas[i].setPromptText("0 a 10");
            notas[i].setPrefColumnCount(4);
            formulario.adicionarCampo(criterios[i].getNome(), notas[i]);
        }
        comentario = new TextField();
        formulario.adicionarCampo("Comentario", comentario);
        Button salvar = new Button("Salvar correcao");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoCorrigirDiscursiva(this));
        formulario.adicionarBotoes(salvar);
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(respostas, textoDaResposta, formulario);
        return caixa;
    }

    private Simulado simuladoSelecionado() {
        LinhaSimulado linha = simulados.getSelecionado();
        if (linha == null) {
            return null;
        }
        return linha.getSimulado();
    }
}
