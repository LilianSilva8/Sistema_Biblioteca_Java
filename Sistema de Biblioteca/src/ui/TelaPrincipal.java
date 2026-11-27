package ui;

import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Obra;
import service.BibliotecaService;

public class TelaPrincipal extends JFrame {
    private final BibliotecaService service = new BibliotecaService();

    private final JTextField campoTitulo = new JTextField();
    private final JTextField campoAutor = new JTextField();
    private final JTextField campoAno = new JTextField();

    private final DefaultTableModel modeloTabela =
            new DefaultTableModel(
                    new Object[]{"ID", "Título", "Autor", "Ano", "Cópias"}, 0) {
                @Override
                public boolean isCellEditable(int linha, int coluna) {
                    return false;
                }
            };

    private final JTable tabela = new JTable(modeloTabela);

    public TelaPrincipal() {
        setTitle("Sistema de Biblioteca");
        setSize(750, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Título:"));
        formulario.add(campoTitulo);

        formulario.add(new JLabel("Autor:"));
        formulario.add(campoAutor);

        formulario.add(new JLabel("Ano:"));
        formulario.add(campoAno);

        JButton botaoCadastrar = new JButton("Cadastrar obra");
        JButton botaoAtualizar = new JButton("Atualizar lista");
        JButton botaoAdicionarExemplar =
                new JButton("Adicionar cópia à obra selecionada");
        JButton botaoLeitores = new JButton("Gerenciar leitores");
        JButton botaoFuncionarios = new JButton("Gerenciar funcionários");
        JButton botaoEmprestimos = new JButton("Gerenciar empréstimos");
        JButton botaoReservas = new JButton("Gerenciar reservas");

        formulario.add(botaoCadastrar);
        formulario.add(botaoAtualizar);

        formulario.add(new JLabel("Selecione uma obra na tabela:"));
        formulario.add(botaoAdicionarExemplar);

        add(formulario, java.awt.BorderLayout.NORTH);
        add(new JScrollPane(tabela), java.awt.BorderLayout.CENTER);

        formulario.add(new JLabel("Cadastros de Leitores:"));
        formulario.add(botaoLeitores);

        formulario.add(new JLabel("Cadastros de Funcionários:"));
        formulario.add(botaoFuncionarios);

        formulario.add(new JLabel("Empréstimos:"));
        formulario.add(botaoEmprestimos);

        formulario.add(new JLabel("Reservas:"));
        formulario.add(botaoReservas);

        botaoCadastrar.addActionListener(evento -> cadastrarObra());
        botaoAtualizar.addActionListener(evento -> carregarObras());
        botaoAdicionarExemplar.addActionListener(
                evento -> cadastrarExemplar());
        botaoLeitores.addActionListener(
                evento -> new TelaLeitores().setVisible(true));
        botaoFuncionarios.addActionListener(
                evento -> new TelaFuncionarios().setVisible(true));
        botaoEmprestimos.addActionListener(
                evento -> new TelaEmprestimos().setVisible(true));
        botaoReservas.addActionListener(
                evento -> new TelaReservas().setVisible(true));
        carregarObras();
    }

    private void cadastrarObra() {
        try {
            int ano = Integer.parseInt(campoAno.getText().trim());

            int id = service.cadastrarObra(
                    campoTitulo.getText(),
                    campoAutor.getText(),
                    ano
            );

            JOptionPane.showMessageDialog(
                    this, "Obra cadastrada. ID: " + id);

            campoTitulo.setText("");
            campoAutor.setText("");
            campoAno.setText("");

            carregarObras();

        } catch (NumberFormatException erro) {
            JOptionPane.showMessageDialog(
                    this, "Digite um ano válido.");

        } catch (IllegalArgumentException | SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao cadastrar",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cadastrarExemplar() {
        int linha = tabela.getSelectedRow();

        if (linha < 0) {
            JOptionPane.showMessageDialog(
                    this, "Selecione uma obra na tabela.");
            return;
        }

        int obraId = ((Number) modeloTabela.getValueAt(linha, 0)).intValue();

        try {
            int exemplarId = service.cadastrarExemplar(obraId);

            JOptionPane.showMessageDialog(
                    this, "Cópia cadastrada. ID: " + exemplarId);

            carregarObras();

        } catch (IllegalArgumentException | SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao cadastrar cópia",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void carregarObras() {
        try {
            List<Obra> obras = service.listarObras();
            modeloTabela.setRowCount(0);

            for (Obra obra : obras) {
                int quantidade = service.contarExemplaresDaObra(obra.getId());

                modeloTabela.addRow(new Object[]{
                        obra.getId(),
                        obra.getTitulo(),
                        obra.getAutor(),
                        obra.getAno(),
                        quantidade
                });
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao carregar obras",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}