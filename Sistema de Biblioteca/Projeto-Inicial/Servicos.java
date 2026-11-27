import java.util.ArrayList;
import java.util.Scanner;


public class Servicos {

    Scanner scanner = new Scanner(System.in);

    public int opcao(){  //Vamos printar as opções do menu para o usuário.
        System.out.println("Digite a opção desejada: ");
        System.out.println("1 - Cadastrar livro");
        System.out.println("2 - Listar livros");
        System.out.println("3 - Emprestimo de livro");
        System.out.println("4 - Devolução de livro");
        System.out.println("5 - Excluir livro");
        System.out.println("6 - Encerrar programa");
        int opcao = scanner.nextInt(); // criando uma variavel para armazenar a opção que o
        //usuario digitar.
        scanner.nextLine(); //limpa o buffer, consumindo uma linha.
        return opcao; // o que o usuário digitar aqui, vai ser retornado
        //para o main.
    }  
    public Livro cadastrarLivro(int id){
        System.out.println("Digite o título do livro: ");
        String titulo = scanner.nextLine();
        System.out.println("Digite o autor do livro: ");
        String autor = scanner.nextLine();
        System.out.println("Digite o ano de publicação do livro: ");
        int ano = scanner.nextInt();
        Livro livro = new Livro(id, titulo, autor, ano); //criando um objeto livro
        System.out.println();
        System.out.println("Livro cadastrado com sucesso!");
        return livro; //retornando o objeto livro para o main.
    }

    public void listarLivro(ArrayList<Livro> livros){
        if(livros.isEmpty()){ //verifica se a lista de livros está vazia.
            System.out.println();
            System.out.println("Não há livros cadastrados.");
            System.out.println();
            return;
        }
        System.out.println();
        System.out.println("Lista de Livros: ");
        for (int i = 0; i < livros.size(); i++) {
            System.out.println(livros.get(i).toString()); 
            //chamando o metodo toString da classe livro.
        }
        System.out.println();
    }

    public void emprestarLivro(ArrayList<Livro> livros, int id){
        for (Livro livro : livros) {
            if(livro.getId() == id){ //verifica se o id do livro é igual ao id digitado pelo usuário.
                if(livro.getDisponibilidade()){ //verifica se o livro está disponível.
                    livro.setDisponibilidade(false); //altera a disponibilidade do livro para false.
                    System.out.println();
                    System.out.println("Livro emprestado com sucesso: " + livro.getTitulo());
                    System.out.println();
                }else{
                    System.out.println();
                    System.out.println("Livro indisponível para empréstimo.");
                    System.out.println();
                }
                    return;
                }
            }
            System.out.println();
            System.out.println("Livro com id " + id + " não encontrado.");
            System.out.println();
        } 

    public void devolverLivro(ArrayList<Livro> livros, int id){
        for (Livro livro : livros){
            if (livro.getId() == id){
                if (!livro.getDisponibilidade()){
                        livro.setDisponibilidade(true);
                        System.out.println();
                        System.out.println("Livro devolvido com sucesso:" + livro.getTitulo());
                        System.out.println();
                } else {
                    System.out.println();
                    System.out.println("O livro " + livro.getTitulo() + " não está emprestado.");
                    System.out.println();
                }
                return;
            }
        }
            System.out.println();
            System.out.println("Livro com id " + id + " não encontrado.");
            System.out.println();
    }
    public void removerLivro(ArrayList<Livro> livros, int id){
        for (int i = 0; i < livros.size(); i++) {
            if (livros.get(i).getId() == id) {
                System.out.println();
                System.out.println("Livro removido com sucesso: " + livros.get(i).getTitulo());
                System.out.println();
                livros.remove(i);
                return;
            }
        }
        System.out.println();
        System.out.println("Livro com id " + id + " não encontrado.");
        System.out.println();
    }
}