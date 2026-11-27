package model;

import java.time.LocalDate;

public class Reserva {
    private int id;
    private int obraId;
    private int leitorId;
    private Integer exemplarId;
    private LocalDate dataReserva;
    private LocalDate dataLimiteRetirada;
    private String status;

    public Reserva(int id, int obraId, int leitorId, LocalDate dataReserva) {
        this.id = id;
        this.obraId = obraId;
        this.leitorId = leitorId;
        this.dataReserva = dataReserva;
        this.exemplarId = null;
        this.dataLimiteRetirada = null;
        this.status = "AGUARDANDO";
    }

    public int getId() {
        return id;
    }

    public int getObraId() {
        return obraId;
    }

    public int getLeitorId() {
        return leitorId;
    }

    public Integer getExemplarId() {
        return exemplarId;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }

    public LocalDate getDataLimiteRetirada() {
        return dataLimiteRetirada;
    }

    public String getStatus() {
        return status;
    }

    public void setExemplarId(Integer exemplarId) {
        this.exemplarId = exemplarId;
    }

    public void setDataLimiteRetirada(LocalDate dataLimiteRetirada) {
        this.dataLimiteRetirada = dataLimiteRetirada;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void iniciarPrazoRetirada(LocalDate dataDisponibilizacao) {
        this.dataLimiteRetirada = dataDisponibilizacao.plusDays(3);
        this.status = "DISPONIVEL_PARA_RETIRADA";
    }

    public void marcarComoConcluida() {
        this.status = "CONCLUIDA";
    }

    public void cancelar() {
        this.status = "CANCELADA";
    }

    public void expirar() {
        this.status = "EXPIRADA";
    }
}