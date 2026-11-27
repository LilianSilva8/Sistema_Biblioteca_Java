package ui;

import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Funcionario;
import service.BibliotecaService;

public class TelaFuncionarios extends JFrame {
    private final BibliotecaService service = new BibliotecaService();

    private final JTextField campoNome = new JTextField();
    private final JTextField campoContato = new JTextField();

    private final DefaultTableModel modeloTabela =
            new DefaultTableModel(
                    new Object[]{"ID", "Nome", "Contato"}, 0) {
                @Override
                public boolean isCellEditable(int linha, int coluna) {
                    return false;
                }
            };

    public TelaFuncionarios() {
        setTitle("Cadastro de funcionários");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Contato:"));
        formulario.add(campoContato);

        JButton botaoCadastrar = new JButton("Cadastrar funcionário");
        JButton botaoAtualizar = new JButton("Atualizar lista");

        formulario.add(botaoCadastrar);
        formulario.add(botaoAtualizar);

        JTable tabela = new JTable(modeloTabela);

        add(formulario, java.awt.BorderLayout.NORTH);
        add(new JScrollPane(tabela), java.awt.BorderLayout.CENTER);

        botaoCadastrar.addActionListener(evento -> cadastrarFuncionario());
        botaoAtualizar.addActionListener(evento -> carregarFuncionarios());

        carregarFuncionarios();
    }

    private void cadastrarFuncionario() {
        try {
            int id = service.cadastrarFuncionario(
                    campoNome.getText(),
                    campoContato.getText()
            );

            JOptionPane.showMessageDialog(
                    this, "Funcionário cadastrado. ID: " + id);

            campoNome.setText("");
            campoContato.setText("");
            carregarFuncionarios();

        } catch (IllegalArgumentException | SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao cadastrar funcionário",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void carregarFuncionarios() {
        try {
            List<Funcionario> funcionarios = service.listarFuncionarios();
            modeloTabela.setRowCount(0);

            for (Funcionario funcionario : funcionarios) {
                modeloTabela.addRow(new Object[]{
                        funcionario.getId(),
                        funcionario.getNome(),
                        funcionario.getContato()
                });
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao carregar funcionários",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}