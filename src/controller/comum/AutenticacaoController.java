package controller.comum;

import controller.ControllerBase;
import dao.BancoDados;
import dao.UsuarioDao;
import excecao.AcessoNegadoException;
import excecao.DadoInvalidoException;
import excecao.RegraDeNegocioException;
import model.Usuario;

public class AutenticacaoController extends ControllerBase {
    private UsuarioDao usuarioDao = new UsuarioDao();

    public AutenticacaoController(BancoDados banco) {
        super(banco);
    }

    public Usuario fazerLogin(String login, String senha) {
        Usuario atual = usuarioDao.buscarPorLogin(login);
        if (atual != null && atual.autenticar(login, senha)) {
            Usuario usuario = banco.buscarUsuarioPorLogin(login);
            if (usuario == null || usuario.getId() != atual.getId()) {
                usuario = atual;
            } else {
                usuario.setAtivo(atual.isAtivo());
                usuario.trocarSenha(atual.getSenha());
                usuario.setTrocaDeSenhaObrigatoria(atual.isTrocaDeSenhaObrigatoria());
            }
            registrarAuditoria(usuario, "Login", usuario.getLogin());
            return usuario;
        }
        throw new AcessoNegadoException("Login ou senha invalidos.");
    }

    public void alterarMinhaSenha(Usuario usuario, String novaSenha, String confirmacao) {
        if (novaSenha == null || !novaSenha.equals(confirmacao)) {
            throw new DadoInvalidoException("A confirmacao nao confere com a nova senha.");
        }
        alterarMinhaSenha(usuario, novaSenha);
    }

    public void alterarMinhaSenha(Usuario usuario, String novaSenha) {
        if (usuario == null) {
            throw new AcessoNegadoException("Usuario nao esta logado.");
        }
        String senha = validador.senha(novaSenha);
        if (senha.equals(usuario.getSenha())) {
            throw new RegraDeNegocioException("A nova senha deve ser diferente da atual.");
        }
        usuarioDao.atualizarSenha(usuario, senha, false);
        usuario.trocarSenha(senha);
        registrarAuditoria(usuario, "Alterar propria senha", usuario.getLogin());
    }
}
