package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Curso;
import model.Materia;
import model.Periodo;
import model.Usuario;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaEnturmacao extends TelaBase {
    private ComboBox<Curso> cursos;
    private ComboBox<Periodo> periodos;
    private ComboBox<Materia> disciplinas;
    private Label professor;
    private TabelaSimples<LinhaUsuario> integrantes;
    private ComboBox<Usuario> enturmaveis;

    public TelaEnturmacao(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Enturmacao";
    }

    @Override
    protected Node montarConteudo() {
        cursos = new ComboBox<>();
        cursos.getItems().setAll(getSistema().getEstrutura().listarCursos());
        cursos.setOnAction(new AcaoEscolherCursoDaTurma(this));
        periodos = new ComboBox<>();
        periodos.setOnAction(new AcaoEscolherPeriodoDaTurma(this));
        disciplinas = new ComboBox<>();
        disciplinas.setOnAction(new AcaoEscolherDisciplinaDaTurma(this));
        Formulario filtros = new Formulario();
        filtros.adicionarCampo("Curso", cursos);
        filtros.adicionarCampo("Periodo", periodos);
        filtros.adicionarCampo("Disciplina", disciplinas);

        professor = new Label();
        professor.getStyleClass().add("texto-secundario");
        integrantes = new TabelaSimples<>();
        integrantes.adicionarColuna("Nome", "nome");
        integrantes.adicionarColuna("Login", "login");
        integrantes.adicionarColuna("Perfil", "perfil");
        integrantes.adicionarColuna("Situacao", "situacao");
        Button retirar = new Button("Retirar da turma");
        retirar.setOnAction(new AcaoRetirarDaTurma(this));
        VBox turma = new VBox(10);
        turma.getChildren().addAll(filtros, professor, integrantes, retirar);

        enturmaveis = new ComboBox<>();
        enturmaveis.getItems().setAll(getSistema().getEnturmacao().listarEnturmaveis());
        enturmaveis.setPromptText("Aluno ou monitor");
        Button adicionar = new Button("Adicionar a turma");
        adicionar.getStyleClass().add("botao-principal");
        adicionar.setOnAction(new AcaoEnturmar(this));
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Usuario", enturmaveis);
        formulario.adicionarBotoes(adicionar);

        HBox conteudo = ladoALado(cartao("Integrantes da turma", turma), cartao("Adicionar integrante", formulario));
        cursos.getSelectionModel().selectFirst();
        atualizarPeriodos();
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
        disciplinas.getItems().clear();
        if (periodos.getValue() != null) {
            disciplinas.getItems().setAll(periodos.getValue().getMaterias());
        }
        disciplinas.getSelectionModel().selectFirst();
        atualizarIntegrantes();
    }

    public void atualizarIntegrantes() {
        Materia materia = disciplinas.getValue();
        ArrayList<LinhaUsuario> linhas = new ArrayList<>();
        for (Usuario usuario : getSistema().getEnturmacao().listarIntegrantes(materia)) {
            linhas.add(new LinhaUsuario(usuario));
        }
        integrantes.setItens(linhas);
        if (materia == null) {
            professor.setText("Escolha uma disciplina.");
        } else if (materia.getProfessor() == null) {
            professor.setText("Professor responsavel: nenhum (defina na Gestao de disciplinas).");
        } else {
            professor.setText("Professor responsavel: " + materia.getProfessor().getNome());
        }
    }

    public void enturmar() {
        try {
            Usuario usuario = enturmaveis.getValue();
            getSistema().getEnturmacao().enturmar(getUsuarioLogado(), disciplinas.getValue(), usuario);
            atualizarIntegrantes();
            mostrarSucesso(usuario.getNome() + " agora faz parte da turma de " + disciplinas.getValue().getNome() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRetirar() {
        LinhaUsuario linha = integrantes.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um integrante na tabela.");
            return;
        }
        pedirConfirmacao("Retirar " + linha.getNome() + " da turma de " + disciplinas.getValue().getNome() + "?",
                new AcaoConfirmarRetirarDaTurma(this));
    }

    public void retirar() {
        try {
            Usuario usuario = integrantes.getSelecionado().getUsuario();
            getSistema().getEnturmacao().desenturmar(getUsuarioLogado(), disciplinas.getValue(), usuario);
            atualizarIntegrantes();
            mostrarSucesso(usuario.getNome() + " saiu da turma.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }
}
