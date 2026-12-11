package view;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Formato {

    public static String data(Date data) {
        if (data == null) {
            return "";
        }
        return new SimpleDateFormat("dd/MM/yyyy").format(data);
    }

    // Percentual -1 representa ausencia de dados e aparece como traco.
    public static String percentual(double valor) {
        if (valor < 0) {
            return "-";
        }
        return String.format("%.0f%%", valor);
    }

    public static String simOuNao(boolean valor) {
        if (valor) {
            return "Sim";
        }
        return "Nao";
    }
}
