package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Curso;
import model.Materia;
import model.Periodo;
import model.Professor;
import util.Validador;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

public class TelaGestaoDisciplinas extends TelaBase {
    private Validador validador = new Validador();
    private ComboBox<Curso> cursos;
    private ComboBox<Periodo> periodos;
    private TabelaSimples<Materia> disciplinas;
    private Materia emEdicao;
    private Label modo;
    private TextField nome;
    private TextField codigo;
    private TextField cargaHoraria;
    private ComboBox<Professor> professores;
    private Button botaoEditar;
    private Button botaoDesignar;
    private Button botaoRetirarProfessor;
    private Button botaoRemover;
    private Button botaoSalvar;

    public TelaGestaoDisciplinas(JanelaPrincipal janela) {
        super(janela);
    }

    public ComboBox<Curso> getComboCursos() {
        return cursos;
    }

    public ComboBox<Periodo> getComboPeriodos() {
        return periodos;
    }

    public TabelaSimples<Materia> getTabelaDisciplinas() {
        return disciplinas;
    }

    public ComboBox<Professor> getCampoProfessores() {
        return professores;
    }

    public String getTextoModo() {
        return modo.getText();
    }

    public Button getBotaoEditar() {
        return botaoEditar;
    }

    public Button getBotaoDesignar() {
        return botaoDesignar;
    }

    public Button getBotaoRetirarProfessor() {
        return botaoRetirarProfessor;
    }

    public Button getBotaoRemover() {
        return botaoRemover;
    }

    public Button getBotaoSalvar() {
        return botaoSalvar;
    }

    @Override
    public String getTitulo() {
        return "Gestao de disciplinas";
    }

    @Override
    protected Node montarConteudo() {
        cursos = new ComboBox<>();
        cursos.getItems().setAll(getSistema().getEstrutura().listarCursos());
        cursos.setOnAction(new AcaoFiltrarCursoDasDisciplinas(this));
        periodos = new ComboBox<>();
        periodos.setOnAction(new AcaoFiltrarPeriodoDasDisciplinas(this));
        Formulario filtros = new Formulario();
        filtros.adicionarCampo("Curso", cursos);
        filtros.adicionarCampo("Periodo", periodos);

        disciplinas = new TabelaSimples<>();
        disciplinas.adicionarColuna("Codigo", "codigo", 90);
        disciplinas.adicionarColuna("Disciplina", "nome", 190);
        disciplinas.adicionarColuna("Carga (h)", "cargaHoraria", 72);
        disciplinas.adicionarColuna("Professor", "professor", 175);
        botaoEditar = new Button("Editar selecionada");
        botaoEditar.setOnAction(new AcaoEditarDisciplina(this));
        botaoDesignar = new Button("Designar professor");
        botaoDesignar.setOnAction(new AcaoDesignarProfessor(this));
        botaoRetirarProfessor = new Button("Retirar professor");
        botaoRetirarProfessor.setOnAction(new AcaoRemoverProfessorDaDisciplina(this));
        botaoRemover = new Button("Remover");
        botaoRemover.setOnAction(new AcaoRemoverDisciplina(this));
        FlowPane acoes = new FlowPane(8, 8);
        acoes.getChildren().addAll(botaoEditar, botaoDesignar, botaoRetirarProfessor, botaoRemover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(filtros, disciplinas, acoes);

        VBox cartaoFormulario = cartao("Disciplina", montarFormulario());
        cartaoFormulario.setPrefWidth(342);
        HBox conteudo = ladoALado(cartao("Disciplinas do periodo", lista), cartaoFormulario);
        cursos.getSelectionModel().selectFirst();
        atualizarPeriodos();
        novo();
        return conteudo;
    }

    public void atualizarPeriodos() {
        periodos.getItems().clear();
        if (cursos.getValue() != null) {
            periodos.getItems().setAll(cursos.getValue().getPeriodos());
        }
        periodos.getSelectionModel().selectFirst();
        atualizarDisciplinas();
    }

    public void atualizarDisciplinas() {
        if (periodos.getValue() == null) {
            disciplinas.getItems().clear();
        } else {
            disciplinas.setItens(periodos.getValue().getMaterias());
        }
        disciplinas.refresh();
        if (modo != null && emEdicao != null && !disciplinas.getItems().contains(emEdicao)) {
            novo();
        }
    }

    public void salvar() {
        try {
            int carga = validador.inteiro(cargaHoraria.getText(), "Carga horaria");
            if (emEdicao == null) {
                Materia materia = getSistema().getEstrutura().criarMateria(getUsuarioLogado(), periodos.getValue(),
                        nome.getText(), codigo.getText(), carga, professores.getValue());
                mostrarSucesso("Disciplina " + materia.getNome() + " cadastrada.");
            } else {
                Professor escolhido = professores.getValue();
                boolean trocarProfessor = professorMudou(emEdicao.getProfessor(), escolhido);
                getSistema().getEstrutura().atualizarMateria(getUsuarioLogado(), periodos.getValue(), emEdicao,
                        nome.getText(), codigo.getText(), carga);
                if (trocarProfessor) {
                    getSistema().getEstrutura().designarProfessorNaMateria(getUsuarioLogado(), emEdicao, escolhido);
                }
                mostrarSucesso("Disciplina " + emEdicao.getNome() + " alterada.");
            }
            atualizarDisciplinas();
            novo();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void editarSelecionada() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        emEdicao = materia;
        modo.setText("Editando " + materia.getNome() + ". Altere os dados ou escolha outro professor e salve.");
        nome.setText(materia.getNome());
        codigo.setText(materia.getCodigo());
        cargaHoraria.setText("");
        if (materia.getCargaHoraria() > 0) {
            cargaHoraria.setText(String.valueOf(materia.getCargaHoraria()));
        }
        professores.setValue(materia.getProfessor());
    }

    public void novo() {
        emEdicao = null;
        modo.setText("Nova disciplina no periodo escolhido.");
        nome.setText("");
        codigo.setText("");
        cargaHoraria.setText("");
        professores.setDisable(false);
        professores.getSelectionModel().selectFirst();
    }

    public void designarProfessor() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        try {
            getSistema().getEstrutura().designarProfessorNaMateria(getUsuarioLogado(), materia, professores.getValue());
            atualizarDisciplinas();
            mostrarSucesso(professores.getValue().getNome() + " agora e o professor de " + materia.getNome() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void removerProfessor() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        try {
            getSistema().getEstrutura().removerProfessorDaMateria(getUsuarioLogado(), materia);
            if (emEdicao == materia) {
                professores.setValue(null);
            }
            atualizarDisciplinas();
            mostrarSucesso("A disciplina " + materia.getNome() + " ficou sem professor.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        Materia materia = disciplinaSelecionada();
        if (materia == null) {
            return;
        }
        pedirConfirmacao("Remover a disciplina " + materia.getNome() + "?", new AcaoConfirmarRemoverDisciplina(this));
    }

    public void remover() {
        try {
            Materia materia = disciplinas.getSelecionado();
            getSistema().getEstrutura().removerMateria(getUsuarioLogado(), periodos.getValue(), materia);
            atualizarDisciplinas();
            mostrarSucesso("Disciplina " + materia.getNome() + " removida.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private VBox montarFormulario() {
        modo = new Label();
        modo.getStyleClass().add("texto-secundario");
        modo.setWrapText(true);
        modo.setMaxWidth(290);
        nome = new TextField();
        codigo = new TextField();
        cargaHoraria = new TextField();
        professores = new ComboBox<>();
        professores.getItems().setAll(getSistema().getUsuarios().listarProfessores());
        professores.setPrefWidth(185);
        professores.setMaxWidth(Double.MAX_VALUE);
        Button limpar = new Button("Nova disciplina");
        limpar.setOnAction(new AcaoNovaDisciplina(this));
        botaoSalvar = new Button("Salvar");
        botaoSalvar.getStyleClass().add("botao-principal");
        botaoSalvar.setOnAction(new AcaoSalvarDisciplina(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome", nome);
        formulario.adicionarCampo("Codigo", codigo);
        formulario.adicionarCampo("Carga horaria", cargaHoraria);
        formulario.adicionarCampo("Professor", professores);
        formulario.adicionarBotoes(limpar, botaoSalvar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(modo, formulario);
        return caixa;
    }

    private boolean professorMudou(Professor atual, Professor escolhido) {
        if (escolhido == null) {
            return false;
        }
        if (atual == null) {
            return true;
        }
        return !atual.ehOMesmoUsuario(escolhido);
    }

    private Materia disciplinaSelecionada() {
        Materia materia = disciplinas.getSelecionado();
        if (materia == null) {
            mostrarErro("Escolha uma disciplina na tabela.");
        }
        return materia;
    }
}
