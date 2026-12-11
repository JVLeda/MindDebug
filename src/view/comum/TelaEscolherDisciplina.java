package view.comum;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;
import model.Curso;
import model.Materia;
import model.Periodo;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaEscolherDisciplina extends TelaBase {
    private ComboBox<Curso> cursos;
    private ComboBox<Periodo> periodos;
    private ListView<Materia> materias;

    public TelaEscolherDisciplina(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Abrir disciplina";
    }

    @Override
    protected Node montarConteudo() {
        cursos = new ComboBox<>();
        cursos.getItems().setAll(getSistema().getEstrutura().listarCursosVisiveis(getUsuarioLogado()));
        cursos.setOnAction(new AcaoEscolherCurso(this));
        periodos = new ComboBox<>();
        periodos.setOnAction(new AcaoEscolherPeriodo(this));
        materias = new ListView<>();
        materias.setPrefHeight(280);

        Button abrir = new Button("Abrir disciplina");
        abrir.getStyleClass().add("botao-principal");
        abrir.setOnAction(new AcaoAbrirDisciplina(this));

        Formulario filtros = new Formulario();
        filtros.adicionarCampo("Curso", cursos);
        filtros.adicionarCampo("Periodo", periodos);

        VBox conteudo = new VBox(12);
        conteudo.getChildren().addAll(filtros, materias, abrir);
        cursos.getSelectionModel().selectFirst();
        atualizarPeriodos();
        return cartao("Escolha a disciplina", conteudo);
    }

    public void atualizarPeriodos() {
        periodos.getItems().clear();
        if (cursos.getValue() != null) {
            periodos.getItems().setAll(cursos.getValue().getPeriodos());
        }
        periodos.getSelectionModel().selectFirst();
        atualizarMaterias();
    }

    public void atualizarMaterias() {
        materias.getItems().clear();
        if (periodos.getValue() != null) {
            materias.getItems().setAll(periodos.getValue().getMaterias());
        }
    }

    public void abrirDisciplina() {
        Materia materia = materias.getSelectionModel().getSelectedItem();
        if (materia == null) {
            mostrarErro("Escolha uma disciplina na lista.");
            return;
        }
        try {
            getSistema().getMatriculas().entrarNaMateria(getUsuarioLogado(), materia);
            janela.abrirMateria(materia);
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }
}
