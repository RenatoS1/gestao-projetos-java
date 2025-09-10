package view;

import controller.UsuarioController;
import model.Usuario;
import model.PerfilUsuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Tela para gerenciamento de usuários
 * Permite criar, editar, visualizar e remover usuários
 */
public class TelaUsuarios extends JPanel {
    private UsuarioController usuarioController;
    private JTable tabelaUsuarios;
    private DefaultTableModel modeloTabela;
    private JButton botaoNovo;
    private JButton botaoEditar;
    private JButton botaoRemover;
    private JButton botaoAtualizar;
    private JComboBox<PerfilUsuario> comboPerfil;
    private JTextField campoBusca;
    
    public TelaUsuarios() {
        this.usuarioController = new UsuarioController();
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        carregarUsuarios();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Tabela de usuários
        String[] colunas = {"ID", "Nome", "CPF", "Email", "Cargo", "Login", "Perfil", "Ativo"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabela não editável diretamente
            }
        };
        tabelaUsuarios = new JTable(modeloTabela);
        tabelaUsuarios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaUsuarios.setFont(new Font("Arial", Font.PLAIN, 12));
        tabelaUsuarios.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabelaUsuarios.setRowHeight(25);
        
        // Scroll pane para a tabela
        JScrollPane scrollPane = new JScrollPane(tabelaUsuarios);
        scrollPane.setPreferredSize(new Dimension(800, 400));
        
        // Botões
        botaoNovo = criarBotao("Novo Usuário", new Color(40, 167, 69), Color.WHITE);
        botaoEditar = criarBotao("Editar", new Color(0, 123, 255), Color.WHITE);
        botaoRemover = criarBotao("Remover", new Color(220, 53, 69), Color.WHITE);
        botaoAtualizar = criarBotao("Atualizar", new Color(108, 117, 125), Color.WHITE);
        
        // Campo de busca
        campoBusca = new JTextField(20);
        campoBusca.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Combo de perfil para filtro
        comboPerfil = new JComboBox<>();
        comboPerfil.addItem(null); // Todos os perfis
        for (PerfilUsuario perfil : PerfilUsuario.values()) {
            comboPerfil.addItem(perfil);
        }
        comboPerfil.setFont(new Font("Arial", Font.PLAIN, 12));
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
        painelSuperior.add(new JLabel("Perfil:"));
        painelSuperior.add(comboPerfil);
        painelSuperior.add(botaoAtualizar);
        
        add(painelSuperior, BorderLayout.NORTH);
        
        // Painel central com tabela
        JPanel painelCentral = new JPanel(new BorderLayout());
        painelCentral.setBackground(Color.WHITE);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));
        
        JScrollPane scrollPane = new JScrollPane(tabelaUsuarios);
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
        // Botão novo usuário
        botaoNovo.addActionListener(e -> abrirDialogoUsuario(null));
        
        // Botão editar
        botaoEditar.addActionListener(e -> editarUsuarioSelecionado());
        
        // Botão remover
        botaoRemover.addActionListener(e -> removerUsuarioSelecionado());
        
        // Botão atualizar
        botaoAtualizar.addActionListener(e -> carregarUsuarios());
        
        // Duplo clique na tabela para editar
        tabelaUsuarios.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarUsuarioSelecionado();
                }
            }
        });
        
        // Filtro de busca
        campoBusca.addActionListener(e -> filtrarUsuarios());
        comboPerfil.addActionListener(e -> filtrarUsuarios());
    }
    
    /**
     * Carrega os usuários na tabela
     */
    private void carregarUsuarios() {
        modeloTabela.setRowCount(0);
        
        try {
            List<Usuario> usuarios = usuarioController.listarUsuarios();
            
            for (Usuario usuario : usuarios) {
                Object[] linha = {
                    usuario.getId(),
                    usuario.getNome(),
                    usuario.getCpf(),
                    usuario.getEmail(),
                    usuario.getCargo(),
                    usuario.getLogin(),
                    usuario.getPerfil().getDescricao(),
                    usuario.isAtivo() ? "Sim" : "Não"
                };
                modeloTabela.addRow(linha);
            }
            
            // Aplica filtros se houver
            filtrarUsuarios();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar usuários: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Filtra os usuários na tabela
     */
    private void filtrarUsuarios() {
        String textoBusca = campoBusca.getText().toLowerCase();
        PerfilUsuario perfilSelecionado = (PerfilUsuario) comboPerfil.getSelectedItem();
        
        for (int i = 0; i < modeloTabela.getRowCount(); i++) {
            boolean mostrar = true;
            
            // Filtro por texto
            if (!textoBusca.isEmpty()) {
                String nome = modeloTabela.getValueAt(i, 1).toString().toLowerCase();
                String email = modeloTabela.getValueAt(i, 3).toString().toLowerCase();
                String login = modeloTabela.getValueAt(i, 5).toString().toLowerCase();
                
                mostrar = nome.contains(textoBusca) || 
                        email.contains(textoBusca) || 
                        login.contains(textoBusca);
            }
            
            // Filtro por perfil
            if (mostrar && perfilSelecionado != null) {
                String perfilTabela = modeloTabela.getValueAt(i, 6).toString();
                mostrar = perfilTabela.equals(perfilSelecionado.getDescricao());
            }
            
            // Mostra/oculta linha
            // ((JTable) tabelaUsuarios).getRowSorter().setRowFilter(
                // RowFilter.regexFilter("(?i)" + textoBusca, 1, 3, 5)
//            );
        }
    }
    
    /**
     * Abre o diálogo para criar/editar usuário
     */
    private void abrirDialogoUsuario(Usuario usuario) {
        DialogoUsuario dialogo = new DialogoUsuario(usuario);
        dialogo.setVisible(true);
        
        if (dialogo.isUsuarioSalvo()) {
            carregarUsuarios();
        }
    }
    
    /**
     * Edita o usuário selecionado
     */
    private void editarUsuarioSelecionado() {
        int linhaSelecionada = tabelaUsuarios.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário para editar.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idUsuario = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
        Usuario usuario = usuarioController.buscarUsuario(idUsuario);
        
        if (usuario != null) {
            abrirDialogoUsuario(usuario);
        }
    }
    
    /**
     * Remove o usuário selecionado
     */
    private void removerUsuarioSelecionado() {
        int linhaSelecionada = tabelaUsuarios.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione um usuário para remover.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String nomeUsuario = modeloTabela.getValueAt(linhaSelecionada, 1).toString();
        
        int opcao = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente remover o usuário '" + nomeUsuario + "'?",
            "Confirmação",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (opcao == JOptionPane.YES_OPTION) {
            int idUsuario = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
            
            if (usuarioController.removerUsuario(idUsuario)) {
                JOptionPane.showMessageDialog(this, "Usuário removido com sucesso!", 
                                            "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarUsuarios();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao remover usuário.", 
                                            "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
