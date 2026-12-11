package view.comum;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.layout.VBox;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaTrocaSenha extends TelaBase {
    private boolean obrigatoria;
    private PasswordField novaSenha;
    private PasswordField confirmacao;

    public TelaTrocaSenha(JanelaPrincipal janela, boolean obrigatoria) {
        super(janela);
        this.obrigatoria = obrigatoria;
    }

    @Override
    public String getTitulo() {
        if (obrigatoria) {
            return "Defina sua senha";
        }
        return "Trocar minha senha";
    }

    @Override
    protected Node montarConteudo() {
        novaSenha = new PasswordField();
        confirmacao = new PasswordField();
        confirmacao.setOnAction(new AcaoSalvarNovaSenha(this));

        Button salvar = new Button("Salvar nova senha");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarNovaSenha(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nova senha", novaSenha);
        formulario.adicionarCampo("Repita a senha", confirmacao);
        if (obrigatoria) {
            Button sair = new Button("Sair");
            sair.setOnAction(new AcaoSairDaTrocaDeSenha(this));
            formulario.adicionarBotoes(sair, salvar);
        } else {
            formulario.adicionarBotoes(salvar);
        }

        VBox conteudo = new VBox(16);
        if (obrigatoria) {
            Label explicacao = new Label("Sua conta foi criada ou teve a senha redefinida pelo administrador. "
                    + "Antes de continuar, escolha uma senha nova com pelo menos 4 caracteres.");
            explicacao.setWrapText(true);
            explicacao.getStyleClass().add("texto-secundario");
            conteudo.getChildren().add(explicacao);
        }
        conteudo.getChildren().add(formulario);
        return conteudo;
    }

    public void salvar() {
        try {
            getSistema().getAutenticacao().alterarMinhaSenha(getUsuarioLogado(), novaSenha.getText(), confirmacao.getText());
            if (obrigatoria) {
                janela.iniciarSessao();
            } else {
                novaSenha.setText("");
                confirmacao.setText("");
                mostrarSucesso("Senha alterada.");
            }
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void sair() {
        janela.sair();
    }
}
