package dao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import model.Exemplar;
import model.StatusExemplar;

public class ExemplarDAO {

    public int cadastrar(int obraId) throws SQLException {
        String sql = """
            INSERT INTO exemplar (obra_id, status)
            VALUES (?, ?)
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, obraId);
            comando.setString(2, StatusExemplar.DISPONIVEL.name());
            comando.executeUpdate();

            try (Statement consulta = conexao.createStatement();
                 ResultSet resultado = consulta.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível obter o ID do exemplar.");
    }

    public List<Exemplar> listarPorObra(int obraId) throws SQLException {
        String sql = """
            SELECT id, obra_id, status
            FROM exemplar
            WHERE obra_id = ?
            ORDER BY id
            """;

        List<Exemplar> exemplares = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, obraId);

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    Exemplar exemplar = new Exemplar(
                            resultado.getInt("id"),
                            resultado.getInt("obra_id")
                    );

                    exemplar.setStatus(StatusExemplar.valueOf(
                            resultado.getString("status")));

                    exemplares.add(exemplar);
                }
            }
        }

        return exemplares;
    }

    public int contarPorObra(int obraId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM exemplar WHERE obra_id = ?";

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, obraId);

            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }
    
    public List<Exemplar> listarDisponiveis() throws SQLException {
    String sql = """
        SELECT id, obra_id, status
        FROM exemplar
        WHERE status = 'DISPONIVEL'
        ORDER BY obra_id, id
        """;

    List<Exemplar> exemplares = new ArrayList<>();

    try (Connection conexao = Conexao.conectar();
         Statement comando = conexao.createStatement();
         ResultSet resultado = comando.executeQuery(sql)) {

        while (resultado.next()) {
            Exemplar exemplar = new Exemplar(
                    resultado.getInt("id"),
                    resultado.getInt("obra_id")
            );

            exemplar.setStatus(StatusExemplar.valueOf(
                    resultado.getString("status")));

            exemplares.add(exemplar);
        }
    }

    return exemplares;
    }
    
    public int obterObraId(int exemplarId) throws SQLException {
    String sql = "SELECT obra_id FROM exemplar WHERE id = ?";

    try (Connection conexao = Conexao.conectar();
         PreparedStatement comando = conexao.prepareStatement(sql)) {
        comando.setInt(1, exemplarId);

        try (ResultSet resultado = comando.executeQuery()) {
            if (resultado.next()) {
                return resultado.getInt("obra_id");
            }
        }
    }

    throw new SQLException("Obra do exemplar não encontrada.");
}
}