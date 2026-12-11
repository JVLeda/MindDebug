package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Aula;
import model.Estudante;
import model.GrupoEstudo;
import model.Monitor;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaGruposEstudo extends TelaBase {
    private ListView<GrupoEstudo> grupos;
    private ListView<Estudante> alunosDaMateria;
    private ListView<Estudante> alunosDoGrupo;
    private ListView<Monitor> monitoresDaMateria;
    private ListView<Monitor> monitoresDoGrupo;
    private TextField nome;
    private ComboBox<Aula> aula;
    private ComboBox<Monitor> monitor;

    public TelaGruposEstudo(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Grupos de estudo";
    }

    @Override
    protected Node montarConteudo() {
        grupos = new ListView<>();
        grupos.setPrefSize(320, 240);
        grupos.setOnMouseClicked(new AcaoSelecionarGrupo(this));
        Button excluir = new Button("Remover grupo");
        excluir.setOnAction(new AcaoExcluirGrupo(this));
        VBox listaDeGrupos = new VBox(10);
        listaDeGrupos.getChildren().addAll(grupos, excluir);

        HBox topo = ladoALado(cartao("Grupos", listaDeGrupos), cartao("Novo grupo", montarFormulario()));

        VBox conteudo = new VBox(16);
        conteudo.getChildren().addAll(topo, cartao("Integrantes do grupo selecionado", montarIntegrantes()));
        atualizarGrupos();
        return conteudo;
    }

    public void criar() {
        try {
            GrupoEstudo grupo = getSistema().getGrupos().criarGrupoEstudo(getUsuarioLogado(), getMateriaAberta(),
                    nome.getText(), aula.getValue(), monitor.getValue());
            nome.setText("");
            aula.setValue(null);
            monitor.setValue(null);
            atualizarGrupos();
            grupos.getSelectionModel().select(grupo);
            atualizarIntegrantes();
            mostrarSucesso("Grupo criado. Agora adicione os alunos.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void adicionarAluno() {
        try {
            getSistema().getGrupos().adicionarAlunoAoGrupo(getUsuarioLogado(), getMateriaAberta(), grupoSelecionado(),
                    alunosDaMateria.getSelectionModel().getSelectedItem());
            atualizarIntegrantes();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void removerAluno() {
        try {
            getSistema().getGrupos().removerAlunoDoGrupo(getUsuarioLogado(), getMateriaAberta(), grupoSelecionado(),
                    alunosDoGrupo.getSelectionModel().getSelectedItem());
            atualizarIntegrantes();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void adicionarMonitor() {
        try {
            getSistema().getGrupos().adicionarMonitorAoGrupo(getUsuarioLogado(), getMateriaAberta(), grupoSelecionado(),
                    monitoresDaMateria.getSelectionModel().getSelectedItem());
            atualizarIntegrantes();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void removerMonitor() {
        try {
            getSistema().getGrupos().removerMonitorDoGrupo(getUsuarioLogado(), getMateriaAberta(), grupoSelecionado(),
                    monitoresDoGrupo.getSelectionModel().getSelectedItem());
            atualizarIntegrantes();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaExcluir() {
        GrupoEstudo grupo = grupoSelecionado();
        if (grupo == null) {
            mostrarErro("Escolha um grupo na lista.");
            return;
        }
        pedirConfirmacao("Remover o grupo " + grupo.getNome() + "?", new AcaoConfirmarExcluirGrupo(this));
    }

    public void excluir() {
        try {
            getSistema().getGrupos().removerGrupoEstudo(getUsuarioLogado(), getMateriaAberta(), grupoSelecionado());
            atualizarGrupos();
            atualizarIntegrantes();
            mostrarSucesso("Grupo removido.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void atualizarIntegrantes() {
        GrupoEstudo grupo = grupoSelecionado();
        if (grupo == null) {
            alunosDoGrupo.getItems().clear();
            monitoresDoGrupo.getItems().clear();
            return;
        }
        alunosDoGrupo.getItems().setAll(grupo.getEstudantes());
        monitoresDoGrupo.getItems().setAll(grupo.getMonitores());
        grupos.refresh();
    }

    private Formulario montarFormulario() {
        nome = new TextField();
        aula = new ComboBox<>();
        aula.getItems().setAll(getMateriaAberta().getAulas());
        aula.setPromptText("Opcional");
        monitor = new ComboBox<>();
        monitor.getItems().setAll(getMateriaAberta().getMonitores());
        monitor.setPromptText("Opcional");
        Button criar = new Button("Criar grupo");
        criar.getStyleClass().add("botao-principal");
        criar.setOnAction(new AcaoCriarGrupo(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome ou trabalho", nome);
        formulario.adicionarCampo("Aula", aula);
        formulario.adicionarCampo("Monitor", monitor);
        formulario.adicionarBotoes(criar);
        return formulario;
    }

    private GridPane montarIntegrantes() {
        alunosDaMateria = lista();
        alunosDoGrupo = lista();
        monitoresDaMateria = lista();
        monitoresDoGrupo = lista();
        alunosDaMateria.getItems().setAll(getMateriaAberta().getEstudantes());
        monitoresDaMateria.getItems().setAll(getMateriaAberta().getMonitores());

        Button adicionarAluno = new Button("Adicionar aluno >");
        adicionarAluno.setOnAction(new AcaoAdicionarAlunoAoGrupo(this));
        Button removerAluno = new Button("< Retirar aluno");
        removerAluno.setOnAction(new AcaoRemoverAlunoDoGrupo(this));
        Button adicionarMonitor = new Button("Adicionar monitor >");
        adicionarMonitor.setOnAction(new AcaoAdicionarMonitorAoGrupo(this));
        Button removerMonitor = new Button("< Retirar monitor");
        removerMonitor.setOnAction(new AcaoRemoverMonitorDoGrupo(this));

        VBox botoesAlunos = new VBox(8);
        botoesAlunos.getChildren().addAll(adicionarAluno, removerAluno);
        VBox botoesMonitores = new VBox(8);
        botoesMonitores.getChildren().addAll(adicionarMonitor, removerMonitor);

        GridPane grade = new GridPane();
        grade.setHgap(12);
        grade.setVgap(6);
        grade.add(rotulo("Alunos da disciplina"), 0, 0);
        grade.add(rotulo("Alunos do grupo"), 2, 0);
        grade.add(alunosDaMateria, 0, 1);
        grade.add(botoesAlunos, 1, 1);
        grade.add(alunosDoGrupo, 2, 1);
        grade.add(rotulo("Monitores da disciplina"), 0, 2);
        grade.add(rotulo("Monitores do grupo"), 2, 2);
        grade.add(monitoresDaMateria, 0, 3);
        grade.add(botoesMonitores, 1, 3);
        grade.add(monitoresDoGrupo, 2, 3);
        return grade;
    }

    private <T> ListView<T> lista() {
        ListView<T> lista = new ListView<>();
        lista.setPrefSize(280, 150);
        return lista;
    }

    private Label rotulo(String texto) {
        Label rotulo = new Label(texto);
        rotulo.getStyleClass().add("rotulo");
        return rotulo;
    }

    private void atualizarGrupos() {
        grupos.getItems().setAll(getMateriaAberta().getGrupos());
    }

    private GrupoEstudo grupoSelecionado() {
        return grupos.getSelectionModel().getSelectedItem();
    }
}
