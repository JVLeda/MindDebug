package view.aluno;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import model.CandidaturaMonitoria;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaCandidatura extends TelaBase {
    private TextArea motivacao;
    private TabelaSimples<LinhaMinhaCandidatura> minhas;

    public TelaCandidatura(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Candidatura a monitoria";
    }

    @Override
    protected Node montarConteudo() {
        motivacao = new TextArea();
        motivacao.setPrefRowCount(4);
        motivacao.setWrapText(true);
        motivacao.setPromptText("Por que voce quer ser monitor desta disciplina?");
        Button enviar = new Button("Enviar candidatura");
        enviar.getStyleClass().add("botao-principal");
        enviar.setOnAction(new AcaoEnviarCandidatura(this));
        Label explicacao = new Label("O professor da disciplina responde. Se aprovada, o administrador cria a sua conta de monitor.");
        explicacao.setWrapText(true);
        explicacao.getStyleClass().add("texto-secundario");
        VBox nova = new VBox(10);
        nova.getChildren().addAll(motivacao, enviar, explicacao);

        minhas = new TabelaSimples<>();
        minhas.adicionarColuna("Data", "data");
        minhas.adicionarColuna("Motivacao", "motivacao");
        minhas.adicionarColuna("Situacao", "status");
        minhas.setPrefHeight(160);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cartao("Nova candidatura", nova), cartao("Minhas candidaturas", minhas));
        atualizar();
        return conteudo;
    }

    public void enviar() {
        try {
            getSistema().getCandidaturas().candidatar(getUsuarioLogado(), getMateriaAberta(), motivacao.getText());
            motivacao.setText("");
            atualizar();
            mostrarSucesso("Candidatura enviada. Acompanhe a resposta aqui.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        ArrayList<LinhaMinhaCandidatura> linhas = new ArrayList<>();
        for (CandidaturaMonitoria candidatura : getSistema().getCandidaturas().listarMinhas(getUsuarioLogado(),
                getMateriaAberta())) {
            linhas.add(new LinhaMinhaCandidatura(candidatura));
        }
        minhas.setItens(linhas);
    }
}
