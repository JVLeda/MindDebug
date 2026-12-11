package view;

import controller.DadosDeTesteEmMemoria;
import controller.SistemaMindDebug;
import dao.BancoDados;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.stage.Stage;
import model.Usuario;
import util.PreferenciaTema;

import java.io.File;
import java.io.IOException;

// ES 7: teste de sistema da troca de tema; POO 1.7: interface VerificacaoDeTela; POO 1.9: arquivo e excecoes.
public class TemaTest implements VerificacaoDeTela {

    public static void main(String[] args) {
        File arquivo = new File(PreferenciaTema.ARQUIVO_PADRAO);
        boolean existia = arquivo.exists();
        boolean escuroAntes = new PreferenciaTema().isTemaEscuro();
        new PreferenciaTema().salvar(false);
        try {
            ExecutorDeTela.executar(new TemaTest(), "TemaTest");
        } finally {
            // Devolve a preferencia de quem roda o teste.
            if (existia) {
                new PreferenciaTema().salvar(escuroAntes);
            } else {
                arquivo.delete();
            }
        }
        verificarArquivoProprio();
    }

    private static void verificarArquivoProprio() {
        try {
            File temporario = File.createTempFile("tema", ".txt");
            PreferenciaTema preferencia = new PreferenciaTema(temporario);
            preferencia.salvar(true);
            verificar(new PreferenciaTema(temporario).isTemaEscuro(), "preferencia escura gravada e lida");
            preferencia.salvar(false);
            verificar(!new PreferenciaTema(temporario).isTemaEscuro(), "preferencia clara gravada e lida");
            temporario.delete();
            verificar(!new PreferenciaTema(temporario).isTemaEscuro(), "sem arquivo o tema e claro");
        } catch (IOException erro) {
            throw new AssertionError("Nao foi possivel criar arquivo temporario", erro);
        }
    }

    @Override
    public void verificar(Stage palco) {
        BancoDados banco = DadosDeTesteEmMemoria.montar();
        SistemaMindDebug sistema = new SistemaMindDebug(banco);
        JanelaPrincipal janela = new JanelaPrincipal(palco, sistema);
        janela.mostrarLogin();
        palco.getScene().getRoot().applyCss();

        Node botao = palco.getScene().getRoot().lookup(".botao-tema");
        verificar(botao != null, "login tem o botao de tema");
        verificar(botao.isFocusTraversable(), "botao recebe foco pelo teclado");
        verificar("Alternar para o tema escuro".equals(botao.getAccessibleText()), "rotulo para leitor de tela no tema claro");

        Usuario professor = banco.getCursos().get(0).getPeriodos().get(0).getMaterias().get(0).getProfessor();
        janela.entrar(professor);
        palco.getScene().getRoot().applyCss();
        Node cabecalho = palco.getScene().getRoot().lookup(".botao-tema");
        verificar(cabecalho != null, "cabecalho tem o botao de tema");

        cabecalho.fireEvent(new ActionEvent());
        verificar(janela.isTemaEscuro(), "clique muda para o tema escuro");
        verificar(palco.getScene().getRoot().getStyleClass().contains("tema-escuro"), "tela inteira recebe o tema");
        verificar("Alternar para o tema claro".equals(cabecalho.getAccessibleText()), "rotulo anuncia a troca para o tema claro");
        verificar(new PreferenciaTema().isTemaEscuro(), "preferencia salva");

        Stage outro = new Stage();
        JanelaPrincipal nova = new JanelaPrincipal(outro, sistema);
        verificar(nova.isTemaEscuro(), "proxima abertura comeca no tema escolhido");

        cabecalho.fireEvent(new ActionEvent());
        verificar(!janela.isTemaEscuro() && !palco.getScene().getRoot().getStyleClass().contains("tema-escuro"),
                "segundo clique volta ao tema claro");
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError("FALHOU: " + mensagem);
        }
    }
}
