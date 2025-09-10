package view;

import controller.UsuarioController;
import model.Usuario;
import model.PerfilUsuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Diálogo para criar e editar usuários
 * Formulário com validações para dados do usuário
 */
public class DialogoUsuario extends JDialog {
    private Usuario usuario;
    private boolean usuarioSalvo = false;
    private UsuarioController usuarioController;
    
    // Campos do formulário
    private JTextField campoNome;
    private JTextField campoCpf;
    private JTextField campoEmail;
    private JTextField campoCargo;
    private JTextField campoLogin;
    private JPasswordField campoSenha;
    private JComboBox<PerfilUsuario> comboPerfil;
    private JCheckBox checkAtivo;
    
    public DialogoUsuario(Usuario usuario) {
        super((Frame) null, usuario == null ? "Novo Usuário" : "Editar Usuário", true);
        this.usuario = usuario;
        this.usuarioController = new UsuarioController();
        
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        preencherCampos();
        configurarJanela();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Campos de texto
        campoNome = new JTextField(30);
        campoNome.setFont(new Font("Arial", Font.PLAIN, 12));
        
        campoCpf = new JTextField(30);
        campoCpf.setFont(new Font("Arial", Font.PLAIN, 12));
        
        campoEmail = new JTextField(30);
        campoEmail.setFont(new Font("Arial", Font.PLAIN, 12));
        
        campoCargo = new JTextField(30);
        campoCargo.setFont(new Font("Arial", Font.PLAIN, 12));
        
        campoLogin = new JTextField(30);
        campoLogin.setFont(new Font("Arial", Font.PLAIN, 12));
        
        campoSenha = new JPasswordField(30);
        campoSenha.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Combo de perfil
        comboPerfil = new JComboBox<>(PerfilUsuario.values());
        comboPerfil.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Checkbox ativo
        checkAtivo = new JCheckBox("Usuário ativo");
        checkAtivo.setFont(new Font("Arial", Font.PLAIN, 12));
        checkAtivo.setSelected(true);
    }
    
    /**
     * Configura o layout da interface
     */
    private void configurarLayout() {
        setLayout(new BorderLayout());
        
        // Painel principal
        JPanel painelPrincipal = new JPanel(new GridBagLayout());
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        painelPrincipal.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Título
        JLabel titulo = new JLabel(usuario == null ? "Criar Novo Usuário" : "Editar Usuário");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(new Color(0, 120, 215));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painelPrincipal.add(titulo, gbc);
        
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridy = 1;
        painelPrincipal.add(Box.createVerticalStrut(20), gbc);
        
        // Nome
        gbc.gridy = 2;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Nome *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoNome, gbc);
        
        // CPF
        gbc.gridy = 3;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("CPF *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoCpf, gbc);
        
        // Email
        gbc.gridy = 4;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Email *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoEmail, gbc);
        
        // Cargo
        gbc.gridy = 5;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Cargo *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoCargo, gbc);
        
        // Login
        gbc.gridy = 6;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Login *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoLogin, gbc);
        
        // Senha
        gbc.gridy = 7;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Senha *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoSenha, gbc);
        
        // Perfil
        gbc.gridy = 8;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Perfil *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(comboPerfil, gbc);
        
        // Ativo
        gbc.gridy = 9;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painelPrincipal.add(checkAtivo, gbc);
        
        add(painelPrincipal, BorderLayout.CENTER);
        
        // Painel de botões
        JPanel painelBotoes = new JPanel(new FlowLayout());
        painelBotoes.setBackground(Color.WHITE);
        painelBotoes.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        
        JButton botaoSalvar = new JButton("Salvar");
        botaoSalvar.setFont(new Font("Arial", Font.BOLD, 12));
        botaoSalvar.setBackground(new Color(40, 167, 69));
        botaoSalvar.setForeground(Color.WHITE);
        botaoSalvar.setFocusPainted(false);
        botaoSalvar.setPreferredSize(new Dimension(100, 35));
        
        JButton botaoCancelar = new JButton("Cancelar");
        botaoCancelar.setFont(new Font("Arial", Font.BOLD, 12));
        botaoCancelar.setBackground(new Color(108, 117, 125));
        botaoCancelar.setForeground(Color.WHITE);
        botaoCancelar.setFocusPainted(false);
        botaoCancelar.setPreferredSize(new Dimension(100, 35));
        
        painelBotoes.add(botaoSalvar);
        painelBotoes.add(botaoCancelar);
        
        add(painelBotoes, BorderLayout.SOUTH);
        
        // Eventos dos botões
        botaoSalvar.addActionListener(e -> salvarUsuario());
        botaoCancelar.addActionListener(e -> dispose());
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Enter no campo de senha salva o usuário
        campoSenha.addActionListener(e -> salvarUsuario());
    }
    
    /**
     * Configura as propriedades da janela
     */
    private void configurarJanela() {
        setResizable(false);
        setLocationRelativeTo(null);
        pack();
    }
    
    /**
     * Preenche os campos com dados do usuário (modo edição)
     */
    private void preencherCampos() {
        if (usuario != null) {
            campoNome.setText(usuario.getNome());
            campoCpf.setText(usuario.getCpf());
            campoEmail.setText(usuario.getEmail());
            campoCargo.setText(usuario.getCargo());
            campoLogin.setText(usuario.getLogin());
            campoSenha.setText(usuario.getSenha());
            comboPerfil.setSelectedItem(usuario.getPerfil());
            checkAtivo.setSelected(usuario.isAtivo());
        }
    }
    
    /**
     * Salva o usuário
     */
    private void salvarUsuario() {
        if (!validarCampos()) {
            return;
        }
        
        try {
            Usuario usuarioParaSalvar;
            
            if (usuario == null) {
                // Criar novo usuário
                usuarioParaSalvar = new Usuario();
            } else {
                // Editar usuário existente
                usuarioParaSalvar = usuario;
            }
            
            // Preenche os dados
            usuarioParaSalvar.setNome(campoNome.getText().trim());
            usuarioParaSalvar.setCpf(campoCpf.getText().trim());
            usuarioParaSalvar.setEmail(campoEmail.getText().trim());
            usuarioParaSalvar.setCargo(campoCargo.getText().trim());
            usuarioParaSalvar.setLogin(campoLogin.getText().trim());
            usuarioParaSalvar.setSenha(new String(campoSenha.getPassword()));
            usuarioParaSalvar.setPerfil((PerfilUsuario) comboPerfil.getSelectedItem());
            usuarioParaSalvar.setAtivo(checkAtivo.isSelected());
            
            // Salva no banco
            boolean sucesso;
            if (usuario == null) {
                sucesso = usuarioController.criarUsuario(usuarioParaSalvar);
            } else {
                sucesso = usuarioController.atualizarUsuario(usuarioParaSalvar);
            }
            
            if (sucesso) {
                usuarioSalvo = true;
                JOptionPane.showMessageDialog(this, 
                    usuario == null ? "Usuário criado com sucesso!" : "Usuário atualizado com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao salvar usuário.", 
                                            "Erro", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar usuário: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Valida os campos do formulário
     */
    private boolean validarCampos() {
        if (campoNome.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nome é obrigatório.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoNome.requestFocus();
            return false;
        }
        
        if (campoCpf.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "CPF é obrigatório.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoCpf.requestFocus();
            return false;
        }
        
        if (campoEmail.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Email é obrigatório.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoEmail.requestFocus();
            return false;
        }
        
        if (campoCargo.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cargo é obrigatório.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoCargo.requestFocus();
            return false;
        }
        
        if (campoLogin.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Login é obrigatório.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoLogin.requestFocus();
            return false;
        }
        
        if (campoSenha.getPassword().length == 0) {
            JOptionPane.showMessageDialog(this, "Senha é obrigatória.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoSenha.requestFocus();
            return false;
        }
        
        if (comboPerfil.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Perfil é obrigatório.", "Validação", JOptionPane.WARNING_MESSAGE);
            comboPerfil.requestFocus();
            return false;
        }
        
        return true;
    }
    
    /**
     * Verifica se o usuário foi salvo
     */
    public boolean isUsuarioSalvo() {
        return usuarioSalvo;
    }
}
