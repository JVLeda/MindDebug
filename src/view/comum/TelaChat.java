package view.comum;

import javafx.scene.Node;
import model.Chat;
import view.JanelaPrincipal;
import view.TelaBase;

public class TelaChat extends TelaBase {
    private String titulo;
    private Chat chat;

    public TelaChat(JanelaPrincipal janela, String titulo, Chat chat) {
        super(janela);
        this.titulo = titulo;
        this.chat = chat;
    }

    @Override
    public String getTitulo() {
        return titulo;
    }

    @Override
    protected Node montarConteudo() {
        return new PainelChat(this, chat);
    }
}
