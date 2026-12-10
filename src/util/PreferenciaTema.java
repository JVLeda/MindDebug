package util;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

// Guarda o tema escolhido num arquivo de texto local para a proxima abertura (POO 1.9: Scanner, File, excecoes).
public class PreferenciaTema {
    public static final String ARQUIVO_PADRAO = "minddebug-tema.txt";
    private static final String ESCURO = "escuro";
    private static final String CLARO = "claro";

    private File arquivo;

    public PreferenciaTema() {
        this(new File(ARQUIVO_PADRAO));
    }

    public PreferenciaTema(File arquivo) {
        this.arquivo = arquivo;
    }

    public boolean isTemaEscuro() {
        if (!arquivo.exists()) {
            return false;
        }
        Scanner leitor = null;
        try {
            leitor = new Scanner(arquivo, "UTF-8");
            return leitor.hasNextLine() && ESCURO.equals(leitor.nextLine().trim());
        } catch (FileNotFoundException erro) {
            return false;
        } finally {
            if (leitor != null) {
                leitor.close();
            }
        }
    }

    // Se nao der para gravar, o tema so nao fica salvo; a troca na tela continua valendo.
    public void salvar(boolean temaEscuro) {
        PrintWriter escritor = null;
        try {
            escritor = new PrintWriter(arquivo, "UTF-8");
            if (temaEscuro) {
                escritor.println(ESCURO);
            } else {
                escritor.println(CLARO);
            }
        } catch (IOException erro) {
            return;
        } finally {
            if (escritor != null) {
                escritor.close();
            }
        }
    }
}
