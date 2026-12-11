package view.aluno;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import model.Aula;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

import java.util.ArrayList;

public class TelaMinhasAulas extends TelaBase {

    public TelaMinhasAulas(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Minhas aulas";
    }

    @Override
    protected Node montarConteudo() {
        TabelaSimples<LinhaMinhaAula> tabela = new TabelaSimples<>();
        tabela.adicionarColuna("Aula", "aula");
        tabela.adicionarColuna("Data", "data");
        tabela.adicionarColuna("Conteudo", "conteudo");
        tabela.adicionarColuna("Minha nota", "minhaNota");
        tabela.adicionarColuna("Media da turma", "mediaDaTurma");
        tabela.adicionarColuna("Situacao", "status");
        ArrayList<LinhaMinhaAula> linhas = new ArrayList<>();
        for (Aula aula : getMateriaAberta().getAulas()) {
            linhas.add(new LinhaMinhaAula(aula, getUsuarioLogado()));
        }
        tabela.setItens(linhas);

        Label explicacao = new Label("Para dar ou trocar a sua nota de uma aula, use Feedback das aulas.");
        explicacao.getStyleClass().add("texto-secundario");
        VBox conteudo = new VBox(10);
        conteudo.getChildren().addAll(explicacao, tabela);
        return cartao("Aulas da disciplina", conteudo);
    }
}
