package model;

import java.time.LocalDate;

public class Emprestimo {
    private int id;
    private int exemplarId;
    private int leitorId;
    private int funcionarioId;
    private LocalDate dataEmprestimo;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;

    public Emprestimo(
            int id,
            int exemplarId,
            int leitorId,
            int funcionarioId,
            LocalDate dataEmprestimo) {
        this.id = id;
        this.exemplarId = exemplarId;
        this.leitorId = leitorId;
        this.funcionarioId = funcionarioId;
        this.dataEmprestimo = dataEmprestimo;
        this.dataPrevistaDevolucao = dataEmprestimo.plusDays(15);
        this.dataDevolucao = null;
    }

    public int getId() {
        return id;
    }

    public int getExemplarId() {
        return exemplarId;
    }

    public int getLeitorId() {
        return leitorId;
    }

    public int getFuncionarioId() {
        return funcionarioId;
    }

    public LocalDate getDataEmprestimo() {
        return dataEmprestimo;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public boolean estaAtivo() {
        return dataDevolucao == null;
    }

    public boolean estaAtrasado() {
        return estaAtivo()
                && LocalDate.now().isAfter(dataPrevistaDevolucao);
    }

    public void registrarDevolucao(LocalDate dataDevolucao) {
        this.dataDevolucao = dataDevolucao;
    }
}