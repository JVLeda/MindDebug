package view.aluno;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Aula;
import view.Formulario;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaFeedback extends TelaBase {
    private ComboBox<Aula> aulas;
    private Slider nota;
    private Label notaEscolhida;
    private TextField comentario;

    public TelaFeedback(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Feedback das aulas";
    }

    @Override
    protected Node montarConteudo() {
        aulas = new ComboBox<>();
        aulas.getItems().setAll(getMateriaAberta().getAulas());
        aulas.getSelectionModel().selectFirst();

        nota = new Slider(0, 10, 5);
        nota.setMajorTickUnit(1);
        nota.setMinorTickCount(0);
        nota.setSnapToTicks(true);
        nota.setShowTickMarks(true);
        nota.setShowTickLabels(true);
        nota.setPrefWidth(420);
        nota.setOnMouseReleased(new AcaoMostrarNotaEscolhida(this));
        nota.setOnKeyReleased(new AcaoMostrarNotaEscolhida(this));
        notaEscolhida = new Label();
        notaEscolhida.getStyleClass().add("titulo-cartao");
        Label escala = new Label("0 = nao entendi nada, 10 = entendi tudo");
        escala.getStyleClass().add("texto-secundario");
        VBox escolhaDaNota = new VBox(6);
        escolhaDaNota.getChildren().addAll(nota, notaEscolhida, escala);
        mostrarNotaEscolhida();

        comentario = new TextField();
        comentario.setPromptText("Opcional");

        Button situacao = new Button("Ver media da turma");
        situacao.setOnAction(new AcaoVerMediaDaTurma(this));
        Button registrar = new Button("Registrar feedback");
        registrar.getStyleClass().add("botao-principal");
        registrar.setOnAction(new AcaoRegistrarFeedback(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Aula", aulas);
        formulario.adicionarCampo("Quanto voce entendeu", escolhaDaNota);
        formulario.adicionarCampo("Comentario", comentario);
        formulario.adicionarBotoes(situacao, registrar);
        return cartao("Como foi a aula?", formulario);
    }

    public void registrar() {
        try {
            // O controle encaixa nos inteiros de 0 a 10 (setSnapToTicks), entao o valor ja e inteiro.
            int valor = (int) nota.getValue();
            getSistema().getFeedbacks().registrarFeedback(getUsuarioLogado(), aulas.getValue(), valor, comentario.getText());
            comentario.setText("");
            mostrarSucesso("Feedback registrado: nota " + valor + " para \"" + aulas.getValue().getTitulo() + "\".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void mostrarNotaEscolhida() {
        notaEscolhida.setText("Nota escolhida: " + (int) nota.getValue());
    }

    public void mostrarMediaDaTurma() {
        Aula aula = aulas.getValue();
        if (aula == null) {
            mostrarErro("Escolha uma aula.");
            return;
        }
        if (aula.getFeedbacks().isEmpty()) {
            mostrarAviso("A aula \"" + aula.getTitulo() + "\" ainda nao tem feedback.");
            return;
        }
        mostrarAviso("Media da turma em \"" + aula.getTitulo() + "\": " + String.format("%.1f", aula.calcularMedia())
                + " (" + aula.getStatus() + ").");
    }
}
