package model;

public class Exemplar {
    private int id;
    private int obraId;
    private StatusExemplar status;

    public Exemplar(int id, int obraId) {
        this.id = id;
        this.obraId = obraId;
        this.status = StatusExemplar.DISPONIVEL;
    }

    public int getId() {
        return id;
    }

    public int getObraId() {
        return obraId;
    }

    public StatusExemplar getStatus() {
        return status;
    }

    public void setStatus(StatusExemplar status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Exemplar " + id + " | Obra " + obraId + " | " + status;
    }
}