package view;

import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;

public class TabelaComBusca<T> extends VBox {
    private TextField campoBusca;
    private Button botaoBuscar;
    private Button botaoLimpar;
    private TabelaSimples<T> tabela;
    private ArrayList<T> todos = new ArrayList<>();

    public TabelaComBusca(String dica) {
        super(8);
        campoBusca = new TextField();
        campoBusca.setPromptText(dica);
        campoBusca.setOnAction(new AcaoBuscarNaTabela(this));

        botaoBuscar = new Button("Buscar");
        botaoBuscar.setOnAction(new AcaoBuscarNaTabela(this));
        botaoLimpar = new Button("Limpar busca");
        botaoLimpar.setOnAction(new AcaoLimparBusca(this));

        HBox barra = new HBox(8);
        barra.getChildren().addAll(campoBusca, botaoBuscar, botaoLimpar);
        HBox.setHgrow(campoBusca, Priority.ALWAYS);

        tabela = new TabelaSimples<>();
        getChildren().addAll(barra, tabela);
    }

    public void adicionarColuna(String titulo, String propriedade) {
        tabela.adicionarColuna(titulo, propriedade);
    }

    public void adicionarColuna(String titulo, String propriedade, double larguraPreferida) {
        tabela.adicionarColuna(titulo, propriedade, larguraPreferida);
    }

    public void setItens(List<T> itens) {
        todos = new ArrayList<>(itens);
        filtrar();
    }

    public void filtrar() {
        String busca = campoBusca.getText().trim().toLowerCase();
        ArrayList<T> encontrados = new ArrayList<>();
        for (T item : todos) {
            if (busca.isEmpty() || item.toString().toLowerCase().contains(busca)) {
                encontrados.add(item);
            }
        }
        tabela.setItens(encontrados);
    }

    public void limparBusca() {
        campoBusca.setText("");
        filtrar();
    }

    public T getSelecionado() {
        return tabela.getSelecionado();
    }

    public TextField getCampoBusca() {
        return campoBusca;
    }

    public Button getBotaoBuscar() {
        return botaoBuscar;
    }

    public Button getBotaoLimpar() {
        return botaoLimpar;
    }

    public TabelaSimples<T> getTabela() {
        return tabela;
    }

    public int getQuantidadeExibida() {
        return tabela.getItems().size();
    }
}
