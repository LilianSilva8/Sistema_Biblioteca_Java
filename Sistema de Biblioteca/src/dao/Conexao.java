package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Essa classe abre uma conexão com o banco de dados SQLite e habilita as chaves
//estrangeiras. Ela retorna a conexão para ser utilizada em outras classes.

public class Conexao {
    private static final String URL = "jdbc:sqlite:biblioteca.db";

    public static Connection conectar() throws SQLException {
        Connection conexao = DriverManager.getConnection(URL);

        try (Statement comando = conexao.createStatement()) {
            comando.execute("PRAGMA foreign_keys = ON");
            return conexao;
        } catch (SQLException erro) {
            conexao.close();
            throw erro;
        }
    }
}
