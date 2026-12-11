package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.CandidaturaMonitoria;
import model.Monitor;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaMonitoresDaMateria extends TelaBase {
    private ListView<Monitor> monitoresDaMateria;
    private ComboBox<Monitor> todosOsMonitores;
    private TextField nome;
    private TextField login;
    private PasswordField senha;
    private TextField tipo;
    private TabelaSimples<LinhaCandidatura> candidaturas;

    public TelaMonitoresDaMateria(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Monitores da disciplina";
    }

    @Override
    protected Node montarConteudo() {
        monitoresDaMateria = new ListView<>();
        monitoresDaMateria.setPrefHeight(240);
        Button remover = new Button("Retirar da disciplina");
        remover.setOnAction(new AcaoRemoverMonitorDaMateria(this));
        VBox lista = new VBox(10);
        lista.getChildren().addAll(monitoresDaMateria, remover);

        todosOsMonitores = new ComboBox<>();
        todosOsMonitores.setMaxWidth(Double.MAX_VALUE);
        Button vincular = new Button("Vincular monitor");
        vincular.getStyleClass().add("botao-principal");
        vincular.setOnAction(new AcaoVincularMonitor(this));
        Formulario formularioVincular = new Formulario();
        formularioVincular.adicionarCampo("Monitor", todosOsMonitores);
        formularioVincular.adicionarBotoes(vincular);

        VBox formularios = new VBox(16);
        formularios.getChildren().addAll(cartao("Vincular monitor ja cadastrado", formularioVincular),
                cartao("Cadastrar novo monitor", montarFormularioNovo()));

        HBox monitores = ladoALado(cartao("Monitores desta disciplina", lista), formularios);
        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(monitores, cartao("Candidaturas a monitoria", montarCandidaturas()));
        atualizar();
        return conteudo;
    }

    public void aprovarCandidatura() {
        responderCandidatura(true);
    }

    public void recusarCandidatura() {
        responderCandidatura(false);
    }

    public void vincular() {
        try {
            Monitor monitor = todosOsMonitores.getValue();
            if (monitor == null) {
                mostrarErro("Escolha um monitor.");
                return;
            }
            getSistema().getMonitoresDaMateria().adicionarMonitorNaMateria(getUsuarioLogado(), getMateriaAberta(), monitor);
            atualizar();
            mostrarSucesso(monitor.getNome() + " atende esta disciplina.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void cadastrar() {
        try {
            Monitor monitor = getSistema().getMonitoresDaMateria().cadastrarEVincularMonitor(getUsuarioLogado(), getMateriaAberta(), nome.getText(),
                    login.getText(), login.getText().trim() + "@minddebug.edu.br", senha.getText(), tipo.getText());
            nome.setText("");
            login.setText("");
            senha.setText("");
            atualizar();
            mostrarSucesso("Monitor " + monitor.getNome() + " cadastrado e vinculado. Ele troca a senha no primeiro acesso.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Monitor monitor = monitoresDaMateria.getSelectionModel().getSelectedItem();
        if (monitor == null) {
            mostrarErro("Escolha um monitor na lista.");
            return;
        }
        pedirConfirmacao("Retirar " + monitor.getNome() + " desta disciplina?", new AcaoConfirmarRemoverMonitor(this));
    }

    public void remover() {
        try {
            getSistema().getMonitoresDaMateria().removerMonitorDaMateria(getUsuarioLogado(), getMateriaAberta(),
                    monitoresDaMateria.getSelectionModel().getSelectedItem());
            atualizar();
            mostrarSucesso("Monitor retirado da disciplina.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    // RF03 do Aluno: professor ou administrador responde as candidaturas da disciplina.
    private VBox montarCandidaturas() {
        candidaturas = new TabelaSimples<>();
        candidaturas.adicionarColuna("Aluno", "aluno");
        candidaturas.adicionarColuna("Data", "data");
        candidaturas.adicionarColuna("Motivacao", "motivacao");
        candidaturas.adicionarColuna("Situacao", "status");
        candidaturas.setPrefHeight(160);
        Button recusar = new Button("Recusar");
        recusar.setOnAction(new AcaoRecusarCandidatura(this));
        Button aprovar = new Button("Aprovar");
        aprovar.getStyleClass().add("botao-principal");
        aprovar.setOnAction(new AcaoAprovarCandidatura(this));
        HBox botoes = new HBox(8);
        botoes.getChildren().addAll(recusar, aprovar);
        Label explicacao = new Label("Aprovar registra a resposta; a conta de monitor e criada pelo administrador.");
        explicacao.getStyleClass().add("texto-secundario");
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(candidaturas, botoes, explicacao);
        return caixa;
    }

    private void responderCandidatura(boolean aprovar) {
        LinhaCandidatura linha = candidaturas.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha uma candidatura na tabela.");
            return;
        }
        try {
            getSistema().getCandidaturas().avaliar(getUsuarioLogado(), getMateriaAberta(), linha.getCandidatura(), aprovar);
            atualizar();
            mostrarSucesso("Candidatura de " + linha.getAluno() + ": " + linha.getCandidatura().getStatus() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private Formulario montarFormularioNovo() {
        nome = new TextField();
        login = new TextField();
        senha = new PasswordField();
        tipo = new TextField("Bolsista");
        Button cadastrar = new Button("Cadastrar e vincular");
        cadastrar.getStyleClass().add("botao-principal");
        cadastrar.setOnAction(new AcaoCadastrarMonitor(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome", nome);
        formulario.adicionarCampo("Login", login);
        formulario.adicionarCampo("Senha provisoria", senha);
        formulario.adicionarCampo("Tipo", tipo);
        formulario.adicionarBotoes(cadastrar);
        return formulario;
    }

    private void atualizar() {
        ArrayList<LinhaCandidatura> linhas = new ArrayList<>();
        for (CandidaturaMonitoria candidatura : getMateriaAberta().getCandidaturas()) {
            linhas.add(new LinhaCandidatura(candidatura));
        }
        candidaturas.setItens(linhas);
        monitoresDaMateria.getItems().setAll(getMateriaAberta().getMonitores());
        todosOsMonitores.getItems().setAll(getSistema().getUsuarios().listarMonitores());
        todosOsMonitores.getSelectionModel().selectFirst();
    }
}
