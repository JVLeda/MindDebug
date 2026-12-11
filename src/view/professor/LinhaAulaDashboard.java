package view.professor;

import model.Aula;

public class LinhaAulaDashboard {
    private Aula aula;
    private int totalAlunos;
    private int numero;

    public LinhaAulaDashboard(Aula aula, int totalAlunos, int numero) {
        this.aula = aula;
        this.totalAlunos = totalAlunos;
        this.numero = numero;
    }

    public String getAula() {
        return "A" + numero + " - " + aula.getTitulo();
    }

    public String getData() {
        return aula.getData();
    }

    public String getParticipacao() {
        return aula.getFeedbacks().size() + " de " + totalAlunos + " (" + aula.getParticipacaoDaTurma(totalAlunos) + ")";
    }

    public String getMedia() {
        if (aula.getFeedbacks().isEmpty()) {
            return "Sem dados";
        }
        return String.format("%.1f", aula.calcularMedia());
    }

    public String getStatus() {
        return aula.getStatus();
    }

    public String getAcaoPedagogica() {
        return aula.getAcaoPedagogica();
    }
}
