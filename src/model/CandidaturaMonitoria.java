package model;

import java.util.Date;

// RF03 do Aluno: professor aprova a candidatura; administrador cria a conta de monitor.
public class CandidaturaMonitoria extends Entidade {
    public static final String PENDENTE = "Pendente";
    public static final String APROVADA = "Aprovada";
    public static final String RECUSADA = "Recusada";

    private Estudante estudante;
    private Materia materia;
    private String motivacao;
    private String status = PENDENTE;
    private Date data;

    public CandidaturaMonitoria(Estudante estudante, Materia materia, String motivacao, Date data) {
        this.estudante = estudante;
        this.materia = materia;
        this.motivacao = motivacao;
        this.data = data;
    }

    public boolean isPendente() {
        return PENDENTE.equals(status);
    }

    public void definirStatus(String status) {
        this.status = status;
    }

    public Estudante getEstudante() {
        return estudante;
    }

    public Materia getMateria() {
        return materia;
    }

    public String getMotivacao() {
        return motivacao;
    }

    public String getStatus() {
        return status;
    }

    public Date getData() {
        return data;
    }
}
