package model;

import java.util.ArrayList;

public class GrupoEstudo extends Entidade {
    private String nome;
    private Aula aula;
    private ArrayList<Monitor> monitores = new ArrayList<>();
    private ArrayList<Estudante> estudantes = new ArrayList<>();
    private ArrayList<Atividade> atividades = new ArrayList<>();
    private Chat chat = new Chat("Chat do grupo");

    public GrupoEstudo(String nome, Aula aula, Monitor monitor) {
        this.nome = nome;
        this.aula = aula;
        adicionarMonitor(monitor);
    }

    public String getNome() {
        return nome;
    }

    public Aula getAula() {
        return aula;
    }

    public ArrayList<Monitor> getMonitores() {
        return monitores;
    }

    public ArrayList<Estudante> getEstudantes() {
        return estudantes;
    }

    public boolean temIntegrante(Usuario usuario) {
        for (Estudante estudante : estudantes) {
            if (estudante.ehOMesmoUsuario(usuario)) {
                return true;
            }
        }
        for (Monitor monitor : monitores) {
            if (monitor.ehOMesmoUsuario(usuario)) {
                return true;
            }
        }
        return false;
    }

    public void adicionarAtividade(Atividade atividade) {
        if (atividade != null && !atividades.contains(atividade)) {
            atividades.add(atividade);
        }
    }

    public void removerAtividade(Atividade atividade) {
        atividades.remove(atividade);
    }

    public ArrayList<Atividade> getAtividades() {
        return atividades;
    }

    public Chat getChat() {
        return chat;
    }

    public void adicionarEstudante(Estudante estudante) {
        if (estudante != null && !estudantes.contains(estudante)) {
            estudantes.add(estudante);
        }
    }

    public void removerEstudante(Estudante estudante) {
        estudantes.remove(estudante);
    }

    public void adicionarMonitor(Monitor monitor) {
        if (monitor != null && !monitores.contains(monitor)) {
            monitores.add(monitor);
        }
    }

    public void removerMonitor(Monitor monitor) {
        monitores.remove(monitor);
    }

    @Override
    public String toString() {
        String nomeAula = "Sem aula";
        if (aula != null) {
            nomeAula = aula.getTitulo();
        }
        return nome + " | " + nomeAula + " | Monitores: " + monitores.size() + " | Alunos: " + estudantes.size();
    }
}
