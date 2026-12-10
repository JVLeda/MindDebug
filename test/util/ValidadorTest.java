package util;

import excecao.DadoInvalidoException;

import java.text.SimpleDateFormat;
import java.util.Date;

public class ValidadorTest {
    public static void main(String[] args) {
        testarNota();
        testarPositivo();
        testarSemestre();
        testarMediaEsperada();
        testarData();
        testarInteiro();
        testarEscala();
    }

    private static void testarEscala() {
        Validador validador = new Validador();
        verificarIgual(1, validador.escala(1, "Dificuldade"), "Um e o menor valor da escala.");
        verificarIgual(5, validador.escala(5, "Dificuldade"), "Cinco e o maior valor da escala.");
        verificarVerdadeiro(escalaFoiRejeitada(validador, 0), "Zero deve ser rejeitado.");
        verificarVerdadeiro(escalaFoiRejeitada(validador, 6), "Seis deve ser rejeitado.");
    }

    private static boolean escalaFoiRejeitada(Validador validador, int valor) {
        try {
            validador.escala(valor, "Dificuldade");
            return false;
        } catch (DadoInvalidoException esperado) {
            return true;
        }
    }

    private static void testarInteiro() {
        Validador validador = new Validador();
        verificarIgual(3600, validador.inteiro(" 3600 ", "Carga horaria"), "Texto com numero deve virar inteiro.");
        verificarVerdadeiro(recusaInteiro(validador, "36a0"), "Texto com letra deve ser recusado.");
        verificarVerdadeiro(recusaInteiro(validador, ""), "Campo numerico vazio deve ser recusado.");
        verificarVerdadeiro(recusaInteiro(validador, null), "Campo numerico nulo deve ser recusado.");
    }

    private static boolean recusaInteiro(Validador validador, String texto) {
        try {
            validador.inteiro(texto, "Carga horaria");
            return false;
        } catch (DadoInvalidoException esperado) {
            return true;
        }
    }

    private static void testarNota() {
        Validador validador = new Validador();

        verificarIgual(0, validador.nota(0), "O limite inferior deve ser aceito.");
        verificarIgual(10, validador.nota(10), "O limite superior deve ser aceito.");
        verificarVerdadeiro(notaFoiRejeitada(validador, -1), "Nota abaixo de zero deve ser rejeitada.");
        verificarVerdadeiro(notaFoiRejeitada(validador, 11), "Nota acima de dez deve ser rejeitada.");
    }

    private static boolean notaFoiRejeitada(Validador validador, int nota) {
        try {
            validador.nota(nota);
            return false;
        } catch (DadoInvalidoException esperado) {
            return true;
        }
    }

    private static void testarPositivo() {
        Validador validador = new Validador();

        verificarIgual(1, validador.positivo(1, "Carga horaria"), "Um e o menor valor aceito.");
        verificarIgual(60, validador.positivo(60, "Carga horaria"), "Valor positivo deve ser aceito.");
        verificarVerdadeiro(positivoFoiRejeitado(validador, 0), "Zero deve ser rejeitado.");
        verificarVerdadeiro(positivoFoiRejeitado(validador, -1), "Valor negativo deve ser rejeitado.");
    }

    private static boolean positivoFoiRejeitado(Validador validador, int valor) {
        try {
            validador.positivo(valor, "Carga horaria");
            return false;
        } catch (DadoInvalidoException esperado) {
            return true;
        }
    }

    private static void testarSemestre() {
        Validador validador = new Validador();

        verificarIgual(1, validador.semestre(1), "Primeiro semestre deve ser aceito.");
        verificarIgual(2, validador.semestre(2), "Segundo semestre deve ser aceito.");
        verificarVerdadeiro(semestreFoiRejeitado(validador, 0), "Semestre zero deve ser rejeitado.");
        verificarVerdadeiro(semestreFoiRejeitado(validador, 3), "Semestre tres deve ser rejeitado.");
    }

    private static boolean semestreFoiRejeitado(Validador validador, int semestre) {
        try {
            validador.semestre(semestre);
            return false;
        } catch (DadoInvalidoException esperado) {
            return true;
        }
    }

    private static void testarMediaEsperada() {
        Validador validador = new Validador();

        verificarVerdadeiro(validador.mediaEsperada(0.0) == 0.0, "Zero e a menor media esperada aceita.");
        verificarVerdadeiro(validador.mediaEsperada(10.0) == 10.0, "Dez e a maior media esperada aceita.");
        verificarVerdadeiro(validador.mediaEsperada(7.5) == 7.5, "Media esperada com casa decimal deve ser aceita.");
        verificarVerdadeiro(mediaEsperadaFoiRejeitada(validador, -0.1), "Media esperada abaixo de zero deve ser rejeitada.");
        verificarVerdadeiro(mediaEsperadaFoiRejeitada(validador, 10.1), "Media esperada acima de dez deve ser rejeitada.");
    }

    private static boolean mediaEsperadaFoiRejeitada(Validador validador, double media) {
        try {
            validador.mediaEsperada(media);
            return false;
        } catch (DadoInvalidoException esperado) {
            return true;
        }
    }

    private static void testarData() {
        Validador validador = new Validador();
        SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy");

        Date data = validador.data("17/12/2026", "Data");
        verificarVerdadeiro("17/12/2026".equals(formato.format(data)), "Data valida deve ser lida.");
        Date comEspacos = validador.data("  29/02/2028  ", "Data");
        verificarVerdadeiro("29/02/2028".equals(formato.format(comEspacos)), "Espacos nas pontas sao ignorados.");

        verificarVerdadeiro(dataFoiRejeitada(validador, "31/02/2026"), "Dia que nao existe deve ser rejeitado.");
        verificarVerdadeiro(dataFoiRejeitada(validador, "29/02/2026"), "29 de fevereiro fora de ano bissexto deve ser rejeitado.");
        verificarVerdadeiro(dataFoiRejeitada(validador, "17-12-2026"), "Separador errado deve ser rejeitado.");
        verificarVerdadeiro(dataFoiRejeitada(validador, "1/2/2026"), "Dia e mes sem zero a esquerda devem ser rejeitados.");
        verificarVerdadeiro(dataFoiRejeitada(validador, "17/12/26"), "Ano com dois digitos deve ser rejeitado.");
        verificarVerdadeiro(dataFoiRejeitada(validador, "17/12/20a6"), "Ano com letra deve ser rejeitado.");
        verificarVerdadeiro(dataFoiRejeitada(validador, "17/12/2026 10:00"), "Texto alem da data deve ser rejeitado.");
        verificarVerdadeiro(dataFoiRejeitada(validador, ""), "Data vazia deve ser rejeitada.");
        verificarVerdadeiro(dataFoiRejeitada(validador, null), "Data nula deve ser rejeitada.");
    }

    private static boolean dataFoiRejeitada(Validador validador, String texto) {
        try {
            validador.data(texto, "Data");
            return false;
        } catch (DadoInvalidoException esperado) {
            return true;
        }
    }

    private static void verificarIgual(int esperado, int atual, String mensagem) {
        if (esperado != atual) {
            throw new AssertionError(mensagem);
        }
    }

    private static void verificarVerdadeiro(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError(mensagem);
        }
    }
}
