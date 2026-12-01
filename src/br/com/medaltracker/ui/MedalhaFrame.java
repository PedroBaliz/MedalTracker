
package br.com.medaltracker.ui;

import br.com.medaltracker.model.CorMedalha;
import br.com.medaltracker.model.Medalha;
import br.com.medaltracker.service.MedalhaService;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.io.IOException;

public class MedalhaFrame extends JFrame {

    private static final String[] COLUNAS = {
        "ID", "Ano", "Campeonato", "Categoria", "Cor", "Tipo"
    };

    private final MedalhaService service;

    private final JTextField campoAno = new JTextField(6);
    private final JTextField campoCampeonato = new JTextField(25);
    private final JTextField campoCategoria = new JTextField(25);
    private final JComboBox<CorMedalha> comboCor = new JComboBox<>(CorMedalha.values());
    private final JCheckBox checkIndividualSim = new JCheckBox("Sim", true);
    private final JCheckBox checkIndividualNao = new JCheckBox("Não");

    private final DefaultTableModel modeloTabela = new DefaultTableModel(COLUNAS, 0) {
        @Override
        public boolean isCellEditable(int linha, int coluna) {
            return false;
        }
    };
    private final JTable tabela = new JTable(modeloTabela);
    private final JLabel rotuloPlacar = new JLabel();

    public MedalhaFrame(MedalhaService service) {
        super("MedalTracker");
        this.service = service;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        ((JComponent) getContentPane())
            .setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(criarFormulario(), BorderLayout.NORTH);
        add(criarTabela(), BorderLayout.CENTER);
        add(criarRodape(), BorderLayout.SOUTH);

        atualizarTela();

        pack();
        setMinimumSize(new Dimension(720, 500));
        setLocationRelativeTo(null);
    }

    private JPanel criarFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createTitledBorder("Dados da medalha"));

        adicionarLinha(painel, 0, "Ano:", campoAno);
        adicionarLinha(painel, 1, "Campeonato:", campoCampeonato);
        adicionarLinha(painel, 2, "Categoria:", campoCategoria);
        adicionarLinha(painel, 3, "Cor:", comboCor);
        adicionarLinha(painel, 4, "Prova individual:", criarOpcoesIndividual());

        return painel;
    }

    private JPanel criarOpcoesIndividual() {
        // O ButtonGroup faz as duas caixas funcionarem juntas:
        // marcar "Sim" desmarca "Não" e vice-versa.
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(checkIndividualSim);
        grupo.add(checkIndividualNao);

        JPanel opcoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        opcoes.add(checkIndividualSim);
        opcoes.add(checkIndividualNao);
        return opcoes;
    }

    private void adicionarLinha(JPanel painel, int linha, String rotulo, JComponent campo) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.gridy = linha;

        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.LINE_END;
        painel.add(new JLabel(rotulo), gbc);

        gbc.gridx = 1;
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.weightx = 1.0;
        painel.add(campo, gbc);
    }

    private JScrollPane criarTabela() {
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        tabela.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(60);
        tabela.getColumnModel().getColumn(2).setPreferredWidth(200);
        tabela.getColumnModel().getColumn(3).setPreferredWidth(200);

        tabela.getSelectionModel().addListSelectionListener(evento -> {
            if (!evento.getValueIsAdjusting()) {
                preencherFormulario();
            }
        });

        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setBorder(BorderFactory.createTitledBorder("Medalhas cadastradas"));
        return rolagem;
    }

    private JPanel criarRodape() {
        JButton botaoAdicionar = new JButton("Adicionar");
        JButton botaoAtualizar = new JButton("Atualizar");
        JButton botaoRemover = new JButton("Remover");
        JButton botaoLimpar = new JButton("Limpar");

        botaoAdicionar.addActionListener(evento -> adicionar());
        botaoAtualizar.addActionListener(evento -> atualizar());
        botaoRemover.addActionListener(evento -> remover());
        botaoLimpar.addActionListener(evento -> limparFormulario());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        botoes.add(botaoAdicionar);
        botoes.add(botaoAtualizar);
        botoes.add(botaoRemover);
        botoes.add(botaoLimpar);

        JPanel rodape = new JPanel(new BorderLayout());
        rodape.add(botoes, BorderLayout.WEST);
        rodape.add(rotuloPlacar, BorderLayout.EAST);
        return rodape;
    }

    private void adicionar() {
        try {
            service.cadastrar(
                lerAno(),
                campoCampeonato.getText(),
                campoCategoria.getText(),
                (CorMedalha) comboCor.getSelectedItem(),
                checkIndividualSim.isSelected()
            );

            atualizarTela();
            limparFormulario();
            mostrarMensagem("Medalha cadastrada com sucesso!");
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        } catch (IOException e) {
            mostrarErro("Não foi possível salvar o arquivo: " + e.getMessage());
        }
    }

    private void atualizar() {
        Integer id = idSelecionado();

        if (id == null) {
            mostrarErro("Selecione uma medalha na tabela para atualizar.");
            return;
        }

        try {
            boolean atualizou = service.atualizar(
                id,
                lerAno(),
                campoCampeonato.getText(),
                campoCategoria.getText(),
                (CorMedalha) comboCor.getSelectedItem(),
                checkIndividualSim.isSelected()
            );

            if (atualizou) {
                atualizarTela();
                limparFormulario();
                mostrarMensagem("Medalha atualizada com sucesso!");
            } else {
                mostrarErro("Medalha não encontrada.");
            }
        } catch (IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        } catch (IOException e) {
            mostrarErro("Não foi possível salvar o arquivo: " + e.getMessage());
        }
    }

    private void remover() {
        Integer id = idSelecionado();

        if (id == null) {
            mostrarErro("Selecione uma medalha na tabela para remover.");
            return;
        }

        int resposta = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente remover a medalha de ID " + id + "?",
            "Confirmar remoção",
            JOptionPane.YES_NO_OPTION
        );

        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (service.excluir(id)) {
                atualizarTela();
                limparFormulario();
                mostrarMensagem("Medalha removida com sucesso!");
            } else {
                mostrarErro("Medalha não encontrada.");
            }
        } catch (IOException e) {
            mostrarErro("Não foi possível salvar o arquivo: " + e.getMessage());
        }
    }

    private void preencherFormulario() {
        Integer id = idSelecionado();

        if (id == null) {
            return;
        }

        Medalha medalha = service.buscarPorId(id);

        if (medalha == null) {
            return;
        }

        campoAno.setText(String.valueOf(medalha.getAno()));
        campoCampeonato.setText(medalha.getCampeonato());
        campoCategoria.setText(medalha.getCategoria());
        comboCor.setSelectedItem(medalha.getCor());
        if (medalha.isIndividual()) {
            checkIndividualSim.setSelected(true);
        } else {
            checkIndividualNao.setSelected(true);
        }
    }

    private void atualizarTela() {
        modeloTabela.setRowCount(0);

        for (Medalha medalha : service.listar()) {
            modeloTabela.addRow(new Object[] {
                medalha.getId(),
                medalha.getAno(),
                medalha.getCampeonato(),
                medalha.getCategoria(),
                medalha.getCor(),
                medalha.isIndividual() ? "Individual" : "Equipe"
            });
        }

        int individuais = service.quantidadeIndividuais();
        rotuloPlacar.setText(
            "Ouro: " + service.quantidadePorCor(CorMedalha.OURO)
                + "  |  Prata: " + service.quantidadePorCor(CorMedalha.PRATA)
                + "  |  Bronze: " + service.quantidadePorCor(CorMedalha.BRONZE)
                + "  |  Individual: " + individuais
                + "  |  Equipe: " + (service.quantidade() - individuais)
                + "  |  Total: " + service.quantidade()
        );
    }

    private void limparFormulario() {
        campoAno.setText("");
        campoCampeonato.setText("");
        campoCategoria.setText("");
        comboCor.setSelectedIndex(0);
        checkIndividualSim.setSelected(true);
        tabela.clearSelection();
        campoAno.requestFocusInWindow();
    }

    private Integer idSelecionado() {
        int linha = tabela.getSelectedRow();

        if (linha == -1) {
            return null;
        }

        return (Integer) modeloTabela.getValueAt(linha, 0);
    }

    private int lerAno() {
        try {
            return Integer.parseInt(campoAno.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("O ano deve ser um número inteiro.");
        }
    }

    private void mostrarMensagem(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "MedalTracker",
            JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarErro(String mensagem) {
        JOptionPane.showMessageDialog(this, mensagem, "Atenção",
            JOptionPane.WARNING_MESSAGE);
    }
}
