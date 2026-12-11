package view;

import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class TabelaSimples<T> extends TableView<T> {

    public TabelaSimples() {
        setColumnResizePolicy(CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
        setPrefHeight(260);
        setPlaceholder(new Label("Nenhum registro."));
    }

    // PropertyValueFactory acessa os getters pelo nome da propriedade informado na coluna.
    public void adicionarColuna(String titulo, String propriedade) {
        criarColuna(titulo, propriedade);
    }

    public void adicionarColuna(String titulo, String propriedade, double larguraPreferida) {
        TableColumn<T, Object> coluna = criarColuna(titulo, propriedade);
        coluna.setPrefWidth(larguraPreferida);
    }

    // Coluna com o nome do status colorido (Critico, Regular, Satisfatorio, Sem dados).
    public void adicionarColunaDeSituacao(String titulo, String propriedade) {
        criarColuna(titulo, propriedade).setCellFactory(new FabricaCelulaSituacao<T>());
    }

    private TableColumn<T, Object> criarColuna(String titulo, String propriedade) {
        TableColumn<T, Object> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(new PropertyValueFactory<T, Object>(propriedade));
        coluna.setSortable(false);
        // Largura minima para o titulo caber: uma coluna de texto longo nao espreme as outras ate sumirem.
        int largura = titulo.length() * 8;
        if (largura < 50) {
            largura = 50;
        }
        coluna.setMinWidth(largura);
        getColumns().add(coluna);
        return coluna;
    }

    public void setItens(List<T> itens) {
        getItems().setAll(itens);
    }

    public T getSelecionado() {
        return getSelectionModel().getSelectedItem();
    }

    public double getLarguraDaColuna(int indice) {
        return getColumns().get(indice).getWidth();
    }

    public double getSomaDasLargurasDasColunas() {
        double soma = 0;
        for (int i = 0; i < getColumns().size(); i++) {
            soma += getColumns().get(i).getWidth();
        }
        return soma;
    }
}
