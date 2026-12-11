package view.aluno;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import model.Atividade;
import model.EntregaAtividade;
import model.GrupoEstudo;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaMinhasAtividades extends TelaBase {
    private TabelaSimples<LinhaMinhaAtividade> atividades;
    private Label detalhes;
    private TextArea resposta;
    private Label avaliacao;

    public TelaMinhasAtividades(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Minhas atividades";
    }

    @Override
    protected Node montarConteudo() {
        atividades = new TabelaSimples<>();
        atividades.adicionarColuna("Grupo", "grupo");
        atividades.adicionarColuna("Atividade", "atividade");
        atividades.adicionarColuna("Prazo", "prazo");
        atividades.adicionarColuna("Situacao", "situacao");
        atividades.setPrefHeight(200);
        atividades.setOnMouseClicked(new AcaoSelecionarMinhaAtividade(this));

        detalhes = new Label("Clique numa atividade para ver o enunciado.");
        detalhes.setWrapText(true);
        resposta = new TextArea();
        resposta.setPrefRowCount(5);
        resposta.setWrapText(true);
        resposta.setPromptText("Sua resposta");
        avaliacao = new Label();
        avaliacao.setWrapText(true);
        avaliacao.getStyleClass().add("texto-secundario");
        Button entregar = new Button("Entregar");
        entregar.getStyleClass().add("botao-principal");
        entregar.setOnAction(new AcaoEntregarAtividade(this));

        VBox entrega = new VBox(10);
        entrega.getChildren().addAll(detalhes, resposta, entregar, avaliacao);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(cartao("Atividades dos meus grupos", atividades), cartao("Entrega", entrega));
        atualizar();
        return conteudo;
    }

    public void mostrarAtividade() {
        LinhaMinhaAtividade linha = atividades.getSelecionado();
        if (linha == null) {
            return;
        }
        Atividade atividade = linha.getAtividadeDaLinha();
        detalhes.setText(atividade.getTitulo() + " (prazo " + linha.getPrazo() + "): " + atividade.getDescricao());
        EntregaAtividade minha = linha.getMinhaEntrega();
        resposta.setText("");
        avaliacao.setText("");
        if (minha != null) {
            resposta.setText(minha.getResposta());
            if (minha.isAvaliada()) {
                avaliacao.setText("Nota " + minha.getNota() + ". " + minha.getComentario());
            }
        }
    }

    public void entregar() {
        LinhaMinhaAtividade linha = atividades.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha uma atividade na tabela.");
            return;
        }
        try {
            getSistema().getEntregas().entregar(getUsuarioLogado(), getMateriaAberta(), linha.getGrupoDaAtividade(),
                    linha.getAtividadeDaLinha(), resposta.getText());
            atualizar();
            mostrarSucesso("Entrega de \"" + linha.getAtividade() + "\" registrada.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        ArrayList<LinhaMinhaAtividade> linhas = new ArrayList<>();
        for (GrupoEstudo grupo : getSistema().getEntregas().listarMeusGrupos(getUsuarioLogado(), getMateriaAberta())) {
            for (Atividade atividade : grupo.getAtividades()) {
                linhas.add(new LinhaMinhaAtividade(grupo, atividade, getUsuarioLogado()));
            }
        }
        atividades.setItens(linhas);
    }
}
