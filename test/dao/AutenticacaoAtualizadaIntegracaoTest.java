package dao;

import controller.comum.AutenticacaoController;
import excecao.AcessoNegadoException;
import model.Administrador;
import model.LogAuditoria;
import model.Usuario;

// ES 7: regressao com duas copias; POO 1.8 e atividade da aula 9: colecoes e JDBC.
public class AutenticacaoAtualizadaIntegracaoTest {
    private static final String LOGIN = "TESTE26_login";

    public static void main(String[] args) {
        limpar();
        try {
            Usuario original = new Administrador("Teste de login", LOGIN, "teste26@teste.local", "1234");
            new UsuarioDao().inserir(original);
            BancoDados janela = new BancoDao().carregar();
            Usuario copia = janela.buscarUsuarioPorLogin(LOGIN);
            AutenticacaoController autenticacao = new AutenticacaoController(janela);
            if (args.length == 0 || args[0].equals("desativacao")) {
                Usuario outraJanela = new UsuarioDao().buscarPorLogin(LOGIN);
                outraJanela.setAtivo(false);
                new UsuarioDao().atualizar(outraJanela);
                verificar(copia.isAtivo(), "copia aberta antes da desativacao continua ativa");
                verificar(recusa(autenticacao, "1234"), "login consulta desativacao feita em outra janela");
                verificar(new LogAuditoriaDao().listarDoUsuario(copia).isEmpty(), "login recusado nao gera sucesso");
                outraJanela.setAtivo(true);
                new UsuarioDao().atualizar(outraJanela);
            }
            if (args.length == 0 || args[0].equals("senha")) {
                new UsuarioDao().atualizarSenha(original, "4321", true);
                verificar(recusa(autenticacao, "1234"), "senha antiga da copia nao autentica");
                verificar(autenticacao.fazerLogin(LOGIN, "4321") == copia, "senha persistida aceita e preserva vinculos");
                verificar(copia.isTrocaDeSenhaObrigatoria(), "login atualiza exigencia de troca da senha");
                new UsuarioDao().atualizarSenha(original, "1234", false);
            }
            if (args.length > 0 && args[0].equals("troca")) {
                autenticacao.alterarMinhaSenha(copia, "5678", "5678");
                verificar(new LogAuditoriaDao().listarDoUsuario(copia).size() == 1, "troca gera um registro");
                conferirUltimo(copia, "Alterar propria senha");
            }
            if (args.length == 0 || args[0].equals("auditoria")) {
                int antes = new LogAuditoriaDao().listarDoUsuario(copia).size();
                Usuario logado = autenticacao.fazerLogin(LOGIN, "1234");
                verificar(new LogAuditoriaDao().listarDoUsuario(copia).size() == antes + 1, "login gera um registro");
                conferirUltimo(copia, "Login");
                autenticacao.alterarMinhaSenha(logado, "5678", "5678");
                verificar(new LogAuditoriaDao().listarDoUsuario(copia).size() == antes + 2, "troca gera um registro");
                conferirUltimo(copia, "Alterar propria senha");
                verificar(new UsuarioDao().buscarPorLogin(LOGIN).autenticar(LOGIN, "5678"), "nova senha persistida");
            }
        } finally {
            limpar();
        }
        System.out.println("AutenticacaoAtualizadaIntegracaoTest: OK");
    }

    private static boolean recusa(AutenticacaoController autenticacao, String senha) {
        try {
            autenticacao.fazerLogin(LOGIN, senha);
        } catch (AcessoNegadoException esperado) {
            return true;
        }
        return false;
    }

    private static void conferirUltimo(Usuario usuario, String acao) {
        LogAuditoria log = new LogAuditoriaDao().listarDoUsuario(usuario).get(0);
        verificar(log.getAcao().equals(acao) && log.getDetalhes().equals(LOGIN)
                && log.getUsuario().getId() == usuario.getId() && log.getData() != null
                && !log.getHora().isEmpty(), "auditoria identifica usuario, acao, data e hora sem expor senha");
    }

    private static void limpar() {
        Usuario usuario = new UsuarioDao().buscarPorLogin(LOGIN);
        if (usuario != null) {
            new LogAuditoriaDao().removerDoUsuario(usuario);
            new UsuarioDao().remover(usuario);
        }
    }

    private static void verificar(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
