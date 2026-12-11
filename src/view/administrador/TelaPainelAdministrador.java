package view.administrador;

import controller.administrador.PainelAdministradorController;
import excecao.MindDebugException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.LogAuditoria;
import model.Perfil;
import view.CartaoIndicador;
import view.JanelaPrincipal;
import view.TabelaComBusca;
import view.TelaBase;

import java.util.ArrayList;
import java.util.HashMap;

public class TelaPainelAdministrador extends TelaBase {
    private static final int LIMITE_INICIAL_ACOES = 100;
    private static final int INCREMENTO_ACOES = 100;

    private int limiteAcoes = LIMITE_INICIAL_ACOES;
    private TabelaComBusca<LinhaLog> tabelaAcoes;
    private Label resumoAcoes;
    private Button botaoMostrarMais;

    public TelaPainelAdministrador(JanelaPrincipal janela) {
        super(janela);
    }

    public TabelaComBusca<LinhaLog> getTabelaAcoes() {
        return tabelaAcoes;
    }

    public Button getBotaoMostrarMais() {
        return botaoMostrarMais;
    }

    public Label getResumoAcoes() {
        return resumoAcoes;
    }

    public int getLimiteAcoes() {
        return limiteAcoes;
    }

    @Override
    public String getTitulo() {
        return "Painel do administrador";
    }

    @Override
    protected Node montarConteudo() {
        VBox conteudo = new VBox(16);
        try {
            PainelAdministradorController painel = getSistema().getPainelAdministrador();
            HashMap<Perfil, Integer> porPerfil = painel.contarUsuariosPorPerfil(getUsuarioLogado());
            conteudo.getChildren().addAll(
                    montarIndicadores(painel, porPerfil),
                    cartao("Auditoria", montarUltimasAcoes(painel)),
                    cartao("Contas por perfil", montarGrafico(porPerfil)));
        } catch (MindDebugException erro) {
            Label aviso = new Label(erro.getMessage());
            aviso.getStyleClass().add("mensagem-erro");
            conteudo.getChildren().add(aviso);
        }
        return conteudo;
    }

    private FlowPane montarIndicadores(PainelAdministradorController painel, HashMap<Perfil, Integer> porPerfil) {
        FlowPane indicadores = new FlowPane(12, 12);
        indicadores.getChildren().addAll(
                new CartaoIndicador("Alunos", texto(porPerfil.get(Perfil.ALUNO))),
                new CartaoIndicador("Professores", texto(porPerfil.get(Perfil.PROFESSOR))),
                new CartaoIndicador("Monitores", texto(porPerfil.get(Perfil.MONITOR))),
                new CartaoIndicador("Cursos", String.valueOf(painel.contarCursos())),
                new CartaoIndicador("Disciplinas", String.valueOf(painel.contarDisciplinas())),
                new CartaoIndicador("Disciplinas sem professor", String.valueOf(painel.contarDisciplinasSemProfessor())),
                new CartaoIndicador("Contas desativadas", String.valueOf(painel.contarContasDesativadas())),
                new CartaoIndicador("Trocas de senha pendentes", String.valueOf(painel.contarTrocasDeSenhaPendentes())),
                new CartaoIndicador("Simulados aplicados", String.valueOf(painel.contarSimuladosAplicados())),
                new CartaoIndicador("Planos abertos", String.valueOf(painel.contarPlanos(false))),
                new CartaoIndicador("Planos concluidos", String.valueOf(painel.contarPlanos(true))),
                new CartaoIndicador("Ganho dos planos", ganhoMedio(painel)));
        return indicadores;
    }

    private String ganhoMedio(PainelAdministradorController painel) {
        if (painel.contarPlanosComGanhoMedido() == 0) {
            return "Sem dados";
        }
        return String.format("%+.0f p.p.", painel.calcularGanhoMedioDosPlanos());
    }

    private BarChart<String, Number> montarGrafico(HashMap<Perfil, Integer> porPerfil) {
        CategoryAxis eixoPerfis = new CategoryAxis();
        eixoPerfis.setAnimated(false);
        int maior = 0;
        for (Perfil perfil : Perfil.values()) {
            if (numero(porPerfil.get(perfil)) > maior) {
                maior = numero(porPerfil.get(perfil));
            }
        }
        NumberAxis eixoQuantidade = new NumberAxis(0, maior + 1, 1);
        eixoQuantidade.setAnimated(false);
        eixoQuantidade.setLabel("Contas");
        eixoQuantidade.setMinorTickCount(0);

        BarChart<String, Number> grafico = new BarChart<>(eixoPerfis, eixoQuantidade);
        grafico.setAnimated(false);
        grafico.setLegendVisible(false);
        grafico.setPrefSize(380, 300);
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Perfil perfil : Perfil.values()) {
            serie.getData().add(new XYChart.Data<String, Number>(perfil.getNome(), numero(porPerfil.get(perfil))));
        }
        grafico.getData().add(serie);
        return grafico;
    }

    private VBox montarUltimasAcoes(PainelAdministradorController painel) {
        tabelaAcoes = new TabelaComBusca<>("Buscar por data, usuario, acao ou detalhes");
        tabelaAcoes.adicionarColuna("Quando", "quando", 135);
        tabelaAcoes.adicionarColuna("Usuario", "usuario", 190);
        tabelaAcoes.adicionarColuna("Acao", "acao", 165);
        tabelaAcoes.adicionarColuna("Detalhes", "detalhes", 360);
        tabelaAcoes.getTabela().setPrefHeight(300);

        resumoAcoes = new Label();
        resumoAcoes.getStyleClass().add("texto-secundario");
        botaoMostrarMais = new Button("Mostrar mais");
        botaoMostrarMais.setOnAction(new AcaoMostrarMaisAcoes(this));

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox rodape = new HBox(12);
        rodape.setAlignment(Pos.CENTER_LEFT);
        rodape.getChildren().addAll(resumoAcoes, espaco, botaoMostrarMais);

        carregarAcoes(painel);
        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(tabelaAcoes, rodape);
        return caixa;
    }

    public void mostrarMaisAcoes() {
        limiteAcoes += INCREMENTO_ACOES;
        try {
            carregarAcoes(getSistema().getPainelAdministrador());
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void carregarAcoes(PainelAdministradorController painel) {
        ArrayList<LogAuditoria> consultadas = painel.listarUltimasAcoes(getUsuarioLogado(), limiteAcoes + 1);
        boolean temMais = consultadas.size() > limiteAcoes;
        int quantidade = consultadas.size();
        if (temMais) {
            quantidade = limiteAcoes;
        }
        ArrayList<LinhaLog> linhas = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            linhas.add(new LinhaLog(consultadas.get(i)));
        }
        tabelaAcoes.setItens(linhas);
        botaoMostrarMais.setDisable(!temMais);
        if (temMais) {
            resumoAcoes.setText("Mostrando as " + linhas.size() + " acoes mais recentes.");
        } else {
            resumoAcoes.setText("Mostrando todas as " + linhas.size() + " acoes.");
        }
    }

    private int numero(Integer quantidade) {
        if (quantidade == null) {
            return 0;
        }
        return quantidade;
    }

    private String texto(Integer quantidade) {
        return String.valueOf(numero(quantidade));
    }
}
