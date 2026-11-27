public class Livro {

    private int id;
    private String titulo;
    private String autor;
    private int ano;
    private boolean disponibilidade; //tipo boolean por que vamos trabalhar com 
    //a logica de consulta, sendo verdadeiro ou falso, se o livro está disponível ou não.

    // Abaixo foi criado o construtor, que serve para quando criarmos um objeto
    //da classe livro, vamos ter que obrigatóriamente preencher todos os atributos
    //dos livros.
    public Livro(int id, String titulo, String autor, int ano) {
        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.disponibilidade = true; //tiramos o boolean do construtor, pois quando
        //criarmos um livro, ele sempre vai estar disponível.
    }
    
    //Abaixo defini os metodos getters e setters vão permitir consultar e alterar 
    // os dados de livro mas sem acessa-los diretamente. Get faz a consulta do valor e 
    // set vai realizar a alteração ou definição do valor sobre um atributo.

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getTitulo() {
        return titulo;
    }
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }
    public String getAutor() {
        return autor;
    }
    public void setAutor(String autor) {
        this.autor = autor;
    }
    public int getAno() {
        return ano;
    }
    public void setAno(int ano) {
        this.ano = ano;
    }
    public boolean getDisponibilidade() {
        return disponibilidade;
    }
    public void setDisponibilidade(boolean disponibilidade) {
        this.disponibilidade = disponibilidade;
    }
    @Override 
    public String toString() {
        return "Livro [id=" + id + ", titulo=" + titulo + ", autor=" + autor + ", ano=" + ano + ", disponibilidade="
                + disponibilidade + "]";
    }
    //Criamos o metodo toString para quando chamarmos por ele, termos acesso
    //a todas as informações do livro. Vai retornar as informações dessa classe 
    
}
