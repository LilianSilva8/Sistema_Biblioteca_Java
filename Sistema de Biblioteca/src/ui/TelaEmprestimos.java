package ui;

import java.awt.Component;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import model.Emprestimo;
import model.Exemplar;
import model.Funcionario;
import model.Leitor;
import model.Obra;
import model.StatusExemplar;
import service.BibliotecaService;

public class TelaEmprestimos extends JFrame {
    private final BibliotecaService service = new BibliotecaService();

    private final JComboBox<Leitor> comboLeitores = new JComboBox<>();
    private final JComboBox<Funcionario> comboFuncionarios = new JComboBox<>();
    private final JComboBox<Exemplar> comboExemplares = new JComboBox<>();

    private final Map<Integer, String> titulosPorExemplar = new HashMap<>();

    private final DefaultTableModel modeloTabela =
            new DefaultTableModel(
                    new Object[]{
                            "Empréstimo", "Obra", "Exemplar", "Leitor",
                            "Funcionário", "Empréstimo em", "Devolução prevista"
                    }, 0) {
                @Override
                public boolean isCellEditable(int linha, int coluna) {
                    return false;
                }
            };

    private final JTable tabela = new JTable(modeloTabela);

    public TelaEmprestimos() {
        setTitle("Empréstimos");
        setSize(950, 500);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel formulario = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));

        formulario.add(new JLabel("Leitor ativo:"));
        formulario.add(comboLeitores);

        formulario.add(new JLabel("Funcionário:"));
        formulario.add(comboFuncionarios);

        formulario.add(new JLabel("Exemplar disponível:"));
        formulario.add(comboExemplares);

        JButton botaoEmprestar = new JButton("Registrar empréstimo");
        JButton botaoAtualizar = new JButton("Atualizar listas");
        JButton botaoDevolver = new JButton("Registrar devolução");

        formulario.add(botaoEmprestar);
        formulario.add(botaoAtualizar);

        add(formulario, java.awt.BorderLayout.NORTH);
        add(new JScrollPane(tabela), java.awt.BorderLayout.CENTER);
        add(botaoDevolver, java.awt.BorderLayout.SOUTH);

        comboExemplares.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> lista,
                    Object valor,
                    int indice,
                    boolean selecionado,
                    boolean foco) {

                JLabel rotulo = (JLabel) super.getListCellRendererComponent(
                        lista, valor, indice, selecionado, foco);

                if (valor instanceof Exemplar) {
                    Exemplar exemplar = (Exemplar) valor;
                    String titulo = titulosPorExemplar.getOrDefault(
                            exemplar.getId(), "Obra " + exemplar.getObraId());

                    rotulo.setText(
                            "Cópia " + exemplar.getId() + " — " + titulo);
                }

                return rotulo;
            }
        });

        botaoEmprestar.addActionListener(evento -> cadastrarEmprestimo());
        botaoAtualizar.addActionListener(evento -> atualizarDados());
        botaoDevolver.addActionListener(evento -> devolverEmprestimo());

        atualizarDados();
    }

    private void atualizarDados() {
        carregarOpcoes();
        carregarEmprestimos();
    }

    private void carregarOpcoes() {
        try {
            comboLeitores.removeAllItems();
            for (Leitor leitor : service.listarLeitores()) {
                if (leitor.isAtivo()) {
                    comboLeitores.addItem(leitor);
                }
            }

            comboFuncionarios.removeAllItems();
            for (Funcionario funcionario : service.listarFuncionarios()) {
                comboFuncionarios.addItem(funcionario);
            }

            comboExemplares.removeAllItems();
            titulosPorExemplar.clear();

            for (Obra obra : service.listarObras()) {
                List<Exemplar> exemplares =
                        service.listarExemplaresDaObra(obra.getId());

                for (Exemplar exemplar : exemplares) {
                    titulosPorExemplar.put(
                            exemplar.getId(), obra.getTitulo());

                    if (exemplar.getStatus() == StatusExemplar.DISPONIVEL) {
                        comboExemplares.addItem(exemplar);
                    }
                }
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

    private void carregarEmprestimos() {
        try {
            List<Emprestimo> emprestimos =
                    service.listarEmprestimosAtivos();

            modeloTabela.setRowCount(0);

            for (Emprestimo emprestimo : emprestimos) {
                String titulo = titulosPorExemplar.getOrDefault(
                        emprestimo.getExemplarId(), "Obra");

                modeloTabela.addRow(new Object[]{
                        emprestimo.getId(),
                        titulo,
                        emprestimo.getExemplarId(),
                        emprestimo.getLeitorId(),
                        emprestimo.getFuncionarioId(),
                        emprestimo.getDataEmprestimo(),
                        emprestimo.getDataPrevistaDevolucao()
                });
            }

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao carregar empréstimos",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cadastrarEmprestimo() {
        Leitor leitor = (Leitor) comboLeitores.getSelectedItem();
        Funcionario funcionario =
                (Funcionario) comboFuncionarios.getSelectedItem();
        Exemplar exemplar = (Exemplar) comboExemplares.getSelectedItem();

        if (leitor == null || funcionario == null || exemplar == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Selecione leitor ativo, funcionário e exemplar disponível."
            );
            return;
        }

        try {
            int id = service.cadastrarEmprestimo(
                    exemplar.getId(),
                    leitor.getId(),
                    funcionario.getId()
            );

            JOptionPane.showMessageDialog(
                    this, "Empréstimo registrado. ID: " + id);

            atualizarDados();

        } catch (IllegalArgumentException | SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao registrar empréstimo",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void devolverEmprestimo() {
        int linha = tabela.getSelectedRow();

        if (linha < 0) {
            JOptionPane.showMessageDialog(
                    this, "Selecione um empréstimo na tabela.");
            return;
        }

        int emprestimoId =
                ((Number) modeloTabela.getValueAt(linha, 0)).intValue();
        int leitorId =
                ((Number) modeloTabela.getValueAt(linha, 3)).intValue();

        try {
            service.devolverEmprestimo(emprestimoId, leitorId);

            JOptionPane.showMessageDialog(
                    this, "Devolução registrada.");

            atualizarDados();

        } catch (SQLException erro) {
            JOptionPane.showMessageDialog(
                    this,
                    erro.getMessage(),
                    "Erro ao registrar devolução",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}