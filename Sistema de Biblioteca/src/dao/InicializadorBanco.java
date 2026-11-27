package dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class InicializadorBanco {

    public static void inicializar() throws SQLException {
        try (Connection conexao = Conexao.conectar();
             Statement comando = conexao.createStatement()) {

            comando.execute("""
                CREATE TABLE IF NOT EXISTS obra (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    titulo TEXT NOT NULL,
                    autor TEXT NOT NULL,
                    ano INTEGER NOT NULL
                )
                """);

            comando.execute("""
                CREATE TABLE IF NOT EXISTS exemplar (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    obra_id INTEGER NOT NULL,
                    status TEXT NOT NULL DEFAULT 'DISPONIVEL',
                    FOREIGN KEY (obra_id) REFERENCES obra(id)
                )
                """);

            comando.execute("""
                CREATE TABLE IF NOT EXISTS leitor (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    contato TEXT NOT NULL,
                    ativo INTEGER NOT NULL DEFAULT 1
                )
                """);

            comando.execute("""
                CREATE TABLE IF NOT EXISTS funcionario (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nome TEXT NOT NULL,
                    contato TEXT NOT NULL
                )
                """);

            comando.execute("""
                CREATE TABLE IF NOT EXISTS emprestimo (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    exemplar_id INTEGER NOT NULL,
                    leitor_id INTEGER NOT NULL,
                    funcionario_id INTEGER NOT NULL,
                    data_emprestimo TEXT NOT NULL,
                    data_prevista_devolucao TEXT NOT NULL,
                    data_devolucao TEXT,
                    FOREIGN KEY (exemplar_id) REFERENCES exemplar(id),
                    FOREIGN KEY (leitor_id) REFERENCES leitor(id),
                    FOREIGN KEY (funcionario_id) REFERENCES funcionario(id)
                )
                """);

            comando.execute("""
                CREATE TABLE IF NOT EXISTS reserva (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    exemplar_id INTEGER,
                    obra_id INTEGER NOT NULL,
                    leitor_id INTEGER NOT NULL,
                    data_reserva TEXT NOT NULL,
                    data_limite_retirada TEXT,
                    status TEXT NOT NULL DEFAULT 'AGUARDANDO',
                    FOREIGN KEY (exemplar_id) REFERENCES exemplar(id),
                    FOREIGN KEY (obra_id) REFERENCES obra(id),
                    FOREIGN KEY (leitor_id) REFERENCES leitor(id)
                )
                """);

            boolean temColunaExemplar = false;

            try (ResultSet colunas =
                         comando.executeQuery("PRAGMA table_info(reserva)")) {
                while (colunas.next()) {
                    if ("exemplar_id".equals(colunas.getString("name"))) {
                        temColunaExemplar = true;
                        break;
                    }
                }
            }

            if (!temColunaExemplar) {
                comando.execute("""
                    ALTER TABLE reserva
                    ADD COLUMN exemplar_id INTEGER REFERENCES exemplar(id)
                    """);
            }
        }
    }
}