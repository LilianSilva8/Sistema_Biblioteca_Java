package model;

public class Leitor {
    private int id;
    private String nome;
    private String contato;
    private boolean ativo;

    public Leitor(int id, String nome, String contato) {
        this.id = id;
        this.nome = nome;
        this.contato = contato;
        this.ativo = true;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getContato() {
        return contato;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    @Override
    public String toString() {
        return id + " - " + nome + " | " + contato
                + " | " + (ativo ? "Ativo" : "Inativo");
    }
}