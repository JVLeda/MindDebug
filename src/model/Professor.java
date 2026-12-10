package model;

import java.util.ArrayList;

// A matricula herdada de Usuario representa o SIAPE.
public class Professor extends Usuario implements Moderador {
    private String titulacao = "";
    private String areaAtuacao = "";

    public Professor(String nome, String login, String email, String senha) {
        super(nome, login, email, senha);
    }

    @Override
    public int getNivel() {
        return 3;
    }

    @Override
    public String getCargo() {
        return "Professor";
    }

    @Override
    public ArrayList<ItemMenu> getItensDaMateria() {
        ArrayList<ItemMenu> itens = new ArrayList<>();
        itens.add(ItemMenu.DASHBOARD);
        itens.add(ItemMenu.AULAS);
        itens.add(ItemMenu.MONITORES);
        itens.add(ItemMenu.HORARIOS_MONITORES);
        itens.add(ItemMenu.GRUPOS);
        itens.add(ItemMenu.ATIVIDADES_GRUPOS);
        itens.add(ItemMenu.GRUPOS_CONVERSAS);
        itens.add(ItemMenu.BANCO_DE_QUESTOES);
        itens.add(ItemMenu.SIMULADOS);
        itens.add(ItemMenu.RESULTADOS_SIMULADOS);
        itens.add(ItemMenu.PLANOS_REFORCO);
        itens.add(ItemMenu.MONITORIA);
        itens.add(ItemMenu.MATERIAIS);
        itens.add(ItemMenu.CHAT_GERAL);
        itens.add(ItemMenu.CHAT_EQUIPE);
        itens.add(ItemMenu.CHATS_POR_AULA);
        return itens;
    }

    @Override
    public Perfil getPerfil() {
        return Perfil.PROFESSOR;
    }

    @Override
    public boolean podeModerar() {
        return true;
    }

    @Override
    public boolean podeCadastrarMonitor() {
        return true;
    }

    @Override
    public boolean podeGerenciarMateria(Materia materia) {
        return materia != null && ehOMesmoUsuario(materia.getProfessor());
    }

    @Override
    public boolean podeAtenderMonitoria() {
        return true;
    }

    @Override
    public boolean podeApagarConteudoDe(Usuario autor) {
        return true;
    }

    @Override
    public void incluirEmProfessores(ArrayList<Professor> professores) {
        professores.add(this);
    }

    public String getTitulacao() {
        return titulacao;
    }

    public void setTitulacao(String titulacao) {
        this.titulacao = titulacao;
    }

    public String getAreaAtuacao() {
        return areaAtuacao;
    }

    public void setAreaAtuacao(String areaAtuacao) {
        this.areaAtuacao = areaAtuacao;
    }
}
