package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Curso;
import model.Perfil;
import model.Usuario;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaComBusca;
import view.TelaBase;

import java.util.ArrayList;

public class TelaUsuarios extends TelaBase {
    private TabelaComBusca<LinhaUsuario> usuarios;
    private Usuario emEdicao;
    private Label modo;
    private TextField nome;
    private TextField login;
    private TextField email;
    private PasswordField senha;
    private ComboBox<Perfil> perfil;
    private ComboBox<Curso> curso;
    private CheckBox exigirTroca;
    private PasswordField novaSenha;
    private Button botaoSalvar;

    public TelaUsuarios(JanelaPrincipal janela) {
        super(janela);
    }

    public TextField getCampoNome() {
        return nome;
    }

    public TextField getCampoLogin() {
        return login;
    }

    public TextField getCampoEmail() {
        return email;
    }

    public PasswordField getCampoSenha() {
        return senha;
    }

    public ComboBox<Perfil> getCampoPerfil() {
        return perfil;
    }

    public ComboBox<Curso> getCampoCurso() {
        return curso;
    }

    public Button getBotaoSalvar() {
        return botaoSalvar;
    }

    @Override
    public String getTitulo() {
        return "Usuarios";
    }

    @Override
    protected Node montarConteudo() {
        usuarios = new TabelaComBusca<>("Buscar por nome, login, e-mail ou perfil");
        usuarios.adicionarColuna("Nome", "nome");
        usuarios.adicionarColuna("Login", "login");
        usuarios.adicionarColuna("E-mail", "email");
        usuarios.adicionarColuna("Perfil", "perfil");
        usuarios.adicionarColuna("Situacao", "situacao");

        Button editar = new Button("Editar selecionado");
        editar.setOnAction(new AcaoEditarUsuario(this));
        Button desativar = new Button("Desativar");
        desativar.setOnAction(new AcaoDesativarUsuario(this));
        Button reativar = new Button("Reativar");
        reativar.setOnAction(new AcaoReativarUsuario(this));
        Button remover = new Button("Remover");
        remover.setOnAction(new AcaoRemoverUsuario(this));
        HBox acoes = new HBox(8);
        acoes.getChildren().addAll(editar, desativar, reativar, remover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(usuarios, acoes);

        VBox lateral = new VBox(16);
        lateral.getChildren().addAll(cartao("Conta", montarFormulario()), cartao("Redefinir senha", montarSenha()));

        HBox conteudo = ladoALado(cartao("Usuarios cadastrados", lista), lateral);
        atualizar();
        novo();
        return conteudo;
    }

    public void salvar() {
        try {
            if (emEdicao == null) {
                Usuario criado = getSistema().getUsuarios().cadastrarUsuarioPeloAdministrador(getUsuarioLogado(),
                        perfil.getValue(), nome.getText(), login.getText(), email.getText(), senha.getText(),
                        curso.getValue());
                mostrarSucesso("Conta de " + criado.getNome() + " criada. A senha sera trocada no primeiro acesso.");
            } else {
                getSistema().getUsuarios().atualizarUsuario(getUsuarioLogado(), emEdicao, nome.getText(),
                        email.getText(), exigirTroca.isSelected());
                mostrarSucesso("Conta de " + emEdicao.getNome() + " alterada.");
            }
            atualizar();
            novo();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void editarSelecionado() {
        Usuario usuario = usuarioSelecionado();
        if (usuario == null) {
            return;
        }
        emEdicao = usuario;
        modo.setText("Editando " + usuario.getNome() + ". Login, perfil e curso nao mudam por aqui.");
        nome.setText(usuario.getNome());
        login.setText(usuario.getLogin());
        email.setText(usuario.getEmail());
        senha.setText("");
        perfil.setValue(usuario.getPerfil());
        curso.setValue(usuario.getCurso());
        exigirTroca.setSelected(usuario.isTrocaDeSenhaObrigatoria());
        habilitarCamposDeCadastro(false);
    }

    public void novo() {
        emEdicao = null;
        modo.setText("Nova conta. A pessoa troca a senha provisoria no primeiro acesso.");
        nome.setText("");
        login.setText("");
        email.setText("");
        senha.setText("");
        perfil.setValue(Perfil.PROFESSOR);
        curso.setValue(null);
        exigirTroca.setSelected(true);
        habilitarCamposDeCadastro(true);
    }

    public void pedirParaDesativar() {
        Usuario usuario = usuarioSelecionado();
        if (usuario == null) {
            return;
        }
        pedirConfirmacao("Desativar a conta de " + usuario.getNome() + "? A pessoa nao consegue mais entrar.",
                new AcaoConfirmarDesativarUsuario(this));
    }

    public void desativar() {
        try {
            Usuario usuario = usuarios.getSelecionado().getUsuario();
            getSistema().getUsuarios().desativarUsuario(getUsuarioLogado(), usuario);
            atualizar();
            mostrarSucesso("Conta de " + usuario.getNome() + " desativada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void reativar() {
        Usuario usuario = usuarioSelecionado();
        if (usuario == null) {
            return;
        }
        try {
            getSistema().getUsuarios().reativarUsuario(getUsuarioLogado(), usuario);
            atualizar();
            mostrarSucesso("Conta de " + usuario.getNome() + " reativada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Usuario usuario = usuarioSelecionado();
        if (usuario == null) {
            return;
        }
        pedirConfirmacao("Remover a conta de " + usuario.getNome() + "?", new AcaoConfirmarRemoverUsuario(this));
    }

    public void remover() {
        try {
            Usuario usuario = usuarios.getSelecionado().getUsuario();
            getSistema().getUsuarios().removerUsuario(getUsuarioLogado(), usuario);
            if (usuario == emEdicao) {
                novo();
            }
            atualizar();
            mostrarSucesso("Conta de " + usuario.getNome() + " removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void redefinirSenha() {
        Usuario usuario = usuarioSelecionado();
        if (usuario == null) {
            return;
        }
        try {
            getSistema().getUsuarios().redefinirSenhaDeUsuario(getUsuarioLogado(), usuario, novaSenha.getText());
            novaSenha.setText("");
            atualizar();
            mostrarSucesso("Senha de " + usuario.getNome() + " redefinida. Ela sera trocada no proximo acesso.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private VBox montarFormulario() {
        modo = new Label();
        modo.getStyleClass().add("texto-secundario");
        modo.setWrapText(true);
        modo.setMaxWidth(320);
        nome = new TextField();
        login = new TextField();
        email = new TextField();
        senha = new PasswordField();
        perfil = new ComboBox<>();
        perfil.getItems().addAll(Perfil.PROFESSOR, Perfil.MONITOR, Perfil.ALUNO);
        curso = new ComboBox<>();
        curso.getItems().setAll(getSistema().getEstrutura().listarCursos());
        curso.setPromptText("Obrigatorio para aluno");
        curso.setMaxWidth(Double.MAX_VALUE);
        exigirTroca = new CheckBox("Exigir troca de senha no proximo acesso");
        Button limpar = new Button("Nova conta");
        limpar.setOnAction(new AcaoNovaConta(this));
        botaoSalvar = new Button("Salvar");
        botaoSalvar.getStyleClass().add("botao-principal");
        botaoSalvar.setOnAction(new AcaoSalvarUsuario(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome completo", nome);
        formulario.adicionarCampo("Login ou matricula", login);
        formulario.adicionarCampo("E-mail", email);
        formulario.adicionarCampo("Senha provisoria", senha);
        formulario.adicionarCampo("Perfil", perfil);
        formulario.adicionarCampo("Curso", curso);
        formulario.adicionarLinhaInteira(exigirTroca);
        formulario.adicionarBotoes(limpar, botaoSalvar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(modo, formulario);
        return caixa;
    }

    private Formulario montarSenha() {
        novaSenha = new PasswordField();
        Button redefinir = new Button("Redefinir senha do selecionado");
        redefinir.setOnAction(new AcaoRedefinirSenha(this));
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Senha provisoria", novaSenha);
        formulario.adicionarBotoes(redefinir);
        return formulario;
    }

    // RN02J: conta criada pelo administrador exige troca de senha no primeiro acesso.
    private void habilitarCamposDeCadastro(boolean criando) {
        login.setDisable(!criando);
        senha.setDisable(!criando);
        perfil.setDisable(!criando);
        curso.setDisable(!criando);
        exigirTroca.setDisable(criando);
    }

    private Usuario usuarioSelecionado() {
        LinhaUsuario linha = usuarios.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um usuario na tabela.");
            return null;
        }
        return linha.getUsuario();
    }

    private void atualizar() {
        ArrayList<LinhaUsuario> linhas = new ArrayList<>();
        for (Usuario usuario : getSistema().getUsuarios().listarUsuarios(getUsuarioLogado())) {
            linhas.add(new LinhaUsuario(usuario));
        }
        usuarios.setItens(linhas);
    }
}
