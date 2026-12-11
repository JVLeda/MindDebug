package view.monitor;

import excecao.MindDebugException;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import model.Aula;
import model.Monitor;
import model.PedidoMonitoria;
import view.Formulario;
import view.JanelaPrincipal;
import view.TabelaSimples;
import view.TelaBase;

public class TelaMonitoria extends TelaBase {
    private TabelaSimples<PedidoMonitoria> pedidos;
    private ComboBox<Aula> aula;
    private ComboBox<Monitor> monitorDoPedido;
    private TextField duvida;
    private TextField data;
    private TextField horario;
    private ComboBox<Monitor> monitorDoAtendimento;

    public TelaMonitoria(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Monitoria";
    }

    @Override
    protected Node montarConteudo() {
        pedidos = new TabelaSimples<>();
        pedidos.adicionarColuna("Aluno", "estudante");
        pedidos.adicionarColuna("Aula", "aula");
        pedidos.adicionarColuna("Monitor", "monitor");
        pedidos.adicionarColuna("Duvida", "duvida");
        pedidos.adicionarColuna("Data", "data");
        pedidos.adicionarColuna("Horario", "horario");
        pedidos.adicionarColuna("Situacao", "status");

        VBox lista = new VBox(10);
        lista.getChildren().add(pedidos);
        if (getUsuarioLogado().podeAtenderMonitoria()) {
            lista.getChildren().add(montarAtendimento());
        }

        VBox pedidosDaDisciplina = cartao("Pedidos da disciplina", lista);
        Node conteudo = pedidosDaDisciplina;
        if (getUsuarioLogado().podeSolicitarMonitoria()) {
            conteudo = ladoALado(pedidosDaDisciplina, cartao("Pedir monitoria", montarPedido()));
        }
        atualizar();
        return conteudo;
    }

    public void solicitar() {
        try {
            PedidoMonitoria pedido = getSistema().getSolicitacoes().solicitarMonitoria(getUsuarioLogado(),
                    getMateriaAberta(), aula.getValue(), monitorDoPedido.getValue(), duvida.getText(),
                    data.getText(), horario.getText());
            duvida.setText("");
            atualizar();
            mostrarSucesso("Pedido enviado. Situacao: " + pedido.getStatus() + ".");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void aceitar() {
        PedidoMonitoria pedido = pedidos.getSelecionado();
        if (pedido == null) {
            mostrarErro("Escolha um pedido na tabela.");
            return;
        }
        try {
            getSistema().getSolicitacoes().aceitarMonitoria(getUsuarioLogado(), pedido, monitorDoAtendimento.getValue());
            atualizar();
            mostrarSucesso("Pedido de " + pedido.getEstudante().getNome() + " aceito.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    public void recusar() {
        PedidoMonitoria pedido = pedidos.getSelecionado();
        if (pedido == null) {
            mostrarErro("Escolha um pedido na tabela.");
            return;
        }
        try {
            getSistema().getSolicitacoes().recusarMonitoria(getUsuarioLogado(), pedido);
            atualizar();
            mostrarSucesso("Pedido de " + pedido.getEstudante().getNome() + " recusado.");
        } catch (MindDebugException erro) {
            mostrarErro(erro.getMessage());
        }
    }

    private Formulario montarAtendimento() {
        monitorDoAtendimento = new ComboBox<>();
        monitorDoAtendimento.getItems().setAll(getMateriaAberta().getMonitores());
        monitorDoAtendimento.setPromptText("Quem atende");
        Button recusar = new Button("Recusar");
        recusar.setOnAction(new AcaoRecusarPedido(this));
        Button aceitar = new Button("Aceitar pedido");
        aceitar.getStyleClass().add("botao-principal");
        aceitar.setOnAction(new AcaoAceitarPedido(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Monitor do atendimento", monitorDoAtendimento);
        formulario.adicionarBotoes(recusar, aceitar);
        return formulario;
    }

    private Formulario montarPedido() {
        aula = new ComboBox<>();
        aula.getItems().setAll(getMateriaAberta().getAulas());
        aula.getSelectionModel().selectFirst();
        monitorDoPedido = new ComboBox<>();
        monitorDoPedido.getItems().setAll(getMateriaAberta().getMonitores());
        monitorDoPedido.getSelectionModel().selectFirst();
        duvida = new TextField();
        data = new TextField();
        data.setPromptText("Data (dd/mm/aaaa)");
        horario = new TextField();
        horario.setPromptText("HH:mm");
        Button solicitar = new Button("Pedir monitoria");
        solicitar.getStyleClass().add("botao-principal");
        solicitar.setOnAction(new AcaoSolicitarMonitoria(this));

        Formulario formulario = new Formulario();
        formulario.adicionarCampo("Aula", aula);
        formulario.adicionarCampo("Monitor", monitorDoPedido);
        formulario.adicionarCampo("Duvida", duvida);
        formulario.adicionarCampo("Data", data);
        formulario.adicionarCampo("Horario", horario);
        formulario.adicionarBotoes(solicitar);
        return formulario;
    }

    private void atualizar() {
        pedidos.setItens(getMateriaAberta().getPedidosMonitoria());
        pedidos.refresh();
    }
}
