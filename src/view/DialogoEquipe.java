package view;

import dao.EquipeDAO;
import model.Equipe;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Diálogo para criar e editar equipes
 * Formulário com validações para dados da equipe
 */
public class DialogoEquipe extends JDialog {
    private Equipe equipe;
    private boolean equipeSalva = false;
    private EquipeDAO equipeDAO;
    
    // Campos do formulário
    private JTextField campoNome;
    private JTextArea campoDescricao;
    private JCheckBox checkAtivo;
    
    public DialogoEquipe(Equipe equipe) {
        super((Frame) null, equipe == null ? "Nova Equipe" : "Editar Equipe", true);
        this.equipe = equipe;
        this.equipeDAO = new EquipeDAO();
        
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
        
        campoDescricao = new JTextArea(4, 30);
        campoDescricao.setFont(new Font("Arial", Font.PLAIN, 12));
        campoDescricao.setLineWrap(true);
        campoDescricao.setWrapStyleWord(true);
        
        // Checkbox ativo
        checkAtivo = new JCheckBox("Equipe ativa");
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
        JLabel titulo = new JLabel(equipe == null ? "Criar Nova Equipe" : "Editar Equipe");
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
        
        // Descrição
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        painelPrincipal.add(new JLabel("Descrição:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(new JScrollPane(campoDescricao), gbc);
        
        // Ativo
        gbc.gridy = 4;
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
        botaoSalvar.addActionListener(e -> salvarEquipe());
        botaoCancelar.addActionListener(e -> dispose());
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Enter no campo de descrição salva a equipe
        // campoDescricao.addActionListener(e -> salvarEquipe());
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
     * Preenche os campos com dados da equipe (modo edição)
     */
    private void preencherCampos() {
        if (equipe != null) {
            campoNome.setText(equipe.getNome());
            campoDescricao.setText(equipe.getDescricao());
            checkAtivo.setSelected(equipe.isAtivo());
        }
    }
    
    /**
     * Salva a equipe
     */
    private void salvarEquipe() {
        if (!validarCampos()) {
            return;
        }
        
        try {
            Equipe equipeParaSalvar;
            
            if (equipe == null) {
                // Criar nova equipe
                equipeParaSalvar = new Equipe();
            } else {
                // Editar equipe existente
                equipeParaSalvar = equipe;
            }
            
            // Preenche os dados
            equipeParaSalvar.setNome(campoNome.getText().trim());
            equipeParaSalvar.setDescricao(campoDescricao.getText().trim());
            equipeParaSalvar.setAtivo(checkAtivo.isSelected());
            
            // Salva no banco
            boolean sucesso;
            if (equipe == null) {
                sucesso = equipeDAO.inserir(equipeParaSalvar);
            } else {
                sucesso = equipeDAO.atualizar(equipeParaSalvar);
            }
            
            if (sucesso) {
                equipeSalva = true;
                JOptionPane.showMessageDialog(this, 
                    equipe == null ? "Equipe criada com sucesso!" : "Equipe atualizada com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao salvar equipe.", 
                                            "Erro", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar equipe: " + e.getMessage(), 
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
        
        return true;
    }
    
    /**
     * Verifica se a equipe foi salva
     */
    public boolean isEquipeSalva() {
        return equipeSalva;
    }
}
