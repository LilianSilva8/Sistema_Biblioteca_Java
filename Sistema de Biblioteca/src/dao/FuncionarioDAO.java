package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Funcionario;

public class FuncionarioDAO {

    public int cadastrar(Funcionario funcionario) throws SQLException {
        String sql = """
            INSERT INTO funcionario (nome, contato)
            VALUES (?, ?)
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, funcionario.getNome());
            comando.setString(2, funcionario.getContato());
            comando.executeUpdate();

            try (Statement consulta = conexao.createStatement();
                 ResultSet resultado = consulta.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível obter o ID do funcionário.");
    }

    public List<Funcionario> listarTodos() throws SQLException {
        String sql = """
            SELECT id, nome, contato
            FROM funcionario
            ORDER BY nome
            """;

        List<Funcionario> funcionarios = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {

            while (resultado.next()) {
                funcionarios.add(new Funcionario(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("contato")
                ));
            }
        }

        return funcionarios;
    }
}