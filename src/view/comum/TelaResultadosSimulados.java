package view.comum;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.IndicadorDesempenho;
import model.ItemAvaliacao;
import model.Materia;
import model.Simulado;
import view.CartaoIndicador;
import view.Formato;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaResultadosSimulados extends TelaBase {
    private ComboBox<Simulado> simulados;
    private FlowPane indicadores;
    private VBox areaGrafico;
    private TabelaSimples<LinhaIndicador> porObjeto;
    private TabelaSimples<LinhaIndicador> porCompetencia;
    private ComboBox<ItemAvaliacao> questoes;
    private TabelaSimples<LinhaIndicador> alternativas;
    private Label percepcao;

    public TelaResultadosSimulados(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Resultados dos simulados";
    }

    @Override
    protected Node montarConteudo() {
        Materia materia = getMateriaAberta();
        simulados = new ComboBox<>();
        simulados.setPrefWidth(420);
        simulados.getItems().setAll(getSistema().getResultadosSimulados().listarSimuladosComResultado(getUsuarioLogado(), materia));
        simulados.setOnAction(new AcaoEscolherSimuladoDosResultados(this));
        HBox escolha = new HBox(10);
        escolha.getChildren().addAll(new Label("Simulado"), simulados);
        Label aviso = new Label("Desempenho da turma no simulado da disciplina. Nao e o Conceito Enade e nao mostra"
                + " o resultado de nenhum aluno.");
        aviso.setWrapText(true);
        aviso.getStyleClass().add("texto-secundario");

        indicadores = new FlowPane(12, 12);
        areaGrafico = new VBox();
        porObjeto = tabelaDeAcertos("Objeto de conhecimento");
        porCompetencia = tabelaDeAcertos("Competencia");
        VBox objetos = new VBox(10);
        objetos.getChildren().addAll(areaGrafico, porObjeto);

        VBox distribuicao = montarDistribuicao();
        percepcao = new Label();
        percepcao.setWrapText(true);

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(escolha, aviso, indicadores, cartao("Acertos por objeto de conhecimento", objetos),
                cartao("Acertos por competencia", porCompetencia), cartao("Escolhas por alternativa", distribuicao),
                cartao("Percepcao da turma (anonima)", percepcao),
                cartao("Cobertura da matriz no banco de questoes", montarCobertura()));
        simulados.getSelectionModel().selectFirst();
        atualizar();
        return conteudo;
    }

    public void atualizar() {
        Simulado simulado = simulados.getValue();
        indicadores.getChildren().clear();
        areaGrafico.getChildren().clear();
        questoes.getItems().clear();
        if (simulado == null) {
            indicadores.getChildren().add(new Label("Nenhum simulado publicado nesta disciplina."));
            porObjeto.setItens(new ArrayList<LinhaIndicador>());
            porCompetencia.setItens(new ArrayList<LinhaIndicador>());
            percepcao.setText("");
            atualizarDistribuicao();
            return;
        }
        try {
            Materia materia = getMateriaAberta();
            double participacao = getSistema().getResultadosSimulados().calcularParticipacao(getUsuarioLogado(), materia, simulado);
            double media = getSistema().getResultadosSimulados().calcularMediaDaTurma(getUsuarioLogado(), materia, simulado);
            indicadores.getChildren().addAll(
                    new CartaoIndicador("Finalizaram", simulado.contarFinalizadas() + " de " + materia.getEstudantes().size()),
                    new CartaoIndicador("Participacao", Formato.percentual(participacao)),
                    new CartaoIndicador("Media de acertos", Formato.percentual(media)),
                    new CartaoIndicador("Situacao", simulado.getSituacao().getNome()));
            ArrayList<IndicadorDesempenho> objetos = getSistema().getResultadosSimulados().acertosPorObjeto(getUsuarioLogado(),
                    materia, simulado);
            porObjeto.setItens(linhas(objetos));
            areaGrafico.getChildren().add(montarGrafico(objetos));
            porCompetencia.setItens(linhas(getSistema().getResultadosSimulados().acertosPorCompetencia(getUsuarioLogado(),
                    materia, simulado)));
            for (ItemAvaliacao item : simulado.getItens()) {
                if (item.isObjetiva()) {
                    questoes.getItems().add(item);
                }
            }
            questoes.getSelectionModel().selectFirst();
            mostrarPercepcao(simulado);
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
        atualizarDistribuicao();
    }

    public void atualizarDistribuicao() {
        ItemAvaliacao item = questoes.getValue();
        if (item == null) {
            alternativas.setItens(new ArrayList<LinhaIndicador>());
            return;
        }
        try {
            alternativas.setItens(linhas(getSistema().getResultadosSimulados().distribuicaoDasAlternativas(getUsuarioLogado(),
                    getMateriaAberta(), simulados.getValue(), item)));
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private TabelaSimples<LinhaIndicador> tabelaDeAcertos(String primeiraColuna) {
        TabelaSimples<LinhaIndicador> tabela = new TabelaSimples<>();
        tabela.adicionarColuna(primeiraColuna, "descricao");
        tabela.adicionarColuna("Respostas", "respostas");
        tabela.adicionarColuna("Acertos", "acertos");
        tabela.adicionarColuna("% de acertos", "percentual");
        tabela.setPrefHeight(200);
        return tabela;
    }

    private TabelaSimples<LinhaIndicador> montarCobertura() {
        TabelaSimples<LinhaIndicador> tabela = new TabelaSimples<>();
        tabela.adicionarColuna("Objeto de conhecimento", "descricao");
        tabela.adicionarColuna("Questoes aprovadas", "respostas");
        tabela.adicionarColuna("Situacao", "cobertura");
        tabela.setPrefHeight(240);
        try {
            tabela.setItens(linhas(getSistema().getResultadosSimulados().coberturaDaMatriz(getUsuarioLogado(),
                    getMateriaAberta())));
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
        return tabela;
    }

    private void mostrarPercepcao(Simulado simulado) {
        if (!simulado.temPercepcoesSuficientes()) {
            percepcao.setText("A percepcao aparece com " + Simulado.MINIMO_PERCEPCOES + " ou mais respostas, para nao identificar"
                    + " ninguem. Respostas ate agora: " + simulado.getPercepcoes().size() + ".");
            return;
        }
        percepcao.setText(simulado.getPercepcoes().size() + " respostas. Dificuldade media: "
                + String.format("%.1f", simulado.mediaDaDificuldadePercebida()) + " de 5. Preparo medio: "
                + String.format("%.1f", simulado.mediaDoPreparoPercebido()) + " de 5. Acharam o tempo suficiente: "
                + Formato.percentual(simulado.percentualTempoSuficiente()) + ".");
    }

    private BarChart<String, Number> montarGrafico(ArrayList<IndicadorDesempenho> objetos) {
        CategoryAxis eixoObjetos = new CategoryAxis();
        eixoObjetos.setAnimated(false);
        NumberAxis eixoPercentual = new NumberAxis(0, 100, 20);
        eixoPercentual.setAnimated(false);
        eixoPercentual.setLabel("% de acertos");
        BarChart<String, Number> grafico = new BarChart<>(eixoObjetos, eixoPercentual);
        grafico.setAnimated(false);
        grafico.setLegendVisible(false);
        grafico.setPrefSize(620, 260);
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (IndicadorDesempenho indicador : objetos) {
            String descricao = indicador.getDescricao();
            String sigla = descricao.substring(0, descricao.indexOf('.'));
            serie.getData().add(new XYChart.Data<String, Number>(sigla, indicador.getPercentual()));
        }
        grafico.getData().add(serie);
        return grafico;
    }

    private ArrayList<LinhaIndicador> linhas(ArrayList<IndicadorDesempenho> indicadores) {
        ArrayList<LinhaIndicador> linhas = new ArrayList<>();
        for (IndicadorDesempenho indicador : indicadores) {
            linhas.add(new LinhaIndicador(indicador));
        }
        return linhas;
    }

    private VBox montarDistribuicao() {
        questoes = new ComboBox<>();
        questoes.setPrefWidth(520);
        questoes.setOnAction(new AcaoEscolherQuestaoDaDistribuicao(this));
        alternativas = new TabelaSimples<>();
        alternativas.adicionarColuna("Alternativa", "descricao");
        alternativas.adicionarColuna("Escolhas", "respostas");
        alternativas.adicionarColuna("Correta", "correta");
        alternativas.setPrefHeight(190);
        VBox distribuicao = new VBox(10);
        distribuicao.getChildren().addAll(questoes, alternativas);
        return distribuicao;
    }
}
