package ui;

import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Leitor;
import service.BibliotecaService;

public class TelaLeitores extends JFrame {
    private final BibliotecaService service = new BibliotecaService();

    private final JTextField campoNome = new JTextField();
    private final JTextField campoContato = new JTextField();

    private final DefaultTableModel modeloTabela =
            new DefaultTableModel(
                    new Object[]{"ID", "Nome", "Contato", "Cadastro"}, 0) {
                @Override
                public boolean isCellEditable(int linha, int coluna) {
                    return false;
                }
            };

    public TelaLeitores() {
        setTitle("Cadastro de leitores");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Nome:"));
        formulario.add(campoNome);
        formulario.add(new JLabel("Contato:"));
        formulario.add(campoContato);

        JButton botaoCadastrar = new JButton("Cadastrar leitor");
        JButton botaoAtualizar = new JButton("Atualizar lista");

        formulario.add(botaoCadastrar);
        formulario.add(botaoAtualizar);

        JTable tabela = new JTable(modeloTabela);

        add(formulario, java.awt.BorderLayout.NORTH);
        add(new JScrollPane(tabela), java.awt.BorderLayout.CENTER);

        botaoCadastrar.addActionListener(evento -> cadastrarLeitor());
        botaoAtualizar.addActionListener(evento -> carregarLeitores());

        carregarLeitores();
    }

    private void cadastrarLeitor() {
        try {
            int id = service.cadastrarLeitor(
                    campoNome.getText(),
                    campoContato.getText()
            );

            JOptionPane.showMessageDialog(
                    this, "Leitor cadastrado. ID: " + id);

            campoNome.setText("");
            campoContato.setText("");
            carregarLeitores();

        } catch (IllegalArgumentException | SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao cadastrar leitor",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void carregarLeitores() {
        try {
            List<Leitor> leitores = service.listarLeitores();
            modeloTabela.setRowCount(0);

            for (Leitor leitor : leitores) {
                modeloTabela.addRow(new Object[]{
                        leitor.getId(),
                        leitor.getNome(),
                        leitor.getContato(),
                        leitor.isAtivo() ? "Ativo" : "Inativo"
                });
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao carregar leitores",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}