package controller.administrador;

import controller.ControllerBase;
import dao.BancoDados;
import dao.PermissaoDao;
import excecao.DadoInvalidoException;
import model.MatrizPermissoes;
import model.Perfil;
import model.Permissao;
import model.Usuario;

import java.util.ArrayList;

public class PermissaoController extends ControllerBase {
    private PermissaoDao permissaoDao = new PermissaoDao();

    public PermissaoController(BancoDados banco) {
        super(banco);
    }

    public MatrizPermissoes getMatrizVigente() {
        return banco.getMatriz();
    }

    public void salvarPermissoesDoPerfil(Usuario usuarioLogado, Perfil perfil, ArrayList<Permissao> marcadas) {
        exigirGestaoDaEstrutura(usuarioLogado, "alterar permissoes");
        if (perfil == null || marcadas == null) {
            throw new DadoInvalidoException("Escolha um perfil.");
        }
        // A copia recebe as mudancas; revogar a gestao do administrador e recusado pela propria matriz.
        MatrizPermissoes nova = banco.getMatriz().copiar();
        for (Permissao permissao : Permissao.values()) {
            if (marcadas.contains(permissao)) {
                nova.conceder(perfil, permissao);
            } else {
                nova.revogar(perfil, permissao);
            }
        }
        permissaoDao.salvarMatriz(nova);
        banco.setMatriz(nova);
        registrarAuditoria(usuarioLogado, "Alterar permissoes", perfil.getNome() + ": " + descrever(nova.listar(perfil)));
    }

    public void restaurarPadrao(Usuario usuarioLogado) {
        exigirGestaoDaEstrutura(usuarioLogado, "restaurar permissoes");
        permissaoDao.restaurarPadrao();
        banco.setMatriz(new MatrizPermissoes());
        registrarAuditoria(usuarioLogado, "Restaurar permissoes", "Matriz padrao do sistema");
    }

    private String descrever(ArrayList<Permissao> permissoes) {
        if (permissoes.isEmpty()) {
            return "nenhuma permissao";
        }
        String texto = "";
        for (int i = 0; i < permissoes.size(); i++) {
            if (i > 0) {
                texto = texto + ", ";
            }
            texto = texto + permissoes.get(i).getModulo() + "/" + permissoes.get(i).getAcao();
        }
        return texto;
    }
}
