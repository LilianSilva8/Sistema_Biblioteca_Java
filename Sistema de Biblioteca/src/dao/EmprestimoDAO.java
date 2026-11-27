package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Emprestimo;

public class EmprestimoDAO {

    public int cadastrar(Emprestimo emprestimo) throws SQLException {
        String atualizarExemplar = """
            UPDATE exemplar
            SET status = 'EMPRESTADO'
            WHERE id = ? AND status = 'DISPONIVEL'
            """;

        String inserirEmprestimo = """
            INSERT INTO emprestimo (
                exemplar_id,
                leitor_id,
                funcionario_id,
                data_emprestimo,
                data_prevista_devolucao
            )
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);

            try {
                try (PreparedStatement comando =
                             conexao.prepareStatement(atualizarExemplar)) {
                    comando.setInt(1, emprestimo.getExemplarId());

                    if (comando.executeUpdate() != 1) {
                        throw new SQLException(
                                "O exemplar não existe ou não está disponível.");
                    }
                }

                try (PreparedStatement comando =
                             conexao.prepareStatement(inserirEmprestimo)) {
                    comando.setInt(1, emprestimo.getExemplarId());
                    comando.setInt(2, emprestimo.getLeitorId());
                    comando.setInt(3, emprestimo.getFuncionarioId());
                    comando.setString(
                            4, emprestimo.getDataEmprestimo().toString());
                    comando.setString(
                            5, emprestimo.getDataPrevistaDevolucao().toString());
                    comando.executeUpdate();
                }

                int id = obterUltimoId(conexao);
                conexao.commit();
                return id;

            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        }
    }

    public List<Emprestimo> listarAtivos() throws SQLException {
        String sql = """
            SELECT id, exemplar_id, leitor_id, funcionario_id,
                   data_emprestimo, data_devolucao
            FROM emprestimo
            WHERE data_devolucao IS NULL
            ORDER BY data_prevista_devolucao
            """;

        List<Emprestimo> emprestimos = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             Statement comando = conexao.createStatement();
             ResultSet resultado = comando.executeQuery(sql)) {

            while (resultado.next()) {
                emprestimos.add(mapear(resultado));
            }
        }

        return emprestimos;
    }

    public int contarAtivosPorLeitor(int leitorId) throws SQLException {
        String sql = """
            SELECT COUNT(*)
            FROM emprestimo
            WHERE leitor_id = ? AND data_devolucao IS NULL
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, leitorId);

            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1);
            }
        }
    }

    public boolean possuiAtrasoAtivo(int leitorId) throws SQLException {
        String sql = """
            SELECT COUNT(*)
            FROM emprestimo
            WHERE leitor_id = ?
              AND data_devolucao IS NULL
              AND data_prevista_devolucao < ?
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, leitorId);
            comando.setString(2, LocalDate.now().toString());

            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1) > 0;
            }
        }
    }

    public int devolver(int emprestimoId) throws SQLException {
        String buscarExemplar = """
            SELECT exemplar_id
            FROM emprestimo
            WHERE id = ? AND data_devolucao IS NULL
            """;

        String atualizarEmprestimo = """
            UPDATE emprestimo
            SET data_devolucao = ?
            WHERE id = ? AND data_devolucao IS NULL
            """;

        try (Connection conexao = Conexao.conectar()) {
            conexao.setAutoCommit(false);

            try {
                int exemplarId;

                try (PreparedStatement comando =
                             conexao.prepareStatement(buscarExemplar)) {
                    comando.setInt(1, emprestimoId);

                    try (ResultSet resultado = comando.executeQuery()) {
                        if (!resultado.next()) {
                            throw new SQLException(
                                    "Empréstimo não encontrado ou já devolvido.");
                        }

                        exemplarId = resultado.getInt("exemplar_id");
                    }
                }

                try (PreparedStatement comando =
                             conexao.prepareStatement(atualizarEmprestimo)) {
                    comando.setString(1, LocalDate.now().toString());
                    comando.setInt(2, emprestimoId);
                    comando.executeUpdate();
                }

                try (PreparedStatement comando = conexao.prepareStatement(
                        "UPDATE exemplar SET status = 'DISPONIVEL' WHERE id = ?")) {
                    comando.setInt(1, exemplarId);
                    comando.executeUpdate();
                }

                conexao.commit();
                return exemplarId;

            } catch (SQLException erro) {
                conexao.rollback();
                throw erro;
            }
        }
    }

    private int obterUltimoId(Connection conexao) throws SQLException {
        try (Statement comando = conexao.createStatement();
             ResultSet resultado =
                     comando.executeQuery("SELECT last_insert_rowid()")) {
            resultado.next();
            return resultado.getInt(1);
        }
    }

    private Emprestimo mapear(ResultSet resultado) throws SQLException {
        LocalDate dataEmprestimo =
                LocalDate.parse(resultado.getString("data_emprestimo"));

        Emprestimo emprestimo = new Emprestimo(
                resultado.getInt("id"),
                resultado.getInt("exemplar_id"),
                resultado.getInt("leitor_id"),
                resultado.getInt("funcionario_id"),
                dataEmprestimo
        );

        String devolucao = resultado.getString("data_devolucao");
        if (devolucao != null) {
            emprestimo.registrarDevolucao(LocalDate.parse(devolucao));
        }

        return emprestimo;
    }
    public int cadastrarDeReserva(
        Emprestimo emprestimo, int reservaId) throws SQLException {
    try (Connection conexao = Conexao.conectar()) {
        conexao.setAutoCommit(false);

        try {
            String concluirReserva = """
                UPDATE reserva
                SET status = 'CONCLUIDA'
                WHERE id = ?
                  AND leitor_id = ?
                  AND exemplar_id = ?
                  AND status = 'DISPONIVEL_PARA_RETIRADA'
                  AND data_limite_retirada >= ?
                """;

            try (PreparedStatement comando =
                         conexao.prepareStatement(concluirReserva)) {
                comando.setInt(1, reservaId);
                comando.setInt(2, emprestimo.getLeitorId());
                comando.setInt(3, emprestimo.getExemplarId());
                comando.setString(4, LocalDate.now().toString());

                if (comando.executeUpdate() != 1) {
                    throw new SQLException(
                            "A reserva não está pronta ou o prazo expirou.");
                }
            }

            try (PreparedStatement comando = conexao.prepareStatement("""
                    UPDATE exemplar
                    SET status = 'EMPRESTADO'
                    WHERE id = ? AND status = 'RESERVADO'
                    """)) {
                comando.setInt(1, emprestimo.getExemplarId());

                if (comando.executeUpdate() != 1) {
                    throw new SQLException(
                            "O exemplar reservado não está disponível.");
                }
            }

            try (PreparedStatement comando = conexao.prepareStatement("""
                    INSERT INTO emprestimo (
                        exemplar_id,
                        leitor_id,
                        funcionario_id,
                        data_emprestimo,
                        data_prevista_devolucao
                    )
                    VALUES (?, ?, ?, ?, ?)
                    """)) {
                comando.setInt(1, emprestimo.getExemplarId());
                comando.setInt(2, emprestimo.getLeitorId());
                comando.setInt(3, emprestimo.getFuncionarioId());
                comando.setString(
                        4, emprestimo.getDataEmprestimo().toString());
                comando.setString(
                        5, emprestimo.getDataPrevistaDevolucao().toString());
                comando.executeUpdate();
            }

            int id = obterUltimoId(conexao);
            conexao.commit();
            return id;

        } catch (SQLException erro) {
            conexao.rollback();
            throw erro;
        }
    }
}
}