package view;

import dao.ProjetoDAO;
import model.Projeto;
import model.StatusProjeto;
import model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Tela para gerenciamento de projetos
 * Permite criar, editar, visualizar e gerenciar projetos
 */
public class TelaProjetos extends JPanel {
    private Usuario usuarioLogado;
    private ProjetoDAO projetoDAO;
    private JTable tabelaProjetos;
    private DefaultTableModel modeloTabela;
    private JButton botaoNovo;
    private JButton botaoEditar;
    private JButton botaoRemover;
    private JButton botaoAtualizar;
    private JComboBox<StatusProjeto> comboStatus;
    private JTextField campoBusca;
    
    public TelaProjetos(Usuario usuario) {
        this.usuarioLogado = usuario;
        this.projetoDAO = new ProjetoDAO();
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        carregarProjetos();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Tabela de projetos
        String[] colunas = {"ID", "Nome", "Gerente", "Status", "Data Início", "Data Prevista", "Atrasado"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabela não editável diretamente
            }
        };
        tabelaProjetos = new JTable(modeloTabela);
        tabelaProjetos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaProjetos.setFont(new Font("Arial", Font.PLAIN, 12));
        tabelaProjetos.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabelaProjetos.setRowHeight(25);
        
        // Scroll pane para a tabela
        JScrollPane scrollPane = new JScrollPane(tabelaProjetos);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        // Botões
        botaoNovo = criarBotao("Novo Projeto", new Color(40, 167, 69), Color.WHITE);
        botaoEditar = criarBotao("Editar", new Color(0, 123, 255), Color.WHITE);
        botaoRemover = criarBotao("Remover", new Color(220, 53, 69), Color.WHITE);
        botaoAtualizar = criarBotao("Atualizar", new Color(108, 117, 125), Color.WHITE);
        
        // Campo de busca
        campoBusca = new JTextField(20);
        campoBusca.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Combo de status para filtro
        comboStatus = new JComboBox<>();
        comboStatus.addItem(null); // Todos os status
        for (StatusProjeto status : StatusProjeto.values()) {
            comboStatus.addItem(status);
        }
        comboStatus.setFont(new Font("Arial", Font.PLAIN, 12));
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
        painelSuperior.add(new JLabel("Status:"));
        painelSuperior.add(comboStatus);
        painelSuperior.add(botaoAtualizar);
        
        add(painelSuperior, BorderLayout.NORTH);
        
        // Painel central com tabela
        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setBackground(Color.WHITE);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(tabelaProjetos);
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
        // Botão novo projeto
        botaoNovo.addActionListener(e -> abrirDialogoProjeto(null));
        
        // Botão editar
        botaoEditar.addActionListener(e -> editarProjetoSelecionado());
        
        // Botão remover
        botaoRemover.addActionListener(e -> removerProjetoSelecionado());
        
        // Botão atualizar
        botaoAtualizar.addActionListener(e -> carregarProjetos());
        
        // Duplo clique na tabela para editar
        tabelaProjetos.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarProjetoSelecionado();
                }
            }
        });
        
        // Filtro de busca
        campoBusca.addActionListener(e -> filtrarProjetos());
        comboStatus.addActionListener(e -> filtrarProjetos());
    }
    
    /**
     * Carrega os projetos na tabela
     */
    private void carregarProjetos() {
        modeloTabela.setRowCount(0);
        
        try {
            List<Projeto> projetos = projetoDAO.listarTodos();
            
            for (Projeto projeto : projetos) {
                Object[] linha = {
                    projeto.getId(),
                    projeto.getNome(),
                    projeto.getGerente() != null ? projeto.getGerente().getNome() : "N/A",
                    projeto.getStatus().getDescricao(),
                    projeto.getDataInicio().toString(),
                    projeto.getDataFimPrevista().toString(),
                    projeto.isAtrasado() ? "Sim" : "Não"
                };
                modeloTabela.addRow(linha);
            }
            
            // Aplica filtros se houver
            filtrarProjetos();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar projetos: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Filtra os projetos na tabela
     */
    private void filtrarProjetos() {
        String textoBusca = campoBusca.getText().toLowerCase();
        StatusProjeto statusSelecionado = (StatusProjeto) comboStatus.getSelectedItem();
        
        // Implementação simples de filtro
        for (int i = 0; i < modeloTabela.getRowCount(); i++) {
            boolean mostrar = true;
            
            // Filtro por texto
            if (!textoBusca.isEmpty()) {
                String nome = modeloTabela.getValueAt(i, 1).toString().toLowerCase();
                String gerente = modeloTabela.getValueAt(i, 2).toString().toLowerCase();
                
                mostrar = nome.contains(textoBusca) || gerente.contains(textoBusca);
            }
            
            // Filtro por status
            if (mostrar && statusSelecionado != null) {
                String statusTabela = modeloTabela.getValueAt(i, 3).toString();
                mostrar = statusTabela.equals(statusSelecionado.getDescricao());
            }
        }
    }
    
    /**
     * Abre o diálogo para criar/editar projeto
     */
    private void abrirDialogoProjeto(Projeto projeto) {
        DialogoProjeto dialogo = new DialogoProjeto(projeto, usuarioLogado);
        dialogo.setVisible(true);
        
        if (dialogo.isProjetoSalvo()) {
            carregarProjetos();
        }
    }
    
    /**
     * Edita o projeto selecionado
     */
    private void editarProjetoSelecionado() {
        int linhaSelecionada = tabelaProjetos.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um projeto para editar.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idProjeto = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
        Projeto projeto = projetoDAO.buscarPorId(idProjeto);
        
        if (projeto != null) {
            abrirDialogoProjeto(projeto);
        }
    }
    
    /**
     * Remove o projeto selecionado
     */
    private void removerProjetoSelecionado() {
        int linhaSelecionada = tabelaProjetos.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um projeto para remover.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nomeProjeto = modeloTabela.getValueAt(linhaSelecionada, 1).toString();
        
        int opcao = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente remover o projeto '" + nomeProjeto + "'?\n\n" +
            "ATENÇÃO: Todas as tarefas vinculadas a este projeto também serão removidas!",
            "Confirmação",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        
        if (opcao == JOptionPane.YES_OPTION) {
            int idProjeto = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
            
            if (projetoDAO.remover(idProjeto)) {
                JOptionPane.showMessageDialog(this, "Projeto removido com sucesso!", 
                                            "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarProjetos();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao remover projeto.", 
                                            "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
