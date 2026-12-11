package view.comum;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.Curso;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaCadastroAluno extends TelaBase {
    private TextField nome;
    private TextField email;
    private TextField matricula;
    private PasswordField senha;
    private ComboBox<Curso> curso;

    public TelaCadastroAluno(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Criar conta de aluno";
    }

    @Override
    protected Node montarConteudo() {
        nome = new TextField();
        email = new TextField();
        matricula = new TextField();
        senha = new PasswordField();
        curso = new ComboBox<>();
        curso.getItems().setAll(getSistema().getEstrutura().listarCursos());
        curso.getSelectionModel().selectFirst();
        curso.setMaxWidth(Double.MAX_VALUE);

        Button voltar = new Button("Voltar");
        voltar.setOnAction(new AcaoVoltarAoLogin(this));
        Button cadastrar = new Button("Criar conta");
        cadastrar.getStyleClass().add("botao-principal");
        cadastrar.setOnAction(new AcaoCadastrarAluno(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome", nome);
        formulario.adicionarCampo("E-mail", email);
        formulario.adicionarCampo("Matricula", matricula);
        formulario.adicionarCampo("Senha", senha);
        formulario.adicionarCampo("Curso", curso);
        formulario.adicionarBotoes(voltar, cadastrar);
        return formulario;
    }

    public void cadastrar() {
        try {
            getSistema().getUsuarios().cadastrarEstudante(nome.getText(), email.getText(), matricula.getText(),
                    senha.getText(), curso.getValue());
            mostrarSucesso("Conta criada. Volte e entre com a matricula " + matricula.getText().trim() + ".");
            nome.setText("");
            email.setText("");
            senha.setText("");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void voltarAoLogin() {
        janela.mostrarLogin();
    }
}
