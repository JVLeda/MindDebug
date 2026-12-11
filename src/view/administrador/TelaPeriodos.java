package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Curso;
import model.Periodo;
import util.Validador;
import view.Formato;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaPeriodos extends TelaBase {
    private Validador validador = new Validador();
    private ComboBox<Curso> cursos;
    private TabelaSimples<LinhaPeriodo> periodos;
    private Periodo emEdicao;
    private Label modo;
    private TextField numero;
    private TextField nome;
    private TextField ano;
    private ComboBox<String> semestre;
    private TextField dataInicio;
    private TextField dataFim;
    private CheckBox ativo;

    public TelaPeriodos(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Periodos letivos";
    }

    @Override
    protected Node montarConteudo() {
        cursos = new ComboBox<>();
        cursos.getItems().setAll(getSistema().getEstrutura().listarCursos());
        cursos.setOnAction(new AcaoEscolherCursoDosPeriodos(this));
        Formulario filtro = new Formulario();
        filtro.adicionarCampo("Curso", cursos);

        periodos = new TabelaSimples<>();
        periodos.adicionarColuna("N.", "numero");
        periodos.adicionarColuna("Nome", "nome");
        periodos.adicionarColuna("Ano.semestre", "anoSemestre");
        periodos.adicionarColuna("Inicio", "inicio");
        periodos.adicionarColuna("Termino", "termino");
        periodos.adicionarColuna("Situacao", "situacao");
        periodos.adicionarColuna("Disciplinas", "disciplinas");
        Button editar = new Button("Editar selecionado");
        editar.setOnAction(new AcaoEditarPeriodo(this));
        Button remover = new Button("Remover");
        remover.setOnAction(new AcaoRemoverPeriodo(this));
        HBox acoes = new HBox(8);
        acoes.getChildren().addAll(editar, remover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(filtro, periodos, acoes);

        HBox conteudo = ladoALado(cartao("Periodos do curso", lista), cartao("Periodo", montarFormulario()));
        cursos.getSelectionModel().selectFirst();
        atualizar();
        novo();
        return conteudo;
    }

    public void atualizar() {
        ArrayList<LinhaPeriodo> linhas = new ArrayList<>();
        if (cursos.getValue() != null) {
            for (Periodo periodo : cursos.getValue().getPeriodos()) {
                linhas.add(new LinhaPeriodo(periodo));
            }
        }
        periodos.setItens(linhas);
        if (modo != null && emEdicao != null && (cursos.getValue() == null
                || !cursos.getValue().getPeriodos().contains(emEdicao))) {
            novo();
        }
    }

    public void salvar() {
        try {
            int numeroValidado = validador.inteiro(numero.getText(), "Numero do periodo");
            int anoValidado = validador.inteiro(ano.getText(), "Ano");
            int semestreValidado = validador.inteiro(semestre.getValue(), "Semestre");
            if (emEdicao == null) {
                getSistema().getEstrutura().criarPeriodoLetivo(getUsuarioLogado(), cursos.getValue(), numeroValidado,
                        nome.getText(), anoValidado, semestreValidado, dataInicio.getText(), dataFim.getText(),
                        ativo.isSelected());
                mostrarSucesso("Periodo cadastrado.");
            } else {
                getSistema().getEstrutura().atualizarPeriodo(getUsuarioLogado(), cursos.getValue(), emEdicao,
                        numeroValidado, nome.getText(), anoValidado, semestreValidado, dataInicio.getText(),
                        dataFim.getText(), ativo.isSelected());
                mostrarSucesso("Periodo alterado.");
            }
            atualizar();
            novo();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void editarSelecionado() {
        LinhaPeriodo linha = periodos.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um periodo na tabela.");
            return;
        }
        Periodo periodo = linha.getPeriodo();
        emEdicao = periodo;
        modo.setText("Editando o " + periodo.getNumero() + "o periodo.");
        numero.setText(String.valueOf(periodo.getNumero()));
        nome.setText(periodo.getNome());
        ano.setText("");
        semestre.setValue(null);
        if (periodo.getAno() > 0) {
            ano.setText(String.valueOf(periodo.getAno()));
            semestre.setValue(String.valueOf(periodo.getSemestre()));
        }
        dataInicio.setText(Formato.data(periodo.getDataInicio()));
        dataFim.setText(Formato.data(periodo.getDataFim()));
        ativo.setSelected(periodo.isAtivo());
    }

    public void novo() {
        emEdicao = null;
        modo.setText("Novo periodo do curso escolhido.");
        numero.setText("");
        nome.setText("");
        ano.setText("");
        semestre.setValue(null);
        dataInicio.setText("");
        dataFim.setText("");
        ativo.setSelected(true);
    }

    public void pedirParaRemover() {
        LinhaPeriodo linha = periodos.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um periodo na tabela.");
            return;
        }
        pedirConfirmacao("Remover o " + linha.getNumero() + "o periodo (" + linha.getNome() + ")?",
                new AcaoConfirmarRemoverPeriodo(this));
    }

    public void remover() {
        try {
            Periodo periodo = periodos.getSelecionado().getPeriodo();
            getSistema().getEstrutura().removerPeriodo(getUsuarioLogado(), cursos.getValue(), periodo);
            if (periodo == emEdicao) {
                novo();
            }
            atualizar();
            mostrarSucesso("Periodo removido.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private VBox montarFormulario() {
        modo = new Label();
        modo.getStyleClass().add("texto-secundario");
        numero = new TextField();
        nome = new TextField();
        ano = new TextField();
        semestre = new ComboBox<>();
        semestre.getItems().addAll("1", "2");
        dataInicio = new TextField();
        dataInicio.setPromptText("Data (dd/mm/aaaa)");
        dataFim = new TextField();
        dataFim.setPromptText("Data (dd/mm/aaaa)");
        ativo = new CheckBox("Periodo ativo");
        Button limpar = new Button("Novo periodo");
        limpar.setOnAction(new AcaoNovoPeriodo(this));
        Button salvar = new Button("Salvar");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarPeriodo(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Numero no curso", numero);
        formulario.adicionarCampo("Nome", nome);
        formulario.adicionarCampo("Ano", ano);
        formulario.adicionarCampo("Semestre", semestre);
        formulario.adicionarCampo("Inicio", dataInicio);
        formulario.adicionarCampo("Termino", dataFim);
        formulario.adicionarCampo("Situacao", ativo);
        formulario.adicionarBotoes(limpar, salvar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(modo, formulario);
        return caixa;
    }
}
