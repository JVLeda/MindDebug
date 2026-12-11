package view.aluno;

import model.Atividade;
import model.EntregaAtividade;
import model.GrupoEstudo;
import model.Usuario;
import view.Formato;

import java.util.Date;

public class LinhaMinhaAtividade {
    private GrupoEstudo grupo;
    private Atividade atividade;
    private Usuario aluno;

    public LinhaMinhaAtividade(GrupoEstudo grupo, Atividade atividade, Usuario aluno) {
        this.grupo = grupo;
        this.atividade = atividade;
        this.aluno = aluno;
    }

    public GrupoEstudo getGrupoDaAtividade() {
        return grupo;
    }

    public Atividade getAtividadeDaLinha() {
        return atividade;
    }

    public EntregaAtividade getMinhaEntrega() {
        return atividade.buscarEntregaDe(aluno);
    }

    public String getGrupo() {
        return grupo.getNome();
    }

    public String getAtividade() {
        return atividade.getTitulo();
    }

    public String getPrazo() {
        return Formato.data(atividade.getPrazo());
    }

    public String getSituacao() {
        EntregaAtividade entrega = getMinhaEntrega();
        if (entrega != null && entrega.isAvaliada()) {
            return "Avaliada: nota " + entrega.getNota();
        }
        if (entrega != null) {
            return "Entregue em " + Formato.data(entrega.getDataEntrega());
        }
        if (atividade.prazoEncerrado(new Date())) {
            return "Prazo encerrado, sem entrega";
        }
        return "Pendente";
    }
}
