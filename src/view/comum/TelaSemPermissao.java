package view.comum;

import javafx.scene.Node;
import javafx.scene.control.Label;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaSemPermissao extends TelaBase {

    public TelaSemPermissao(JanelaPrincipal janela) {
        super(janela);
    }

    @Override
    public String getTitulo() {
        return "Acesso nao permitido";
    }

    @Override
    protected Node montarConteudo() {
        Label texto = new Label("O seu perfil nao tem acesso a esta funcionalidade. Escolha outra opcao no menu.");
        texto.setWrapText(true);
        texto.getStyleClass().add("mensagem-aviso");
        return texto;
    }
}
