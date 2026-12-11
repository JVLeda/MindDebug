package view.professor;

import controller.professor.PlanoReforcoController;
import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Aula;
import model.GrupoEstudo;
import model.ObjetoConhecimento;
import model.PlanoReforco;
import model.Simulado;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaPlanosReforco extends TelaBase {
    private TabelaSimples<LinhaPlanoReforco> planos;
    private ComboBox<Simulado> diagnostico;
    private ComboBox<ObjetoConhecimento> objeto;
    private Label sugestao;
    private ComboBox<Aula> aula;
    private ComboBox<GrupoEstudo> grupo;
    private TextArea descricao;
    private ComboBox<Simulado> reavaliacao;

    public TelaPlanosReforco(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Planos de reforco";
    }

    @Override
    protected Node montarConteudo() {
        planos = new TabelaSimples<>();
        planos.adicionarColuna("Objeto de conhecimento", "objeto");
        planos.adicionarColuna("Aberto em", "abertura");
        planos.adicionarColuna("Diagnostico", "diagnostico");
        planos.adicionarColuna("Aula de revisao", "aula");
        planos.adicionarColuna("Grupo", "grupo");
        planos.adicionarColuna("Situacao", "situacao");
        planos.adicionarColuna("Antes", "antes");
        planos.adicionarColuna("Depois", "depois");
        planos.adicionarColuna("Ganho", "ganho");
        planos.setPrefHeight(200);
        Label explicacao = new Label("Antes e depois: percentual de acertos da turma no objeto, no simulado diagnostico"
                + " e no de reavaliacao. Ganho em pontos percentuais.");
        explicacao.setWrapText(true);
        explicacao.getStyleClass().add("texto-secundario");
        VBox lista = new VBox(10);
        lista.getChildren().addAll(planos, explicacao);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().add(cartao("Planos da disciplina", lista));
        if (getUsuarioLogado().podeGerenciarMateria(getMateriaAberta())) {
            conteudo.getChildren().addAll(cartao("Abrir plano a partir do diagnostico", montarNovoPlano()),
                    cartao("Concluir o plano selecionado", montarConclusao()));
        }
        atualizarPlanos();
        return conteudo;
    }

    public void atualizarPlanos() {
        ArrayList<LinhaPlanoReforco> linhas = new ArrayList<>();
        try {
            for (PlanoReforco plano : getSistema().getPlanosReforco().listarPlanos(getUsuarioLogado(), getMateriaAberta())) {
                linhas.add(new LinhaPlanoReforco(plano));
            }
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
        planos.setItens(linhas);
    }

    public void atualizarSugestao() {
        ArrayList<ObjetoConhecimento> abaixo = getSistema().getPlanosReforco().listarObjetosAbaixoDaMeta(diagnostico.getValue());
        objeto.getItems().setAll(abaixo);
        objeto.getSelectionModel().selectFirst();
        if (diagnostico.getValue() == null) {
            sugestao.setText("Publique e aplique um simulado para usar como diagnostico.");
        } else if (abaixo.isEmpty()) {
            sugestao.setText("Nenhum objeto ficou abaixo de " + String.format("%.0f", PlanoReforcoController.META_DE_ACERTOS)
                    + "% de acertos neste simulado (ou ninguem finalizou ainda).");
        } else {
            sugestao.setText(abaixo.size() + " objeto(s) abaixo de " + String.format("%.0f", PlanoReforcoController.META_DE_ACERTOS)
                    + "% de acertos neste simulado.");
        }
    }

    public void abrirPlano() {
        try {
            PlanoReforco plano = getSistema().getPlanosReforco().abrirPlano(getUsuarioLogado(), getMateriaAberta(),
                    diagnostico.getValue(), objeto.getValue(), aula.getValue(), grupo.getValue(), descricao.getText());
            descricao.setText("");
            atualizarPlanos();
            mostrarSucesso("Plano de reforco aberto para " + plano.getObjeto() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void concluirPlano() {
        LinhaPlanoReforco linha = planos.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um plano na tabela.");
            return;
        }
        try {
            getSistema().getPlanosReforco().concluirPlano(getUsuarioLogado(), getMateriaAberta(), linha.getPlano(),
                    reavaliacao.getValue());
            atualizarPlanos();
            mostrarSucesso("Plano concluido. Antes: " + linha.getAntes() + "; depois: " + linha.getDepois() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private VBox montarNovoPlano() {
        diagnostico = new ComboBox<>();
        diagnostico.setPrefWidth(420);
        diagnostico.getItems().setAll(simuladosAplicados());
        diagnostico.setOnAction(new AcaoEscolherDiagnostico(this));
        objeto = new ComboBox<>();
        objeto.setPrefWidth(520);
        sugestao = new Label();
        sugestao.setWrapText(true);
        sugestao.getStyleClass().add("texto-secundario");
        aula = new ComboBox<>();
        aula.getItems().setAll(getMateriaAberta().getAulas());
        aula.setPromptText("Opcional");
        grupo = new ComboBox<>();
        grupo.getItems().setAll(getMateriaAberta().getGrupos());
        grupo.setPromptText("Opcional");
        descricao = new TextArea();
        descricao.setPrefRowCount(3);
        descricao.setWrapText(true);
        descricao.setPromptText("O que sera feito: revisao, lista de exercicios, encontros do grupo com o monitor...");
        Button abrir = new Button("Abrir plano");
        abrir.getStyleClass().add("botao-principal");
        abrir.setOnAction(new AcaoAbrirPlanoReforco(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Simulado diagnostico", diagnostico);
        formulario.adicionarCampo("Objeto", objeto);
        formulario.adicionarLinhaInteira(sugestao);
        formulario.adicionarCampo("Aula de revisao", aula);
        formulario.adicionarCampo("Grupo de estudo", grupo);
        formulario.adicionarCampo("Descricao", descricao);
        formulario.adicionarBotoes(abrir);
        VBox caixa = new VBox(formulario);
        diagnostico.getSelectionModel().selectFirst();
        atualizarSugestao();
        return caixa;
    }

    private HBox montarConclusao() {
        reavaliacao = new ComboBox<>();
        reavaliacao.setPrefWidth(420);
        reavaliacao.getItems().setAll(simuladosAplicados());
        Button concluir = new Button("Concluir plano");
        concluir.getStyleClass().add("botao-principal");
        concluir.setOnAction(new AcaoConcluirPlanoReforco(this));
        HBox linha = new HBox(10);
        linha.getChildren().addAll(new Label("Simulado de reavaliacao"), reavaliacao, concluir);
        return linha;
    }

    private ArrayList<Simulado> simuladosAplicados() {
        ArrayList<Simulado> lista = new ArrayList<>();
        for (Simulado simulado : getMateriaAberta().getSimulados()) {
            if (!simulado.isRascunho()) {
                lista.add(simulado);
            }
        }
        return lista;
    }
}
