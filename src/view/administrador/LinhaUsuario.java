package view.administrador;

import model.Usuario;

public class LinhaUsuario {
    private Usuario usuario;

    public LinhaUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public String getNome() {
        return usuario.getNome();
    }

    public String getLogin() {
        return usuario.getLogin();
    }

    public String getEmail() {
        return usuario.getEmail();
    }

    public String getPerfil() {
        return usuario.getCargo();
    }

    public String getSituacao() {
        if (!usuario.isAtivo()) {
            return "Desativado";
        }
        if (usuario.isTrocaDeSenhaObrigatoria()) {
            return "Ativo, troca de senha pendente";
        }
        return "Ativo";
    }

    @Override
    public String toString() {
        return getNome() + " " + getLogin() + " " + getEmail() + " " + getPerfil();
    }
}
