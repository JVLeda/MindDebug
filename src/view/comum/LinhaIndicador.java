package view.comum;

import model.IndicadorDesempenho;
import view.Formato;

public class LinhaIndicador {
    private IndicadorDesempenho indicador;

    public LinhaIndicador(IndicadorDesempenho indicador) {
        this.indicador = indicador;
    }

    public String getDescricao() {
        return indicador.getDescricao();
    }

    public int getRespostas() {
        return indicador.getRespostas();
    }

    public int getAcertos() {
        return indicador.getAcertos();
    }

    public String getPercentual() {
        return Formato.percentual(indicador.getPercentual());
    }

    // Na distribuicao, acertos = 1 identifica a alternativa correta.
    public String getCorreta() {
        return Formato.simOuNao(indicador.getAcertos() == 1);
    }

    // Objeto sem questao aprovada indica uma lacuna no banco de questoes.
    public String getCobertura() {
        if (indicador.getRespostas() == 0) {
            return "Lacuna";
        }
        return "Coberto";
    }
}
