package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexao {
    public static final String HOST = "localhost";
    public static final String PORTA = "3306";
    public static final String BANCO = "minddebug";
    public static final String USUARIO = "minddebug";
    public static final String SENHA = "minddebug";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getUrl(), USUARIO, SENHA);
    }

    public static String getUrl() {
        return "jdbc:mysql://" + descricao();
    }

    public static String descricao() {
        return HOST + ":" + PORTA + "/" + BANCO;
    }
}
