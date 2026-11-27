package service;
import java.sql.SQLException;
import java.util.List;
import dao.ObraDAO;
import model.Obra;
import dao.ExemplarDAO;
import model.Exemplar;
import dao.LeitorDAO;
import model.Leitor;
import dao.FuncionarioDAO;
import model.Funcionario;
import java.time.LocalDate;
import dao.EmprestimoDAO;
import model.Emprestimo;
import dao.ReservaDAO;
import model.Reserva;

public class BibliotecaService {
    private final ObraDAO obraDAO = new ObraDAO();
    private final ExemplarDAO exemplarDAO = new ExemplarDAO();
    private final LeitorDAO leitorDAO = new LeitorDAO();
    private final FuncionarioDAO funcionarioDAO = new FuncionarioDAO();
    private final EmprestimoDAO emprestimoDAO = new EmprestimoDAO();
    private final ReservaDAO reservaDAO = new ReservaDAO();

    public int cadastrarObra(String titulo, String autor, int ano)
            throws SQLException {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("Informe o título da obra.");
        }

        if (autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("Informe o autor da obra.");
        }

        if (ano <= 0) {
            throw new IllegalArgumentException("Informe um ano válido.");
        }

        Obra obra = new Obra(0, titulo.trim(), autor.trim(), ano);
        return obraDAO.cadastrar(obra);
    }

    public List<Obra> listarObras() throws SQLException {
        return obraDAO.listarTodos();
    }
    public int cadastrarExemplar(int obraId) throws SQLException {
        if (obraId <= 0) {
            throw new IllegalArgumentException("Selecione uma obra válida.");
        }

        return exemplarDAO.cadastrar(obraId);
    }

    public List<Exemplar> listarExemplaresDaObra(int obraId)
            throws SQLException {
        return exemplarDAO.listarPorObra(obraId);
    }

    public int contarExemplaresDaObra(int obraId) throws SQLException {
    return exemplarDAO.contarPorObra(obraId);
    }
    public int cadastrarLeitor(String nome, String contato)
            throws SQLException {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("Informe o nome do leitor.");
        }

        if (contato == null || contato.isBlank()) {
            throw new IllegalArgumentException("Informe o contato do leitor.");
        }

        Leitor leitor = new Leitor(0, nome.trim(), contato.trim());
        return leitorDAO.cadastrar(leitor);
    }

    public List<Leitor> listarLeitores() throws SQLException {
        List<Leitor> leitores = leitorDAO.listarTodos();

        for (Leitor leitor : leitores) {
        boolean ativo = !emprestimoDAO.possuiAtrasoAtivo(leitor.getId());

        if (leitor.isAtivo() != ativo) {
            leitorDAO.atualizarAtivo(leitor.getId(), ativo);
            leitor.setAtivo(ativo);
        }
    }

    return leitores;
    }

    public int cadastrarFuncionario(String nome, String contato)
        throws SQLException {
    if (nome == null || nome.isBlank()) {
        throw new IllegalArgumentException("Informe o nome do funcionário.");
    }

    if (contato == null || contato.isBlank()) {
        throw new IllegalArgumentException("Informe o contato do funcionário.");
    }

    Funcionario funcionario =
            new Funcionario(0, nome.trim(), contato.trim());

    return funcionarioDAO.cadastrar(funcionario);
    }

    public List<Funcionario> listarFuncionarios() throws SQLException {
        return funcionarioDAO.listarTodos();
    }
    public int cadastrarEmprestimo(
        int exemplarId, int leitorId, int funcionarioId)
        throws SQLException {
    if (exemplarId <= 0 || leitorId <= 0 || funcionarioId <= 0) {
        throw new IllegalArgumentException(
                "Selecione exemplar, leitor e funcionário.");
    }

    boolean leitorExiste = false;
    for (Leitor leitor : leitorDAO.listarTodos()) {
        if (leitor.getId() == leitorId) {
            leitorExiste = true;
            break;
        }
    }
    if (!leitorExiste) {
        throw new IllegalArgumentException("Leitor não encontrado.");
    }

    boolean funcionarioExiste = false;
    for (Funcionario funcionario : funcionarioDAO.listarTodos()) {
        if (funcionario.getId() == funcionarioId) {
            funcionarioExiste = true;
            break;
        }
    }
    if (!funcionarioExiste) {
        throw new IllegalArgumentException("Funcionário não encontrado.");
    }

    boolean possuiAtraso = emprestimoDAO.possuiAtrasoAtivo(leitorId);
    leitorDAO.atualizarAtivo(leitorId, !possuiAtraso);

    if (possuiAtraso) {
        throw new IllegalArgumentException(
                "Leitor inativo: há empréstimo atrasado.");
    }

    if (emprestimoDAO.contarAtivosPorLeitor(leitorId) >= 2) {
        throw new IllegalArgumentException(
                "O leitor já atingiu o limite de 2 empréstimos.");
    }

    Emprestimo emprestimo = new Emprestimo(
            0, exemplarId, leitorId, funcionarioId, LocalDate.now());

    return emprestimoDAO.cadastrar(emprestimo);
    }

    public List<Emprestimo> listarEmprestimosAtivos() throws SQLException {
    return emprestimoDAO.listarAtivos();
    }

     public void devolverEmprestimo(int emprestimoId, int leitorId)
            throws SQLException {
        int exemplarId = emprestimoDAO.devolver(emprestimoId);
        int obraId = exemplarDAO.obterObraId(exemplarId);

        boolean aindaTemAtraso =
                emprestimoDAO.possuiAtrasoAtivo(leitorId);
        leitorDAO.atualizarAtivo(leitorId, !aindaTemAtraso);

        reservaDAO.processarExpiradas();
        reservaDAO.atribuirProximo(obraId, exemplarId);
    }

    public List<Exemplar> listarExemplaresDisponiveis()
            throws SQLException {
        return exemplarDAO.listarDisponiveis();
    }

    public int cadastrarReserva(int obraId, int leitorId)
            throws SQLException {
        reservaDAO.processarExpiradas();

        if (obraId <= 0 || leitorId <= 0) {
            throw new IllegalArgumentException(
                    "Selecione uma obra e um leitor.");
        }

        boolean leitorExiste = false;
        for (Leitor leitor : leitorDAO.listarTodos()) {
            if (leitor.getId() == leitorId) {
                leitorExiste = true;
                break;
            }
        }
        if (!leitorExiste) {
            throw new IllegalArgumentException("Leitor não encontrado.");
        }

        if (reservaDAO.contarAtivasPorLeitor(leitorId) >= 2) {
            throw new IllegalArgumentException(
                    "O leitor já atingiu o limite de 2 reservas.");
        }

        if (reservaDAO.possuiAtivaParaLeitorEObra(leitorId, obraId)) {
            throw new IllegalArgumentException(
                    "Esse leitor já tem uma reserva ativa para essa obra.");
        }

        List<Exemplar> exemplares = exemplarDAO.listarPorObra(obraId);

        if (exemplares.isEmpty()) {
            throw new IllegalArgumentException(
                    "Essa obra não possui exemplares cadastrados.");
        }

        for (Exemplar exemplar : exemplares) {
            if (exemplar.getStatus() == model.StatusExemplar.DISPONIVEL) {
                throw new IllegalArgumentException(
                        "Há um exemplar disponível; faça o empréstimo direto.");
            }
        }

        Reserva reserva = new Reserva(
                0, obraId, leitorId, LocalDate.now());

        return reservaDAO.cadastrar(reserva);
    }

    public List<Reserva> listarReservasDoLeitor(int leitorId)
            throws SQLException {
        reservaDAO.processarExpiradas();
        return reservaDAO.listarPorLeitor(leitorId);
    }

    public List<Reserva> listarFilaDaObra(int obraId)
            throws SQLException {
        reservaDAO.processarExpiradas();
        return reservaDAO.listarFilaPorObra(obraId);
    }
    public int retirarReserva(int reservaId, int funcionarioId)
        throws SQLException {
    reservaDAO.processarExpiradas();

    Reserva reserva = reservaDAO.buscarPorId(reservaId);

    if (reserva == null) {
        throw new IllegalArgumentException("Reserva não encontrada.");
    }

    if (!"DISPONIVEL_PARA_RETIRADA".equals(reserva.getStatus())
            || reserva.getExemplarId() == null) {
        throw new IllegalArgumentException(
                "Essa reserva ainda não está disponível para retirada.");
    }

    Leitor leitorReserva = null;
    for (Leitor leitor : listarLeitores()) {
        if (leitor.getId() == reserva.getLeitorId()) {
            leitorReserva = leitor;
            break;
        }
    }

    if (leitorReserva == null || !leitorReserva.isAtivo()) {
        throw new IllegalArgumentException(
                "O leitor está inativo e não pode fazer empréstimos.");
    }

    boolean funcionarioExiste = false;
    for (Funcionario funcionario : funcionarioDAO.listarTodos()) {
        if (funcionario.getId() == funcionarioId) {
            funcionarioExiste = true;
            break;
        }
    }

    if (!funcionarioExiste) {
        throw new IllegalArgumentException("Funcionário não encontrado.");
    }

    if (emprestimoDAO.contarAtivosPorLeitor(reserva.getLeitorId()) >= 2) {
        throw new IllegalArgumentException(
                "O leitor já atingiu o limite de 2 empréstimos.");
    }

    Emprestimo emprestimo = new Emprestimo(
            0,
            reserva.getExemplarId(),
            reserva.getLeitorId(),
            funcionarioId,
            LocalDate.now()
    );

    return emprestimoDAO.cadastrarDeReserva(emprestimo, reservaId);
}
}