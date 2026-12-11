package view.administrador;

import model.MatrizPermissoes;
import model.Perfil;
import model.Permissao;

public class LinhaPermissao {
    private Permissao permissao;
    private MatrizPermissoes matriz;

    public LinhaPermissao(Permissao permissao, MatrizPermissoes matriz) {
        this.permissao = permissao;
        this.matriz = matriz;
    }

    public String getPermissao() {
        return permissao.getModulo() + " / " + permissao.getAcao();
    }

    public String getAdministrador() {
        return marca(Perfil.ADMINISTRADOR);
    }

    public String getProfessor() {
        return marca(Perfil.PROFESSOR);
    }

    public String getMonitor() {
        return marca(Perfil.MONITOR);
    }

    public String getAluno() {
        return marca(Perfil.ALUNO);
    }

    private String marca(Perfil perfil) {
        if (matriz.permite(perfil, permissao)) {
            return "Sim";
        }
        return "-";
    }
}
