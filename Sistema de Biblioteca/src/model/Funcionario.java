package model;

public class Funcionario {
    private int id;
    private String nome;
    private String contato;

    public Funcionario(int id, String nome, String contato) {
        this.id = id;
        this.nome = nome;
        this.contato = contato;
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

    @Override
    public String toString() {
        return id + " - " + nome + " | " + contato;
    }
}