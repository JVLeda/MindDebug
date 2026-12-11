package view.professor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.DiaSemana;
import model.HorarioMonitor;
import model.Monitor;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaHorariosDosMonitores extends TelaBase {
    private TabelaSimples<LinhaHorario> horarios;
    private ComboBox<Monitor> monitor;
    private ComboBox<DiaSemana> dia;
    private TextField inicio;
    private TextField fim;

    public TelaHorariosDosMonitores(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Horarios dos monitores";
    }

    @Override
    protected Node montarConteudo() {
        horarios = new TabelaSimples<>();
        horarios.adicionarColuna("Monitor", "monitor");
        horarios.adicionarColuna("Dia", "dia");
        horarios.adicionarColuna("Inicio", "inicio");
        horarios.adicionarColuna("Termino", "termino");
        Button remover = new Button("Remover horario");
        remover.setOnAction(new AcaoRemoverHorario(this));
        VBox lista = new VBox(10);
        lista.getChildren().addAll(horarios, remover);

        monitor = new ComboBox<>();
        monitor.getItems().setAll(getMateriaAberta().getMonitores());
        monitor.getSelectionModel().selectFirst();
        dia = new ComboBox<>();
        dia.getItems().addAll(DiaSemana.values());
        dia.getSelectionModel().selectFirst();
        inicio = new TextField();
        inicio.setPromptText("HH:mm");
        fim = new TextField();
        fim.setPromptText("HH:mm");
        Button designar = new Button("Designar horario");
        designar.getStyleClass().add("botao-principal");
        designar.setOnAction(new AcaoDesignarHorario(this));
        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Monitor", monitor);
        formulario.adicionarCampo("Dia", dia);
        formulario.adicionarCampo("Inicio", inicio);
        formulario.adicionarCampo("Termino", fim);
        formulario.adicionarBotoes(designar);

        HBox conteudo = ladoALado(cartao("Horarios na disciplina", lista), cartao("Novo horario", formulario));
        atualizar();
        return conteudo;
    }

    public void designar() {
        try {
            getSistema().getHorarios().designar(getUsuarioLogado(), getMateriaAberta(), monitor.getValue(), dia.getValue(),
                    inicio.getText(), fim.getText());
            inicio.setText("");
            fim.setText("");
            atualizar();
            mostrarSucesso("Horario designado para " + monitor.getValue().getNome() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void pedirParaRemover() {
        LinhaHorario linha = horarios.getSelecionado();
        if (linha == null) {
            mostrarErro("Escolha um horario na tabela.");
            return;
        }
        pedirConfirmacao("Remover o horario de " + linha.getMonitor() + " (" + linha.getDia() + ", " + linha.getInicio()
                + " as " + linha.getTermino() + ")?", new AcaoConfirmarRemoverHorario(this));
    }

    public void remover() {
        try {
            HorarioMonitor horario = horarios.getSelecionado().getHorario();
            getSistema().getHorarios().remover(getUsuarioLogado(), getMateriaAberta(), horario);
            atualizar();
            mostrarSucesso("Horario removido.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private void atualizar() {
        ArrayList<LinhaHorario> linhas = new ArrayList<>();
        for (Monitor monitorDaMateria : getMateriaAberta().getMonitores()) {
            for (HorarioMonitor horario : monitorDaMateria.getHorariosDa(getMateriaAberta())) {
                linhas.add(new LinhaHorario(monitorDaMateria, horario));
            }
        }
        horarios.setItens(linhas);
    }
}
