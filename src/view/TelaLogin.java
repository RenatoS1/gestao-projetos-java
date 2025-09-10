package view;

import controller.UsuarioController;
import dao.LogLoginDAO;
import model.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.InetAddress;

/**
 * Tela de login do sistema
 * Interface gráfica para autenticação de usuários
 */
public class TelaLogin extends JFrame {
    private JTextField campoLogin;
    private JPasswordField campoSenha;
    private JButton botaoLogin;
    private JButton botaoSair;
    private UsuarioController usuarioController;
    private LogLoginDAO logLoginDAO;
    
    public TelaLogin() {
        this.usuarioController = new UsuarioController();
        this.logLoginDAO = new LogLoginDAO();
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        configurarJanela();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Campo de login
        JLabel labelLogin = new JLabel("Login:");
        labelLogin.setFont(new Font("Arial", Font.BOLD, 12));
        campoLogin = new JTextField(20);
        campoLogin.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Campo de senha
        JLabel labelSenha = new JLabel("Senha:");
        labelSenha.setFont(new Font("Arial", Font.BOLD, 12));
        campoSenha = new JPasswordField(20);
        campoSenha.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Botões
        botaoLogin = new JButton("Entrar");
        botaoLogin.setFont(new Font("Arial", Font.BOLD, 12));
        botaoLogin.setBackground(new Color(0, 120, 215));
        botaoLogin.setForeground(Color.WHITE);
        botaoLogin.setFocusPainted(false);
        botaoLogin.setPreferredSize(new Dimension(100, 35));
        
        botaoSair = new JButton("Sair");
        botaoSair.setFont(new Font("Arial", Font.BOLD, 12));
        botaoSair.setBackground(new Color(220, 53, 69));
        botaoSair.setForeground(Color.WHITE);
        botaoSair.setFocusPainted(false);
        botaoSair.setPreferredSize(new Dimension(100, 35));
    }
    
    /**
     * Configura o layout da interface
     */
    private void configurarLayout() {
        setLayout(new BorderLayout());
        
        // Painel principal
        JPanel painelPrincipal = new JPanel(new GridBagLayout());
        painelPrincipal.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        painelPrincipal.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        
        // Título
        JLabel titulo = new JLabel("Sistema de Gestão de Projetos");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(new Color(0, 120, 215));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painelPrincipal.add(titulo, gbc);
        
        // Subtítulo
        JLabel subtitulo = new JLabel("Faça login para acessar o sistema");
        subtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        subtitulo.setForeground(Color.GRAY);
        gbc.gridy = 1;
        painelPrincipal.add(subtitulo, gbc);
        
        // Espaçamento
        gbc.gridy = 2;
        painelPrincipal.add(Box.createVerticalStrut(20), gbc);
        
        // Campo de login
        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridy = 3;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Login:"), gbc);
        
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 1;
        painelPrincipal.add(campoLogin, gbc);
        
        // Campo de senha
        gbc.anchor = GridBagConstraints.EAST;
        gbc.gridy = 4;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Senha:"), gbc);
        
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 1;
        painelPrincipal.add(campoSenha, gbc);
        
        // Botões
        JPanel painelBotoes = new JPanel(new FlowLayout());
        painelBotoes.setBackground(Color.WHITE);
        painelBotoes.add(botaoLogin);
        painelBotoes.add(botaoSair);
        
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        painelPrincipal.add(painelBotoes, gbc);
        
        // Informações do sistema
        JLabel infoSistema = new JLabel("Versão 1.0 - Desenvolvido em Java Swing");
        infoSistema.setFont(new Font("Arial", Font.PLAIN, 10));
        infoSistema.setForeground(Color.GRAY);
        gbc.gridy = 6;
        painelPrincipal.add(infoSistema, gbc);
        
        add(painelPrincipal, BorderLayout.CENTER);
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Evento do botão de login
        botaoLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                realizarLogin();
            }
        });
        
        // Evento do botão de sair
        botaoSair.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                System.exit(0);
            }
        });
        
        // Evento de Enter no campo de senha
        campoSenha.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                realizarLogin();
            }
        });
        
        // Evento de Enter no campo de login
        campoLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                campoSenha.requestFocus();
            }
        });
    }
    
    /**
     * Configura as propriedades da janela
     */
    private void configurarJanela() {
        setTitle("Login - Sistema de Gestão de Projetos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        pack();
        
        // Centraliza a janela
        setLocationRelativeTo(null);
    }
    
    /**
     * Realiza a tentativa de login
     */
    private void realizarLogin() {
        String login = campoLogin.getText().trim();
        String senha = new String(campoSenha.getPassword());
        
        if (login.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, digite o login.", "Aviso", JOptionPane.WARNING_MESSAGE);
            campoLogin.requestFocus();
            return;
        }
        
        if (senha.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Por favor, digite a senha.", "Aviso", JOptionPane.WARNING_MESSAGE);
            campoSenha.requestFocus();
            return;
        }
        
        // Mostra loading
        botaoLogin.setEnabled(false);
        botaoLogin.setText("Entrando...");
        
        // Executa login em thread separada para não travar a interface
        SwingUtilities.invokeLater(() -> {
            try {
                Usuario usuario = usuarioController.autenticar(login, senha);
                
                if (usuario != null) {
                    // Registra log de login bem-sucedido
                    try {
                        String ipAddress = InetAddress.getLocalHost().getHostAddress();
                        logLoginDAO.registrarLogin(usuario.getId(), ipAddress, true);
                    } catch (Exception e) {
                        System.err.println("Erro ao registrar log de login: " + e.getMessage());
                    }
                    
                    // Fecha a tela de login
                    dispose();
                    
                    // Abre a tela principal
                    SwingUtilities.invokeLater(() -> {
                        new TelaPrincipal(usuario).setVisible(true);
                    });
                    
                } else {
                    // Registra log de login falhado
                    try {
                        String ipAddress = InetAddress.getLocalHost().getHostAddress();
                        logLoginDAO.registrarLogin(0, ipAddress, false);
                    } catch (Exception e) {
                        System.err.println("Erro ao registrar log de login: " + e.getMessage());
                    }
                    
                    JOptionPane.showMessageDialog(this, "Login ou senha incorretos.", "Erro", JOptionPane.ERROR_MESSAGE);
                    campoSenha.setText("");
                    campoSenha.requestFocus();
                }
                
            } finally {
                // Restaura o botão
                botaoLogin.setEnabled(true);
                botaoLogin.setText("Entrar");
            }
        });
    }
    
    /**
     * Método principal para executar a aplicação
     */
    public static void main(String[] args) {
        // Configura o look and feel do sistema
        try {
            // UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            System.err.println("Erro ao configurar look and feel: " + e.getMessage());
        }
        
        // Executa a aplicação na EDT (Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            new TelaLogin().setVisible(true);
        });
    }
}
