package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Reserva;

public class ReservaDAO {

    public int cadastrar(Reserva reserva) throws SQLException {
        String sql = """
            INSERT INTO reserva (
                obra_id, leitor_id, data_reserva, status
            )
            VALUES (?, ?, ?, 'AGUARDANDO')
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {

            comando.setInt(1, reserva.getObraId());
            comando.setInt(2, reserva.getLeitorId());
            comando.setString(3, reserva.getDataReserva().toString());
            comando.executeUpdate();

            try (Statement consulta = conexao.createStatement();
                 ResultSet resultado = consulta.executeQuery(
                         "SELECT last_insert_rowid()")) {

                if (resultado.next()) {
                    return resultado.getInt(1);
                }
            }
        }

        throw new SQLException("Não foi possível obter o ID da reserva.");
    }

    public int contarAtivasPorLeitor(int leitorId) throws SQLException {
        String sql = """
            SELECT COUNT(*)
            FROM reserva
            WHERE leitor_id = ?
              AND status IN ('AGUARDANDO', 'DISPONIVEL_PARA_RETIRADA')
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

    public boolean possuiAtivaParaLeitorEObra(
            int leitorId, int obraId) throws SQLException {
        String sql = """
            SELECT COUNT(*)
            FROM reserva
            WHERE leitor_id = ?
              AND obra_id = ?
              AND status IN ('AGUARDANDO', 'DISPONIVEL_PARA_RETIRADA')
            """;

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, leitorId);
            comando.setInt(2, obraId);

            try (ResultSet resultado = comando.executeQuery()) {
                resultado.next();
                return resultado.getInt(1) > 0;
            }
        }
    }

    public List<Reserva> listarPorLeitor(int leitorId) throws SQLException {
        String sql = """
            SELECT id, obra_id, leitor_id, exemplar_id, data_reserva,
                   data_limite_retirada, status
            FROM reserva
            WHERE leitor_id = ?
            ORDER BY data_reserva, id
            """;

        List<Reserva> reservas = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, leitorId);

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    reservas.add(mapear(resultado));
                }
            }
        }

        return reservas;
    }

    public List<Reserva> listarFilaPorObra(int obraId) throws SQLException {
        String sql = """
            SELECT id, obra_id, leitor_id, exemplar_id, data_reserva,
                   data_limite_retirada, status
            FROM reserva
            WHERE obra_id = ?
              AND status IN ('AGUARDANDO', 'DISPONIVEL_PARA_RETIRADA')
            ORDER BY data_reserva, id
            """;

        List<Reserva> reservas = new ArrayList<>();

        try (Connection conexao = Conexao.conectar();
             PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setInt(1, obraId);

            try (ResultSet resultado = comando.executeQuery()) {
                while (resultado.next()) {
                    reservas.add(mapear(resultado));
                }
            }
        }

        return reservas;
    }

    private Reserva mapear(ResultSet resultado) throws SQLException {
        Reserva reserva = new Reserva(
                resultado.getInt("id"),
                resultado.getInt("obra_id"),
                resultado.getInt("leitor_id"),
                LocalDate.parse(resultado.getString("data_reserva"))
        );

        int exemplarId = resultado.getInt("exemplar_id");
        if (!resultado.wasNull()) {
            reserva.setExemplarId(exemplarId);
        }

        String limite = resultado.getString("data_limite_retirada");
        if (limite != null) {
            reserva.setDataLimiteRetirada(LocalDate.parse(limite));
        }

        reserva.setStatus(resultado.getString("status"));
        return reserva;
    }
        public void atribuirProximo(int obraId, int exemplarId)
        throws SQLException {
    try (Connection conexao = Conexao.conectar()) {
        conexao.setAutoCommit(false);

        try {
            atribuirProximo(conexao, obraId, exemplarId);
            conexao.commit();

        } catch (SQLException erro) {
            conexao.rollback();
            throw erro;
        }
    }
}

public void processarExpiradas() throws SQLException {
    String buscar = """
        SELECT id, obra_id, exemplar_id
        FROM reserva
        WHERE status = 'DISPONIVEL_PARA_RETIRADA'
          AND data_limite_retirada < ?
          AND exemplar_id IS NOT NULL
        """;

    try (Connection conexao = Conexao.conectar()) {
        conexao.setAutoCommit(false);

        try {
            List<int[]> expiradas = new ArrayList<>();

            try (PreparedStatement comando =
                         conexao.prepareStatement(buscar)) {
                comando.setString(1, LocalDate.now().toString());

                try (ResultSet resultado = comando.executeQuery()) {
                    while (resultado.next()) {
                        expiradas.add(new int[]{
                                resultado.getInt("id"),
                                resultado.getInt("obra_id"),
                                resultado.getInt("exemplar_id")
                        });
                    }
                }
            }

            for (int[] reserva : expiradas) {
                try (PreparedStatement comando =
                             conexao.prepareStatement("""
                                 UPDATE reserva
                                 SET status = 'EXPIRADA'
                                 WHERE id = ?
                                 """)) {
                    comando.setInt(1, reserva[0]);
                    comando.executeUpdate();
                }

                try (PreparedStatement comando =
                             conexao.prepareStatement("""
                                 UPDATE exemplar
                                 SET status = 'DISPONIVEL'
                                 WHERE id = ?
                                 """)) {
                    comando.setInt(1, reserva[2]);
                    comando.executeUpdate();
                }

                atribuirProximo(conexao, reserva[1], reserva[2]);
            }

            conexao.commit();

        } catch (SQLException erro) {
            conexao.rollback();
            throw erro;
        }
    }
}

    private void atribuirProximo(
        Connection conexao, int obraId, int exemplarId)
        throws SQLException {
    String buscarProximo = """
        SELECT id
        FROM reserva
        WHERE obra_id = ? AND status = 'AGUARDANDO'
        ORDER BY data_reserva, id
        LIMIT 1
        """;

    int reservaId;

    try (PreparedStatement comando =
                 conexao.prepareStatement(buscarProximo)) {
        comando.setInt(1, obraId);

        try (ResultSet resultado = comando.executeQuery()) {
            if (!resultado.next()) {
                return;
            }

            reservaId = resultado.getInt("id");
        }
    }

    try (PreparedStatement comando = conexao.prepareStatement("""
            UPDATE exemplar
            SET status = 'RESERVADO'
            WHERE id = ? AND status = 'DISPONIVEL'
            """)) {
        comando.setInt(1, exemplarId);

        if (comando.executeUpdate() != 1) {
            throw new SQLException("O exemplar não está disponível.");
        }
    }

    try (PreparedStatement comando = conexao.prepareStatement("""
            UPDATE reserva
            SET exemplar_id = ?,
                data_limite_retirada = ?,
                status = 'DISPONIVEL_PARA_RETIRADA'
            WHERE id = ? AND status = 'AGUARDANDO'
            """)) {
        comando.setInt(1, exemplarId);
        comando.setString(2, LocalDate.now().plusDays(3).toString());
        comando.setInt(3, reservaId);

        if (comando.executeUpdate() != 1) {
            throw new SQLException("Não foi possível avançar a fila.");
        }
    }
}
    public Reserva buscarPorId(int reservaId) throws SQLException {
    String sql = """
        SELECT id, obra_id, leitor_id, exemplar_id, data_reserva,
               data_limite_retirada, status
        FROM reserva
        WHERE id = ?
        """;

    try (Connection conexao = Conexao.conectar();
         PreparedStatement comando = conexao.prepareStatement(sql)) {
        comando.setInt(1, reservaId);

        try (ResultSet resultado = comando.executeQuery()) {
            if (resultado.next()) {
                return mapear(resultado);
            }
        }
    }

    return null;
}
}