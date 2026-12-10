package model;

import java.util.ArrayList;

public class Materia extends Entidade {
    private String nome;
    private String codigo = "";
    private int cargaHoraria;
    private Professor professor;
    private ArrayList<Usuario> participantes = new ArrayList<>();
    private ArrayList<Aula> aulas = new ArrayList<>();
    private ArrayList<Material> materiais = new ArrayList<>();
    private ArrayList<GrupoEstudo> grupos = new ArrayList<>();
    private ArrayList<PedidoMonitoria> pedidosMonitoria = new ArrayList<>();
    private ArrayList<CandidaturaMonitoria> candidaturas = new ArrayList<>();
    private ArrayList<ItemAvaliacao> itens = new ArrayList<>();
    private ArrayList<Simulado> simulados = new ArrayList<>();
    private ArrayList<PlanoReforco> planos = new ArrayList<>();
    private Chat chatGeral = new Chat("Chat geral");
    private Chat chatEquipe = new Chat("Chat de equipe");

    public Materia(String nome, Professor professor) {
        this.nome = nome;
        setProfessor(professor);
    }

    public void copiarDadosDe(Materia outra) {
        nome = outra.nome;
        setCodigo(outra.getCodigo());
        setCargaHoraria(outra.getCargaHoraria());
    }

    public void adicionarParticipante(Usuario usuario) {
        if (usuario != null && !participantes.contains(usuario)) {
            participantes.add(usuario);
        }
    }

    public void removerParticipante(Usuario usuario) {
        if (usuario != professor) {
            participantes.remove(usuario);
        }
    }

    public void adicionarAula(Aula aula) {
        aulas.add(aula);
    }

    public void adicionarMaterial(Material material) {
        materiais.add(material);
    }

    public void adicionarGrupo(GrupoEstudo grupo) {
        grupos.add(grupo);
    }

    public void removerGrupo(GrupoEstudo grupo) {
        grupos.remove(grupo);
    }

    public void adicionarPedidoMonitoria(PedidoMonitoria pedido) {
        pedidosMonitoria.add(pedido);
    }

    public ArrayList<Estudante> getEstudantes() {
        ArrayList<Estudante> estudantes = new ArrayList<>();
        for (Usuario usuario : participantes) {
            usuario.incluirEmEstudantes(estudantes);
        }
        return estudantes;
    }

    public ArrayList<Monitor> getMonitores() {
        ArrayList<Monitor> monitores = new ArrayList<>();
        for (Usuario usuario : participantes) {
            usuario.incluirEmMonitores(monitores);
        }
        return monitores;
    }

    public String getNome() {
        return nome;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public int getCargaHoraria() {
        return cargaHoraria;
    }

    public void setCargaHoraria(int cargaHoraria) {
        this.cargaHoraria = cargaHoraria;
    }

    public Professor getProfessor() {
        return professor;
    }

    public void setProfessor(Professor novoProfessor) {
        if (professor != null && professor != novoProfessor) {
            participantes.remove(professor);
        }
        professor = novoProfessor;
        if (novoProfessor != null && !participantes.contains(novoProfessor)) {
            participantes.add(novoProfessor);
        }
    }

    public void removerProfessor() {
        if (professor != null) {
            participantes.remove(professor);
            professor = null;
        }
    }

    public ArrayList<Aula> getAulas() {
        return aulas;
    }

    public ArrayList<Material> getMateriais() {
        return materiais;
    }

    public ArrayList<GrupoEstudo> getGrupos() {
        return grupos;
    }

    public void adicionarCandidatura(CandidaturaMonitoria candidatura) {
        if (candidatura != null && !candidaturas.contains(candidatura)) {
            candidaturas.add(candidatura);
        }
    }

    public ArrayList<CandidaturaMonitoria> getCandidaturas() {
        return candidaturas;
    }

    public ArrayList<ItemAvaliacao> getItens() {
        return itens;
    }

    public ArrayList<Simulado> getSimulados() {
        return simulados;
    }

    public ArrayList<PlanoReforco> getPlanos() {
        return planos;
    }

    public ArrayList<PedidoMonitoria> getPedidosMonitoria() {
        return pedidosMonitoria;
    }

    public Chat getChatGeral() {
        return chatGeral;
    }

    public Chat getChatEquipe() {
        return chatEquipe;
    }

    // Indicadores do dashboard. A media geral so conta aulas que ja tem feedback.

    public boolean temAulaComFeedback() {
        for (Aula aula : aulas) {
            if (!aula.getFeedbacks().isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public double calcularMediaGeral() {
        double soma = 0;
        int quantidade = 0;
        for (Aula aula : aulas) {
            if (!aula.getFeedbacks().isEmpty()) {
                soma += aula.calcularMedia();
                quantidade++;
            }
        }
        if (quantidade == 0) {
            return 0;
        }
        return soma / quantidade;
    }

    public int contarAulasComReforco() {
        int quantidade = 0;
        for (Aula aula : aulas) {
            if (aula.precisaAcaoDeReforco()) {
                quantidade++;
            }
        }
        return quantidade;
    }

    public int contarAulasComStatus(StatusAula status) {
        int quantidade = 0;
        for (Aula aula : aulas) {
            if (aula.getStatusAula() == status) {
                quantidade++;
            }
        }
        return quantidade;
    }

    @Override
    public String toString() {
        return nome;
    }
}
