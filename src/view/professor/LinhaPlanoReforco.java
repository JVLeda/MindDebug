package view.professor;

import model.PlanoReforco;
import view.Formato;

public class LinhaPlanoReforco {
    private PlanoReforco plano;

    public LinhaPlanoReforco(PlanoReforco plano) {
        this.plano = plano;
    }

    public PlanoReforco getPlano() {
        return plano;
    }

    public String getObjeto() {
        return plano.getObjeto().toString();
    }

    public String getDiagnostico() {
        return plano.getDiagnostico().getTitulo();
    }

    public String getAula() {
        if (plano.getAula() == null) {
            return "-";
        }
        return plano.getAula().getTitulo();
    }

    public String getGrupo() {
        if (plano.getGrupo() == null) {
            return "-";
        }
        return plano.getGrupo().getNome();
    }

    public String getSituacao() {
        if (plano.isConcluido()) {
            return "Concluido";
        }
        return "Aberto";
    }

    public String getAbertura() {
        return Formato.data(plano.getDataAbertura());
    }

    public String getAntes() {
        return Formato.percentual(plano.percentualAntes());
    }

    public String getDepois() {
        return Formato.percentual(plano.percentualDepois());
    }

    public String getGanho() {
        if (!plano.temGanhoMedido()) {
            return "-";
        }
        String sinal = "";
        if (plano.calcularGanho() > 0) {
            sinal = "+";
        }
        return sinal + String.format("%.0f", plano.calcularGanho()) + " p.p.";
    }
}
