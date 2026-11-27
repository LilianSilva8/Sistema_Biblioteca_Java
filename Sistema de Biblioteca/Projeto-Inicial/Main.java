import java.util.Scanner;
import java.util.ArrayList;
import dao.InicializadorBanco;
import java.sql.SQLException;


import java.util.Scanner;
import java.util.ArrayList;
import java.sql.SQLException;
import dao.InicializadorBanco;

public class Main {
    public static void main(String[] args) {

        try {
            InicializadorBanco.inicializar();
            System.out.println("Banco de dados pronto.");
        } catch (SQLException erro) {
            System.out.println("Não foi possível iniciar o banco: "
                    + erro.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);
        //objeto scanner vai permitir que leia o que está sendo digitado.

        ArrayList<Livro> livros = new ArrayList<>();
        //Arraylist é onde vamos criar uma lista de livros, que vai armazenar
        //todos os livros que forem cadastrados.

        Servicos servicos = new Servicos();

        //DECLARAÇÃO DE VARIAVEIS:
        boolean parar = false; //Criamos a variavel boolean parar dentro de um loop, 
        // que vai controlar o loop do menu. Caso o usuário encerrar o programa, vai
        // trocar o false para o true, e o loop vai parar.
        int id_livro = 1;
        int id;

        do{
            int opcao = servicos.opcao(); //chamando o metodo opcao da classe servicos, 
            // que vai printar o menu para o usuário.

            switch (opcao) {
                case 1:
                    livros.add(servicos.cadastrarLivro(id_livro)); //Função Chama
                    //  o método cadastrarLivro e adiciona o livro retornado à lista.
                    id_livro++; //Para que cada livro cadastrado tenha um id diferente.
                    break;  
                case 2:
                    servicos.listarLivro(livros); //Função chama o método 
                    // listarLivros e passa a lista de livros que está no arraylist.
                    break;
                case 3:
                    System.out.println("Digite o ID do livro que deseja emprestar: ");
                    id = scanner.nextInt();
                    servicos.emprestarLivro(livros, id); //Função chama o método em serviços
                    break;
                case 4:
                    System.out.println("Digite o ID do livro que deseja devolver: ");
                    id = scanner.nextInt();
                    servicos.devolverLivro(livros, id); //Função chama o método em serviços
                    break;
                case 5:
                    System.out.println("Digite o ID do livro que deseja excluir: ");
                    id = scanner.nextInt();
                    servicos.removerLivro(livros, id); //Função chama o método em serviços
                    break;
                case 6:
                    parar = true; //vai encerrar o loop do menu.
                    System.out.println("Programa encerrado.");
                    break;
            }

        }while(!parar);
    }
}