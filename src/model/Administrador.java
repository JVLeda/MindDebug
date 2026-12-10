package model;

import java.util.ArrayList;

public class Administrador extends Usuario implements Moderador {
    public Administrador(String nome, String login, String email, String senha) {
        super(nome, login, email, senha);
    }

    @Override
    public int getNivel() {
        return 4;
    }

    @Override
    public String getCargo() {
        return "Administrador do Sistema";
    }

    @Override
    public ArrayList<ItemMenu> getItensDeMenu() {
        ArrayList<ItemMenu> itens = new ArrayList<>();
        itens.add(ItemMenu.PAINEL_ADMINISTRADOR);
        itens.add(ItemMenu.CURSOS);
        itens.add(ItemMenu.PERIODOS);
        itens.add(ItemMenu.DISCIPLINAS);
        itens.add(ItemMenu.USUARIOS);
        itens.add(ItemMenu.PERMISSOES);
        itens.add(ItemMenu.ENTURMACAO);
        itens.add(ItemMenu.ABRIR_DISCIPLINA);
        return itens;
    }

    // RN01J: administrador acompanha a disciplina e gerencia monitores, sem criar conteudo.
    @Override
    public ArrayList<ItemMenu> getItensDaMateria() {
        ArrayList<ItemMenu> itens = new ArrayList<>();
        itens.add(ItemMenu.DASHBOARD);
        itens.add(ItemMenu.MONITORES);
        itens.add(ItemMenu.HORARIOS_MONITORES);
        itens.add(ItemMenu.MONITORIA);
        itens.add(ItemMenu.MATERIAIS);
        itens.add(ItemMenu.RESULTADOS_SIMULADOS);
        itens.add(ItemMenu.CHAT_GERAL);
        itens.add(ItemMenu.CHAT_EQUIPE);
        itens.add(ItemMenu.CHATS_POR_AULA);
        return itens;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.ADMINISTRADOR;
    }

    @Override
    public boolean podeModerar() {
        return true;
    }

    @Override
    public boolean podeGerenciarEstrutura() {
        return true;
    }

    @Override
    public boolean podeCadastrarMonitor() {
        return true;
    }

    @Override
    public boolean podeAtenderMonitoria() {
        return true;
    }
}
