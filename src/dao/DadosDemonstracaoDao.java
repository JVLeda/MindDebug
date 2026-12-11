package dao;

import excecao.PersistenciaException;
import java.io.File;
import java.io.FileNotFoundException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

// Scanner e File: POO 1.9. Transacao e DML: BD 8 e bibliografia de BD.
public class DadosDemonstracaoDao extends AcessoBanco {
    private static final String[] ARQUIVOS = {
        "src/dados/demonstracao_ec.sql",
        "src/dados/demonstracao_bio.sql",
        "src/dados/demonstracao_historico.sql"
    };

    public void carregar() {
        for (String arquivo : ARQUIVOS) {
            carregar(new File(arquivo));
        }
    }

    public void carregar(File arquivo) {
        if (!arquivo.exists()) {
            return;
        }
        Scanner leitor;
        try {
            leitor = new Scanner(arquivo, "UTF-8");
        } catch (FileNotFoundException erro) {
            throw new PersistenciaException("Nao foi possivel ler o script: " + arquivo);
        }
        Connection conexao = null;
        boolean gravou = false;
        int numero = 1;
        String sql = "";
        try {
            conexao = abrirConexao();
            conexao.setAutoCommit(false);
            while (leitor.hasNextLine()) {
                String linha = leitor.nextLine().trim();
                if (linha.startsWith("--") || linha.isEmpty()) {
                    continue;
                }
                sql = sql + linha + "\n";
                if (linha.endsWith(";")) {
                    PreparedStatement comando = conexao.prepareStatement(sql);
                    try {
                        comando.executeUpdate();
                    } finally {
                        comando.close();
                    }
                    numero++;
                    sql = "";
                }
            }
            if (!sql.trim().isEmpty()) {
                throw new PersistenciaException(mensagem(numero, sql) + " Falta ponto e virgula no fim.");
            }
            conexao.commit();
            gravou = true;
        } catch (SQLException erro) {
            throw new PersistenciaException(mensagem(numero, sql) + " " + erro.getMessage());
        } finally {
            leitor.close();
            if (conexao != null) {
                encerrarTransacao(conexao, gravou);
            }
        }
    }

    private String mensagem(int numero, String sql) {
        String inicio = sql;
        if (inicio.length() > 120) {
            inicio = inicio.substring(0, 120);
        }
        return "Erro no comando " + numero + " da demonstracao: " + inicio;
    }
}
