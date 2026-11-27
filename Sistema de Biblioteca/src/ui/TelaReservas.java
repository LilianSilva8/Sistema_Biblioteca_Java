package ui;

import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Funcionario;
import model.Leitor;
import model.Obra;
import model.Reserva;
import service.BibliotecaService;

public class TelaReservas extends JFrame {
    private final BibliotecaService service = new BibliotecaService();

    private final JComboBox<Obra> comboObras = new JComboBox<>();
    private final JComboBox<Leitor> comboLeitores = new JComboBox<>();
    private final JComboBox<Funcionario> comboFuncionarios =
            new JComboBox<>();

    private final DefaultTableModel modeloTabela =
            new DefaultTableModel(
                    new Object[]{
                            "Posição", "Reserva", "Leitor",
                            "Data", "Status", "Retirar até"
                    }, 0) {
                @Override
                public boolean isCellEditable(int linha, int coluna) {
                    return false;
                }
            };

    private final JTable tabela = new JTable(modeloTabela);

    public TelaReservas() {
        setTitle("Reservas");
        setSize(800, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Obra:"));
        formulario.add(comboObras);

        formulario.add(new JLabel("Leitor:"));
        formulario.add(comboLeitores);

        formulario.add(new JLabel("Funcionário:"));
        formulario.add(comboFuncionarios);

        JButton botaoReservar = new JButton("Entrar na fila");
        JButton botaoAtualizar = new JButton("Atualizar fila");
        JButton botaoRetirar = new JButton("Registrar retirada");

        formulario.add(botaoReservar);
        formulario.add(botaoAtualizar);

        add(formulario, java.awt.BorderLayout.NORTH);
        add(new JScrollPane(tabela), java.awt.BorderLayout.CENTER);
        add(botaoRetirar, java.awt.BorderLayout.SOUTH);

        botaoReservar.addActionListener(evento -> cadastrarReserva());
        botaoAtualizar.addActionListener(evento -> carregarFila());
        botaoRetirar.addActionListener(evento -> retirarReserva());

        carregarOpcoes();
        comboObras.addActionListener(evento -> carregarFila());
        carregarFila();
    }

    private void carregarOpcoes() {
        try {
            comboObras.removeAllItems();
            for (Obra obra : service.listarObras()) {
                comboObras.addItem(obra);
            }

            comboLeitores.removeAllItems();
            for (Leitor leitor : service.listarLeitores()) {
                comboLeitores.addItem(leitor);
            }

            comboFuncionarios.removeAllItems();
            for (Funcionario funcionario : service.listarFuncionarios()) {
                comboFuncionarios.addItem(funcionario);
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao carregar opções",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cadastrarReserva() {
        Obra obra = (Obra) comboObras.getSelectedItem();
        Leitor leitor = (Leitor) comboLeitores.getSelectedItem();

        if (obra == null || leitor == null) {
            JOptionPane.showMessageDialog(
                    this, "Selecione uma obra e um leitor.");
            return;
        }

        try {
            int id = service.cadastrarReserva(
                    obra.getId(), leitor.getId());

            JOptionPane.showMessageDialog(
                    this, "Reserva registrada. ID: " + id);

            carregarFila();

        } catch (IllegalArgumentException | SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao reservar",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void retirarReserva() {
        int linha = tabela.getSelectedRow();
        Funcionario funcionario =
                (Funcionario) comboFuncionarios.getSelectedItem();

        if (linha < 0 || funcionario == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecione uma reserva e um funcionário."
            );
            return;
        }

        int reservaId =
                ((Number) modeloTabela.getValueAt(linha, 1)).intValue();

        try {
            int emprestimoId = service.retirarReserva(
                    reservaId, funcionario.getId());

            JOptionPane.showMessageDialog(
                    this,
                    "Retirada registrada como empréstimo. ID: "
                            + emprestimoId);

            carregarFila();

        } catch (IllegalArgumentException | SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao registrar retirada",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void carregarFila() {
        Obra obra = (Obra) comboObras.getSelectedItem();
        modeloTabela.setRowCount(0);

        if (obra == null) {
            return;
        }

        try {
            List<Reserva> reservas =
                    service.listarFilaDaObra(obra.getId());

            int posicao = 1;
            for (Reserva reserva : reservas) {
                modeloTabela.addRow(new Object[]{
                        posicao++,
                        reserva.getId(),
                        reserva.getLeitorId(),
                        reserva.getDataReserva(),
                        reserva.getStatus(),
                        reserva.getDataLimiteRetirada()
                });
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao carregar fila",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}