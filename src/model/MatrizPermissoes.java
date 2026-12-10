package model;

import excecao.RegraDeNegocioException;

import java.util.ArrayList;
import java.util.HashMap;

public class MatrizPermissoes {
    private HashMap<Perfil, ArrayList<Permissao>> permissoesPorPerfil = new HashMap<>();

    public MatrizPermissoes() {
        restaurarPadrao();
    }

    public void restaurarPadrao() {
        permissoesPorPerfil.clear();
        for (Perfil perfil : Perfil.values()) {
            permissoesPorPerfil.put(perfil, new ArrayList<Permissao>());
        }

        conceder(Perfil.ADMINISTRADOR, Permissao.GERENCIAR_ESTRUTURA);
        conceder(Perfil.ADMINISTRADOR, Permissao.CADASTRAR_MONITOR);
        conceder(Perfil.ADMINISTRADOR, Permissao.ATENDER_MONITORIA);

        conceder(Perfil.PROFESSOR, Permissao.CADASTRAR_MONITOR);
        conceder(Perfil.PROFESSOR, Permissao.GERENCIAR_MATERIA);
        conceder(Perfil.PROFESSOR, Permissao.ATENDER_MONITORIA);
        conceder(Perfil.PROFESSOR, Permissao.MODERAR_CONTEUDO);

        conceder(Perfil.MONITOR, Permissao.ATENDER_MONITORIA);
        conceder(Perfil.MONITOR, Permissao.MODERAR_CONTEUDO);

        conceder(Perfil.ALUNO, Permissao.REGISTRAR_FEEDBACK);
        conceder(Perfil.ALUNO, Permissao.SOLICITAR_MONITORIA);
        conceder(Perfil.ALUNO, Permissao.RESPONDER_SIMULADO);
    }

    public void esvaziar() {
        for (Perfil perfil : Perfil.values()) {
            permissoesPorPerfil.put(perfil, new ArrayList<Permissao>());
        }
        conceder(Perfil.ADMINISTRADOR, Permissao.GERENCIAR_ESTRUTURA);
    }

    public void conceder(Perfil perfil, Permissao permissao) {
        ArrayList<Permissao> permissoes = permissoesPorPerfil.get(perfil);
        if (!permissoes.contains(permissao)) {
            permissoes.add(permissao);
        }
    }

    // A gestao da estrutura do administrador e preservada para recuperar permissoes.
    public void revogar(Perfil perfil, Permissao permissao) {
        if (perfil == Perfil.ADMINISTRADOR && permissao == Permissao.GERENCIAR_ESTRUTURA) {
            throw new RegraDeNegocioException("O administrador precisa manter a gestao da estrutura; "
                    + "sem ela ninguem conseguiria devolver as permissoes.");
        }
        permissoesPorPerfil.get(perfil).remove(permissao);
    }

    public boolean permite(Perfil perfil, Permissao permissao) {
        return permissoesPorPerfil.get(perfil).contains(permissao);
    }

    // A copia so substitui a matriz vigente depois de gravada.
    public MatrizPermissoes copiar() {
        MatrizPermissoes copia = new MatrizPermissoes();
        for (Perfil perfil : Perfil.values()) {
            copia.permissoesPorPerfil.put(perfil, new ArrayList<Permissao>(permissoesPorPerfil.get(perfil)));
        }
        return copia;
    }

    public ArrayList<Permissao> listar(Perfil perfil) {
        return new ArrayList<>(permissoesPorPerfil.get(perfil));
    }
}
