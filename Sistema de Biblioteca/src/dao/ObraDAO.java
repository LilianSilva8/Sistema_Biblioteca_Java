package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Obra;

// Esta classe é responsável por realizar operações de acesso a dados (DAO)
//  para a entidade Obra. Ela vai cadastrar novas obras no banco de dados e 
// listar todas as obras existentes.

public class ObraDAO {

    public int cadastrar(Obra obra) throws SQLException {
        String sql = """
            INSERT INTO obra (titulo, autor, ano)
            VALUES (?, ?, ?)
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setString(1, obra.getTitulo());
            comando.setString(2, obra.getAutor());
            comando.setInt(3, obra.getAno());
            comando.executeUpdate();

            try (Statement consulta = conexao.createStatement();
                 ResultSet resultado = consulta.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível obter o ID da obra.");
    }

    public List<Obra> listarTodos() throws SQLException {
        String sql = "SELECT id, titulo, autor, ano FROM obra ORDER BY titulo";
        List<Obra> obras = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {

            while (resultado.next()) {
                Obra obra = new Obra(
                        resultado.getInt("id"),
                        resultado.getString("titulo"),
                        resultado.getString("autor"),
                        resultado.getInt("ano")
                );

                obras.add(obra);
            }
        }

        return obras;
    }
}
