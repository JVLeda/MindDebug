package view.comum;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Usuario;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaLogin extends TelaBase {
    private TextField campoLogin;
    private PasswordField campoSenha;

    public TelaLogin(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Entrar no MindDebug";
    }

    @Override
    protected Node montarConteudo() {
        Label apresentacao = new Label("Feedback de entendimento, monitoria e simulados ENADE das disciplinas.");
        apresentacao.getStyleClass().add("texto-secundario");
        apresentacao.setWrapText(true);

        campoLogin = new TextField();
        campoLogin.setPromptText("Login ou matricula");
        campoSenha = new PasswordField();
        campoSenha.setOnAction(new AcaoEntrar(this));

        Button entrar = new Button("Entrar");
        entrar.getStyleClass().add("botao-principal");
        entrar.setDefaultButton(true);
        entrar.setOnAction(new AcaoEntrar(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Usuario", campoLogin);
        formulario.adicionarCampo("Senha", campoSenha);
        formulario.adicionarBotoes(entrar);

        Button cadastro = new Button("Criar conta de aluno");
        cadastro.setOnAction(new AcaoAbrirCadastroAluno(this));
        Button esqueci = new Button("Esqueci minha senha");
        esqueci.setOnAction(new AcaoEsqueciSenha(this));
        HBox outrasOpcoes = new HBox(8);
        outrasOpcoes.getChildren().addAll(cadastro, esqueci);

        Label acessos = new Label("Acessos de demonstracao (senha 1234): admin, prof, monitor e 2026001.");
        acessos.getStyleClass().add("texto-secundario");
        acessos.setWrapText(true);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(apresentacao, formulario, outrasOpcoes, acessos);
        return conteudo;
    }

    public void entrar() {
        try {
            Usuario usuario = getSistema().getAutenticacao().fazerLogin(campoLogin.getText(), campoSenha.getText());
            janela.entrar(usuario);
        } catch (MindDebugException erro) {
            campoSenha.setText("");
            mostrarErro(erro.getMessage());
        }
    }

    public void abrirCadastroAluno() {
        janela.mostrarCadastroAluno();
    }

    public void mostrarAjudaDaSenha() {
        mostrarAviso("Procure o Administrador do Sistema para redefinir sua senha.");
    }
}
