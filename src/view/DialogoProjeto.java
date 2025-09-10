package view;

import dao.ProjetoDAO;
import model.Projeto;
import model.StatusProjeto;
import model.Usuario;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 * Diálogo para criar e editar projetos
 * Formulário com validações para dados do projeto
 */
public class DialogoProjeto extends JDialog {
    private Projeto projeto;
    private Usuario usuarioLogado;
    private boolean projetoSalvo = false;
    private ProjetoDAO projetoDAO;
    
    // Campos do formulário
    private JTextField campoNome;
    private JTextArea campoDescricao;
    private JTextField campoDataInicio;
    private JTextField campoDataFimPrevista;
    private JComboBox<StatusProjeto> comboStatus;
    
    public DialogoProjeto(Projeto projeto, Usuario usuarioLogado) {
        super((Frame) null, projeto == null ? "Novo Projeto" : "Editar Projeto", true);
        this.projeto = projeto;
        this.usuarioLogado = usuarioLogado;
        this.projetoDAO = new ProjetoDAO();
        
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
        
        campoDataInicio = new JTextField(15);
        campoDataInicio.setFont(new Font("Arial", Font.PLAIN, 12));
        campoDataInicio.setToolTipText("Formato: DD/MM/AAAA");
        
        campoDataFimPrevista = new JTextField(15);
        campoDataFimPrevista.setFont(new Font("Arial", Font.PLAIN, 12));
        campoDataFimPrevista.setToolTipText("Formato: DD/MM/AAAA");
        
        // Combo de status
        comboStatus = new JComboBox<>(StatusProjeto.values());
        comboStatus.setFont(new Font("Arial", Font.PLAIN, 12));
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
        JLabel titulo = new JLabel(projeto == null ? "Criar Novo Projeto" : "Editar Projeto");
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
        
        // Data de início
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.WEST;
        painelPrincipal.add(new JLabel("Data de Início *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoDataInicio, gbc);
        
        // Data fim prevista
        gbc.gridy = 5;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Data Fim Prevista *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(campoDataFimPrevista, gbc);
        
        // Status
        gbc.gridy = 6;
        gbc.gridx = 0;
        painelPrincipal.add(new JLabel("Status *:"), gbc);
        gbc.gridx = 1;
        painelPrincipal.add(comboStatus, gbc);
        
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
        botaoSalvar.addActionListener(e -> salvarProjeto());
        botaoCancelar.addActionListener(e -> dispose());
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Enter no campo de data fim prevista salva o projeto
        campoDataFimPrevista.addActionListener(e -> salvarProjeto());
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
     * Preenche os campos com dados do projeto (modo edição)
     */
    private void preencherCampos() {
        if (projeto != null) {
            campoNome.setText(projeto.getNome());
            campoDescricao.setText(projeto.getDescricao());
            
            if (projeto.getDataInicio() != null) {
                campoDataInicio.setText(projeto.getDataInicio().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            if (projeto.getDataFimPrevista() != null) {
                campoDataFimPrevista.setText(projeto.getDataFimPrevista().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
            
            comboStatus.setSelectedItem(projeto.getStatus());
        } else {
            // Valores padrão para novo projeto
            comboStatus.setSelectedItem(StatusProjeto.PLANEJADO);
            campoDataInicio.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
    }
    
    /**
     * Salva o projeto
     */
    private void salvarProjeto() {
        if (!validarCampos()) {
            return;
        }
        
        try {
            Projeto projetoParaSalvar;
            
            if (projeto == null) {
                // Criar novo projeto
                projetoParaSalvar = new Projeto();
            } else {
                // Editar projeto existente
                projetoParaSalvar = projeto;
            }
            
            // Preenche os dados
            projetoParaSalvar.setNome(campoNome.getText().trim());
            projetoParaSalvar.setDescricao(campoDescricao.getText().trim());
            projetoParaSalvar.setDataInicio(parseData(campoDataInicio.getText()));
            projetoParaSalvar.setDataFimPrevista(parseData(campoDataFimPrevista.getText()));
            projetoParaSalvar.setStatus((StatusProjeto) comboStatus.getSelectedItem());
            projetoParaSalvar.setGerenteId(usuarioLogado.getId());
            
            // Salva no banco
            boolean sucesso;
            if (projeto == null) {
                sucesso = projetoDAO.inserir(projetoParaSalvar);
            } else {
                sucesso = projetoDAO.atualizar(projetoParaSalvar);
            }
            
            if (sucesso) {
                projetoSalvo = true;
                JOptionPane.showMessageDialog(this, 
                    projeto == null ? "Projeto criado com sucesso!" : "Projeto atualizado com sucesso!",
                    "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao salvar projeto.", 
                                            "Erro", JOptionPane.ERROR_MESSAGE);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao salvar projeto: " + e.getMessage(), 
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
        
        if (campoDataInicio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data de início é obrigatória.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoDataInicio.requestFocus();
            return false;
        }
        
        if (campoDataFimPrevista.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Data fim prevista é obrigatória.", "Validação", JOptionPane.WARNING_MESSAGE);
            campoDataFimPrevista.requestFocus();
            return false;
        }
        
        if (comboStatus.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Status é obrigatório.", "Validação", JOptionPane.WARNING_MESSAGE);
            comboStatus.requestFocus();
            return false;
        }
        
        // Valida formato das datas
        try {
            LocalDate dataInicio = parseData(campoDataInicio.getText());
            LocalDate dataFim = parseData(campoDataFimPrevista.getText());
            
            if (dataInicio.isAfter(dataFim)) {
                JOptionPane.showMessageDialog(this, "Data de início deve ser anterior à data fim prevista.", 
                                            "Validação", JOptionPane.WARNING_MESSAGE);
                campoDataInicio.requestFocus();
                return false;
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Formato de data inválido. Use DD/MM/AAAA.", 
                                        "Validação", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        
        return true;
    }
    
    /**
     * Converte string para LocalDate
     */
    private LocalDate parseData(String dataStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        return LocalDate.parse(dataStr.trim(), formatter);
    }
    
    /**
     * Verifica se o projeto foi salvo
     */
    public boolean isProjetoSalvo() {
        return projetoSalvo;
    }
}
