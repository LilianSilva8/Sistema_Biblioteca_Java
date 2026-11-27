package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Leitor;

public class LeitorDAO {

    public int cadastrar(Leitor leitor) throws SQLException {
        String sql = """
            INSERT INTO leitor (nome, contato, ativo)
            VALUES (?, ?, 1)
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, leitor.getNome());
            comando.setString(2, leitor.getContato());
            comando.executeUpdate();

            try (Statement consulta = conexao.createStatement();
                 ResultSet resultado = consulta.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível obter o ID do leitor.");
    }

    public List<Leitor> listarTodos() throws SQLException {
        String sql = """
            SELECT id, nome, contato, ativo
            FROM leitor
            ORDER BY nome
            """;

        List<Leitor> leitores = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {

            while (resultado.next()) {
                Leitor leitor = new Leitor(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("contato")
                );

                leitor.setAtivo(resultado.getInt("ativo") == 1);
                leitores.add(leitor);
            }
        }

        return leitores;
    }
    public void atualizarAtivo(int leitorId, boolean ativo) throws SQLException {
    String sql = "UPDATE leitor SET ativo = ? WHERE id = ?";

        try (Connection conexao = Conexao.conectar();
         PreparedStatement comando = conexao.prepareStatement(sql)) {
        comando.setInt(1, ativo ? 1 : 0);
        comando.setInt(2, leitorId);
        comando.executeUpdate();
        }
    }
}