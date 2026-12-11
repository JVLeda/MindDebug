package view.monitor;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import model.HorarioMonitor;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaMeusHorarios extends TelaBase {

    public TelaMeusHorarios(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Meus horarios";
    }

    @Override
    protected Node montarConteudo() {
        TabelaSimples<LinhaMeuHorario> tabela = new TabelaSimples<>();
        tabela.adicionarColuna("Disciplina", "disciplina");
        tabela.adicionarColuna("Dia", "dia");
        tabela.adicionarColuna("Inicio", "inicio");
        tabela.adicionarColuna("Termino", "termino");
        ArrayList<LinhaMeuHorario> linhas = new ArrayList<>();
        for (HorarioMonitor horario : getSistema().getHorarios().listarMeusHorarios(getUsuarioLogado())) {
            linhas.add(new LinhaMeuHorario(horario));
        }
        tabela.setItens(linhas);

        Label explicacao = new Label("Os horarios sao designados pelo professor de cada disciplina.");
        explicacao.getStyleClass().add("texto-secundario");
        VBox conteudo = new VBox(10);
        conteudo.getChildren().addAll(explicacao, tabela);
        return cartao("Horarios da semana", conteudo);
    }
}
