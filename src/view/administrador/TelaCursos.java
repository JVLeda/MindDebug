package view.administrador;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.Curso;
import model.NivelCurso;
import util.Validador;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

public class TelaCursos extends TelaBase {
    private Validador validador = new Validador();
    private TabelaSimples<Curso> cursos;
    private Curso emEdicao;
    private Label modo;
    private TextField nome;
    private TextField sigla;
    private ComboBox<NivelCurso> nivel;
    private TextField area;
    private TextField cargaHoraria;
    private TextField coordenador;

    public TelaCursos(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Cursos";
    }

    @Override
    protected Node montarConteudo() {
        cursos = new TabelaSimples<>();
        cursos.adicionarColuna("Sigla", "sigla");
        cursos.adicionarColuna("Nome", "nome");
        cursos.adicionarColuna("Nivel", "nivel");
        cursos.adicionarColuna("Area", "area");
        cursos.adicionarColuna("Carga horaria", "cargaHoraria");
        cursos.adicionarColuna("Coordenador", "coordenador");
        Button editar = new Button("Editar selecionado");
        editar.setOnAction(new AcaoEditarCurso(this));
        Button remover = new Button("Remover");
        remover.setOnAction(new AcaoRemoverCurso(this));
        HBox acoes = new HBox(8);
        acoes.getChildren().addAll(editar, remover);
        VBox lista = new VBox(10);
        lista.getChildren().addAll(cursos, acoes);

        HBox conteudo = ladoALado(cartao("Cursos cadastrados", lista), cartao("Curso", montarFormulario()));
        atualizar();
        novo();
        return conteudo;
    }

    public void salvar() {
        try {
            int carga = validador.inteiro(cargaHoraria.getText(), "Carga horaria");
            if (emEdicao == null) {
                Curso curso = getSistema().getEstrutura().criarCurso(getUsuarioLogado(), nome.getText(), sigla.getText(),
                        nivel.getValue(), area.getText(), carga, coordenador.getText());
                mostrarSucesso("Curso " + curso.getSigla() + " cadastrado.");
            } else {
                getSistema().getEstrutura().atualizarCurso(getUsuarioLogado(), emEdicao, nome.getText(), sigla.getText(),
                        nivel.getValue(), area.getText(), carga, coordenador.getText());
                mostrarSucesso("Curso " + emEdicao.getSigla() + " alterado.");
            }
            atualizar();
            novo();
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void editarSelecionado() {
        Curso curso = cursos.getSelecionado();
        if (curso == null) {
            mostrarErro("Escolha um curso na tabela.");
            return;
        }
        emEdicao = curso;
        modo.setText("Editando o curso " + curso.getSigla() + ".");
        nome.setText(curso.getNome());
        sigla.setText(curso.getSigla());
        nivel.setValue(curso.getNivel());
        area.setText(curso.getArea());
        cargaHoraria.setText(String.valueOf(curso.getCargaHoraria()));
        coordenador.setText(curso.getCoordenador());
    }

    public void novo() {
        emEdicao = null;
        modo.setText("Novo curso.");
        nome.setText("");
        sigla.setText("");
        nivel.setValue(NivelCurso.GRADUACAO);
        area.setText("");
        cargaHoraria.setText("");
        coordenador.setText("");
    }

    public void pedirParaRemover() {
        Curso curso = cursos.getSelecionado();
        if (curso == null) {
            mostrarErro("Escolha um curso na tabela.");
            return;
        }
        pedirConfirmacao("Remover o curso " + curso + "? Os periodos vazios saem junto.", new AcaoConfirmarRemoverCurso(this));
    }

    public void remover() {
        try {
            Curso curso = cursos.getSelecionado();
            getSistema().getEstrutura().removerCurso(getUsuarioLogado(), curso);
            if (curso == emEdicao) {
                novo();
            }
            atualizar();
            mostrarSucesso("Curso " + curso.getSigla() + " removido.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private VBox montarFormulario() {
        modo = new Label();
        modo.getStyleClass().add("texto-secundario");
        nome = new TextField();
        sigla = new TextField();
        nivel = new ComboBox<>();
        nivel.getItems().addAll(NivelCurso.values());
        area = new TextField();
        cargaHoraria = new TextField();
        coordenador = new TextField();
        Button limpar = new Button("Novo curso");
        limpar.setOnAction(new AcaoNovoCurso(this));
        Button salvar = new Button("Salvar");
        salvar.getStyleClass().add("botao-principal");
        salvar.setOnAction(new AcaoSalvarCurso(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Nome", nome);
        formulario.adicionarCampo("Sigla", sigla);
        formulario.adicionarCampo("Nivel", nivel);
        formulario.adicionarCampo("Area do conhecimento", area);
        formulario.adicionarCampo("Carga horaria", cargaHoraria);
        formulario.adicionarCampo("Coordenador", coordenador);
        formulario.adicionarBotoes(limpar, salvar);

        VBox caixa = new VBox(10);
        caixa.getChildren().addAll(modo, formulario);
        return caixa;
    }

    private void atualizar() {
        cursos.setItens(getSistema().getEstrutura().listarCursos());
        cursos.refresh();
    }
}
