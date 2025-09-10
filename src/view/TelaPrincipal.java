package view;

import model.Usuario;
import model.PerfilUsuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Tela principal do sistema
 * Interface principal com menu e navegação baseada no perfil do usuário
 */
public class TelaPrincipal extends JFrame {
    private Usuario usuarioLogado;
    private JPanel painelConteudo;
    private CardLayout cardLayout;
    
    public TelaPrincipal(Usuario usuario) {
        this.usuarioLogado = usuario;
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        configurarJanela();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Layout de cards para alternar entre telas
        cardLayout = new CardLayout();
        painelConteudo = new JPanel(cardLayout);
        
        // Adiciona as telas baseadas no perfil do usuário
        adicionarTelasPorPerfil();
    }
    
    /**
     * Adiciona as telas disponíveis baseadas no perfil do usuário
     */
    private void adicionarTelasPorPerfil() {
        // Tela de boas-vindas
        painelConteudo.add(criarTelaBoasVindas(), "boas_vindas");
        
        // Telas disponíveis para todos os perfis
        painelConteudo.add(new TelaTarefas(usuarioLogado), "tarefas");
        
        // Telas específicas por perfil
        switch (usuarioLogado.getPerfil()) {
            case ADMINISTRADOR:
                painelConteudo.add(new TelaUsuarios(), "usuarios");
                painelConteudo.add(new TelaRelatorios(), "relatorios");
                break;
                
            case GERENTE:
                painelConteudo.add(new TelaProjetos(usuarioLogado), "projetos");
                painelConteudo.add(new TelaEquipes(), "equipes");
                painelConteudo.add(new TelaRelatorios(), "relatorios");
                break;
                
            case COLABORADOR:
                // Colaborador só vê suas tarefas (já adicionada acima)
                break;
        }
    }
    
    /**
     * Cria a tela de boas-vindas
     */
    private JPanel criarTelaBoasVindas() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        
        // Painel central com informações
        JPanel painelCentral = new JPanel(new GridBagLayout());
        painelCentral.setBackground(Color.WHITE);
        painelCentral.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);
        
        // Ícone de boas-vindas
        JLabel icone = new JLabel("🎯");
        icone.setFont(new Font("Arial", Font.PLAIN, 80));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.CENTER;
        painelCentral.add(icone, gbc);
        
        // Título de boas-vindas
        JLabel titulo = new JLabel("Bem-vindo ao Sistema de Gestão de Projetos!");
        titulo.setFont(new Font("Arial", Font.BOLD, 24));
        titulo.setForeground(new Color(0, 120, 215));
        gbc.gridy = 1;
        painelCentral.add(titulo, gbc);
        
        // Informações do usuário
        JLabel infoUsuario = new JLabel("Usuário: " + usuarioLogado.getNome() + " (" + usuarioLogado.getPerfil() + ")");
        infoUsuario.setFont(new Font("Arial", Font.PLAIN, 16));
        infoUsuario.setForeground(Color.GRAY);
        gbc.gridy = 2;
        painelCentral.add(infoUsuario, gbc);
        
        // Descrição baseada no perfil
        String descricao = obterDescricaoPerfil();
        JLabel descricaoLabel = new JLabel("<html><div style='text-align: center; width: 400px;'>" + descricao + "</div></html>");
        descricaoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        descricaoLabel.setForeground(Color.DARK_GRAY);
        gbc.gridy = 3;
        painelCentral.add(descricaoLabel, gbc);
        
        painel.add(painelCentral, BorderLayout.CENTER);
        
        return painel;
    }
    
    /**
     * Obtém a descrição baseada no perfil do usuário
     */
    private String obterDescricaoPerfil() {
        switch (usuarioLogado.getPerfil()) {
            case ADMINISTRADOR:
                return "Como administrador, você pode gerenciar usuários e visualizar relatórios do sistema.";
            case GERENTE:
                return "Como gerente, você pode gerenciar projetos, equipes, tarefas e visualizar relatórios.";
            case COLABORADOR:
                return "Como colaborador, você pode visualizar e atualizar suas tarefas atribuídas.";
            default:
                return "Bem-vindo ao sistema!";
        }
    }
    
    /**
     * Configura o layout da interface
     */
    private void configurarLayout() {
        setLayout(new BorderLayout());
        
        // Barra de menu superior
        JMenuBar menuBar = criarMenuBar();
        setJMenuBar(menuBar);
        
        // Painel de conteúdo
        add(painelConteudo, BorderLayout.CENTER);
        
        // Barra de status
        JPanel barraStatus = criarBarraStatus();
        add(barraStatus, BorderLayout.SOUTH);
    }
    
    /**
     * Cria a barra de menu
     */
    private JMenuBar criarMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(248, 249, 250));
        
        // Menu principal
        JMenu menuPrincipal = new JMenu("Início");
        menuPrincipal.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JMenuItem itemBoasVindas = new JMenuItem("Boas-vindas");
        itemBoasVindas.addActionListener(e -> mostrarTela("boas_vindas"));
        menuPrincipal.add(itemBoasVindas);
        
        menuPrincipal.addSeparator();
        
        JMenuItem itemSair = new JMenuItem("Sair");
        itemSair.addActionListener(e -> sair());
        menuPrincipal.add(itemSair);
        
        menuBar.add(menuPrincipal);
        
        // Menu de tarefas (todos os perfis)
        JMenu menuTarefas = new JMenu("Tarefas");
        menuTarefas.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JMenuItem itemMinhasTarefas = new JMenuItem("Minhas Tarefas");
        itemMinhasTarefas.addActionListener(e -> mostrarTela("tarefas"));
        menuTarefas.add(itemMinhasTarefas);
        
        menuBar.add(menuTarefas);
        
        // Menus específicos por perfil
        switch (usuarioLogado.getPerfil()) {
            case ADMINISTRADOR:
                JMenu menuUsuarios = new JMenu("Usuários");
                menuUsuarios.setFont(new Font("Arial", Font.PLAIN, 12));
                
                JMenuItem itemGerenciarUsuarios = new JMenuItem("Gerenciar Usuários");
                itemGerenciarUsuarios.addActionListener(e -> mostrarTela("usuarios"));
                menuUsuarios.add(itemGerenciarUsuarios);
                
                menuBar.add(menuUsuarios);
                break;
                
            case GERENTE:
                JMenu menuProjetos = new JMenu("Projetos");
                menuProjetos.setFont(new Font("Arial", Font.PLAIN, 12));
                
                JMenuItem itemGerenciarProjetos = new JMenuItem("Gerenciar Projetos");
                itemGerenciarProjetos.addActionListener(e -> mostrarTela("projetos"));
                menuProjetos.add(itemGerenciarProjetos);
                
                menuBar.add(menuProjetos);
                
                JMenu menuEquipes = new JMenu("Equipes");
                menuEquipes.setFont(new Font("Arial", Font.PLAIN, 12));
                
                JMenuItem itemGerenciarEquipes = new JMenuItem("Gerenciar Equipes");
                itemGerenciarEquipes.addActionListener(e -> mostrarTela("equipes"));
                menuEquipes.add(itemGerenciarEquipes);
                
                menuBar.add(menuEquipes);
                break;
        }
        
        // Menu de relatórios (administrador e gerente)
        if (usuarioLogado.getPerfil() == PerfilUsuario.ADMINISTRADOR || 
            usuarioLogado.getPerfil() == PerfilUsuario.GERENTE) {
            
            JMenu menuRelatorios = new JMenu("Relatórios");
            menuRelatorios.setFont(new Font("Arial", Font.PLAIN, 12));
            
            JMenuItem itemVisualizarRelatorios = new JMenuItem("Visualizar Relatórios");
            itemVisualizarRelatorios.addActionListener(e -> mostrarTela("relatorios"));
            menuRelatorios.add(itemVisualizarRelatorios);
            
            menuBar.add(menuRelatorios);
        }
        
        return menuBar;
    }
    
    /**
     * Cria a barra de status
     */
    private JPanel criarBarraStatus() {
        JPanel barraStatus = new JPanel(new BorderLayout());
        barraStatus.setBackground(new Color(248, 249, 250));
        barraStatus.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        
        // Informações do usuário
        JLabel infoUsuario = new JLabel("Usuário: " + usuarioLogado.getNome() + " | Perfil: " + usuarioLogado.getPerfil());
        infoUsuario.setFont(new Font("Arial", Font.PLAIN, 11));
        barraStatus.add(infoUsuario, BorderLayout.WEST);
        
        // Data/hora atual
        JLabel dataHora = new JLabel();
        dataHora.setFont(new Font("Arial", Font.PLAIN, 11));
        barraStatus.add(dataHora, BorderLayout.EAST);
        
        // Atualiza a data/hora a cada segundo
        Timer timer = new Timer(1000, e -> {
            dataHora.setText(new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()));
        });
        timer.start();
        
        return barraStatus;
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Mostra a tela de boas-vindas por padrão
        mostrarTela("boas_vindas");
    }
    
    /**
     * Configura as propriedades da janela
     */
    private void configurarJanela() {
        setTitle("Sistema de Gestão de Projetos - " + usuarioLogado.getNome());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(800, 600));
    }
    
    /**
     * Mostra uma tela específica
     */
    private void mostrarTela(String nomeTela) {
        cardLayout.show(painelConteudo, nomeTela);
    }
    
    /**
     * Sai do sistema
     */
    private void sair() {
        int opcao = JOptionPane.showConfirmDialog(
            this,
            "Deseja realmente sair do sistema?",
            "Confirmação",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (opcao == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }
}
