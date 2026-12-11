package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.MatrizPermissoes;
import model.Perfil;
import model.Permissao;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaPermissoes extends TelaBase {
    private ComboBox<Perfil> perfis;
    private CheckBox[] caixas = new CheckBox[Permissao.values().length];
    private TabelaSimples<LinhaPermissao> matrizVigente;

    public TelaPermissoes(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Permissoes";
    }

    @Override
    protected Node montarConteudo() {
        perfis = new ComboBox<>();
        perfis.getItems().addAll(Perfil.values());
        perfis.setOnAction(new AcaoEscolherPerfilDasPermissoes(this));
        Formulario escolha = new Formulario();
        escolha.adicionarCampo("Perfil", perfis);

        VBox listaDeCaixas = new VBox(8);
        Permissao[] permissoes = Permissao.values();
        for (int i = 0; i < permissoes.length; i++) {
            caixas[i] = new CheckBox(permissoes[i].getModulo() + " / " + permissoes[i].getAcao() + ": "
                    + permissoes[i].getDescricao());
            listaDeCaixas.getChildren().add(caixas[i]);
        }

        Button restaurar = new Button("Restaurar padrao");
        restaurar.setOnAction(new AcaoRestaurarPermissoesPadrao(this));
        Button salvar = new Button("Salvar permissoes do perfil");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarPermissoes(this));
        HBox botoes = new HBox(8);
        botoes.getChildren().addAll(restaurar, salvar);

        Label explicacao = new Label("A matriz so restringe: desmarcar bloqueia a acao para o perfil; marcar uma "
                + "acao que o perfil nao faz no sistema (por exemplo, aluno criar aula) nao a libera.");
        explicacao.setWrapText(true);
        explicacao.getStyleClass().add("texto-secundario");

        VBox edicao = new VBox(12);
        edicao.getChildren().addAll(escolha, listaDeCaixas, botoes, explicacao);

        montarMatrizVigente();
        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cartao("Editar perfil", edicao), cartao("Matriz de permissoes vigente", matrizVigente));
        perfis.getSelectionModel().selectFirst();
        atualizar();
        return conteudo;
    }

    public void marcarCaixas() {
        MatrizPermissoes matriz = getSistema().getPermissoes().getMatrizVigente();
        Permissao[] permissoes = Permissao.values();
        for (int i = 0; i < permissoes.length; i++) {
            caixas[i].setSelected(perfis.getValue() != null && matriz.permite(perfis.getValue(), permissoes[i]));
        }
    }

    public void salvar() {
        ArrayList<Permissao> marcadas = new ArrayList<>();
        Permissao[] permissoes = Permissao.values();
        for (int i = 0; i < permissoes.length; i++) {
            if (caixas[i].isSelected()) {
                marcadas.add(permissoes[i]);
            }
        }
        try {
            getSistema().getPermissoes().salvarPermissoesDoPerfil(getUsuarioLogado(), perfis.getValue(), marcadas);
            atualizar();
            mostrarSucesso("Permissoes do perfil " + perfis.getValue().getNome() + " salvas.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRestaurar() {
        pedirConfirmacao("Voltar todos os perfis para as permissoes padrao do sistema?",
                new AcaoConfirmarRestaurarPermissoes(this));
    }

    public void restaurarPadrao() {
        try {
            getSistema().getPermissoes().restaurarPadrao(getUsuarioLogado());
            atualizar();
            mostrarSucesso("Permissoes padrao restauradas.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        MatrizPermissoes matriz = getSistema().getPermissoes().getMatrizVigente();
        ArrayList<LinhaPermissao> linhas = new ArrayList<>();
        for (Permissao permissao : Permissao.values()) {
            linhas.add(new LinhaPermissao(permissao, matriz));
        }
        matrizVigente.setItens(linhas);
        marcarCaixas();
    }

    private void montarMatrizVigente() {
        matrizVigente = new TabelaSimples<>();
        matrizVigente.adicionarColuna("Permissao", "permissao");
        matrizVigente.adicionarColuna("Administrador", "administrador");
        matrizVigente.adicionarColuna("Professor", "professor");
        matrizVigente.adicionarColuna("Monitor", "monitor");
        matrizVigente.adicionarColuna("Aluno", "aluno");
    }
}
