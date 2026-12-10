package model;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

public class Atividade extends Entidade {
    private String titulo;
    private String descricao;
    private Date prazo;
    private ArrayList<EntregaAtividade> entregas = new ArrayList<>();

    public Atividade(String titulo, String descricao, Date prazo) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.prazo = prazo;
    }

    // O prazo inclui o dia inteiro; a comparacao desconsidera a hora.
    public boolean prazoEncerrado(Date hoje) {
        SimpleDateFormat formato = new SimpleDateFormat("yyyyMMdd");
        return formato.format(hoje).compareTo(formato.format(prazo)) > 0;
    }

    public EntregaAtividade buscarEntregaDe(Usuario estudante) {
        for (EntregaAtividade entrega : entregas) {
            if (entrega.getEstudante().ehOMesmoUsuario(estudante)) {
                return entrega;
            }
        }
        return null;
    }

    public void adicionarEntrega(EntregaAtividade entrega) {
        if (entrega != null && !entregas.contains(entrega)) {
            entregas.add(entrega);
        }
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Date getPrazo() {
        return prazo;
    }

    public ArrayList<EntregaAtividade> getEntregas() {
        return entregas;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
