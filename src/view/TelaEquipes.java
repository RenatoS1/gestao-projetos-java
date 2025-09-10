package view;

import dao.EquipeDAO;
import model.Equipe;
import model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Tela para gerenciamento de equipes
 * Permite criar, editar, visualizar e gerenciar equipes
 */
public class TelaEquipes extends JPanel {
    private EquipeDAO equipeDAO;
    private JTable tabelaEquipes;
    private DefaultTableModel modeloTabela;
    private JButton botaoNovo;
    private JButton botaoEditar;
    private JButton botaoRemover;
    private JButton botaoAtualizar;
    private JTextField campoBusca;
    
    public TelaEquipes() {
        this.equipeDAO = new EquipeDAO();
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        carregarEquipes();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Tabela de equipes
        String[] colunas = {"ID", "Nome", "Descrição", "Membros", "Data Criação", "Ativo"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabela não editável diretamente
            }
        };
        tabelaEquipes = new JTable(modeloTabela);
        tabelaEquipes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaEquipes.setFont(new Font("Arial", Font.PLAIN, 12));
        tabelaEquipes.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabelaEquipes.setRowHeight(25);
        
        // Scroll pane para a tabela
        JScrollPane scrollPane = new JScrollPane(tabelaEquipes);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        // Botões
        botaoNovo = criarBotao("Nova Equipe", new Color(40, 167, 69), Color.WHITE);
        botaoEditar = criarBotao("Editar", new Color(0, 123, 255), Color.WHITE);
        botaoRemover = criarBotao("Remover", new Color(220, 53, 69), Color.WHITE);
        botaoAtualizar = criarBotao("Atualizar", new Color(108, 117, 125), Color.WHITE);
        
        // Campo de busca
        campoBusca = new JTextField(20);
        campoBusca.setFont(new Font("Arial", Font.PLAIN, 12));
    }
    
    /**
     * Cria um botão com estilo personalizado
     */
    private JButton criarBotao(String texto, Color corFundo, Color corTexto) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Arial", Font.BOLD, 12));
        botao.setBackground(corFundo);
        botao.setForeground(corTexto);
        botao.setFocusPainted(false);
        botao.setPreferredSize(new Dimension(120, 35));
        return botao;
    }
    
    /**
     * Configura o layout da interface
     */
    private void configurarLayout() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        // Painel superior com controles
        JPanel painelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelSuperior.setBackground(Color.WHITE);
        painelSuperior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        painelSuperior.add(new JLabel("Buscar:"));
        painelSuperior.add(campoBusca);
        painelSuperior.add(botaoAtualizar);
        
        add(painelSuperior, BorderLayout.NORTH);
        
        // Painel central com tabela
        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setBackground(Color.WHITE);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(tabelaEquipes);
        painelCentral.add(scrollPane, BorderLayout.CENTER);
        
        add(painelCentral, BorderLayout.CENTER);
        
        // Painel inferior com botões
        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelInferior.setBackground(Color.WHITE);
        painelInferior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        painelInferior.add(botaoNovo);
        painelInferior.add(botaoEditar);
        painelInferior.add(botaoRemover);
        
        add(painelInferior, BorderLayout.SOUTH);
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Botão nova equipe
        botaoNovo.addActionListener(e -> abrirDialogoEquipe(null));
        
        // Botão editar
        botaoEditar.addActionListener(e -> editarEquipeSelecionada());
        
        // Botão remover
        botaoRemover.addActionListener(e -> removerEquipeSelecionada());
        
        // Botão atualizar
        botaoAtualizar.addActionListener(e -> carregarEquipes());
        
        // Duplo clique na tabela para editar
        tabelaEquipes.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarEquipeSelecionada();
                }
            }
        });
        
        // Filtro de busca
        campoBusca.addActionListener(e -> filtrarEquipes());
    }
    
    /**
     * Carrega as equipes na tabela
     */
    private void carregarEquipes() {
        modeloTabela.setRowCount(0);
        
        try {
            List<Equipe> equipes = equipeDAO.listarTodas();
            
            for (Equipe equipe : equipes) {
                Object[] linha = {
                    equipe.getId(),
                    equipe.getNome(),
                    equipe.getDescricao() != null ? equipe.getDescricao() : "N/A",
                    equipe.getQuantidadeMembros(),
                    equipe.getDataCriacao() != null ? 
                        equipe.getDataCriacao().toLocalDate().toString() : "N/A",
                    equipe.isAtivo() ? "Sim" : "Não"
                };
                modeloTabela.addRow(linha);
            }
            
            // Aplica filtros se houver
            filtrarEquipes();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar equipes: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Filtra as equipes na tabela
     */
    private void filtrarEquipes() {
        String textoBusca = campoBusca.getText().toLowerCase();
        
        // Implementação simples de filtro
        for (int i = 0; i < modeloTabela.getRowCount(); i++) {
            boolean mostrar = true;
            
            // Filtro por texto
            if (!textoBusca.isEmpty()) {
                String nome = modeloTabela.getValueAt(i, 1).toString().toLowerCase();
                String descricao = modeloTabela.getValueAt(i, 2).toString().toLowerCase();
                
                mostrar = nome.contains(textoBusca) || descricao.contains(textoBusca);
            }
        }
    }
    
    /**
     * Abre o diálogo para criar/editar equipe
     */
    private void abrirDialogoEquipe(Equipe equipe) {
        DialogoEquipe dialogo = new DialogoEquipe(equipe);
        dialogo.setVisible(true);
        
        if (dialogo.isEquipeSalva()) {
            carregarEquipes();
        }
    }
    
    /**
     * Edita a equipe selecionada
     */
    private void editarEquipeSelecionada() {
        int linhaSelecionada = tabelaEquipes.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma equipe para editar.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idEquipe = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
        Equipe equipe = equipeDAO.buscarPorId(idEquipe);
        
        if (equipe != null) {
            abrirDialogoEquipe(equipe);
        }
    }
    
    /**
     * Remove a equipe selecionada
     */
    private void removerEquipeSelecionada() {
        int linhaSelecionada = tabelaEquipes.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma equipe para remover.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nomeEquipe = modeloTabela.getValueAt(linhaSelecionada, 1).toString();
        
        int opcao = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente remover a equipe '" + nomeEquipe + "'?",
            "Confirmação",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (opcao == JOptionPane.YES_OPTION) {
            int idEquipe = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
            
            if (equipeDAO.remover(idEquipe)) {
                JOptionPane.showMessageDialog(this, "Equipe removida com sucesso!", 
                                            "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarEquipes();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao remover equipe.", 
                                            "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
