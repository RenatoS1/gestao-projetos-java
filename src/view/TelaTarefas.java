package view;

import dao.TarefaDAO;
import model.Tarefa;
import model.StatusTarefa;
import model.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Tela para visualização e gerenciamento de tarefas
 * Permite visualizar, atualizar status e gerenciar tarefas do usuário
 */
public class TelaTarefas extends JPanel {
    private Usuario usuarioLogado;
    private TarefaDAO tarefaDAO;
    private JTable tabelaTarefas;
    private DefaultTableModel modeloTabela;
    private JButton botaoAtualizar;
    private JButton botaoMarcarConcluida;
    private JComboBox<StatusTarefa> comboStatus;
    private JTextField campoBusca;
    
    public TelaTarefas(Usuario usuario) {
        this.usuarioLogado = usuario;
        this.tarefaDAO = new TarefaDAO();
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        carregarTarefas();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Tabela de tarefas
        String[] colunas = {"ID", "Título", "Projeto", "Status", "Data Início", "Data Prevista", "Data Real", "Atrasada"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Tabela não editável diretamente
            }
        };
        tabelaTarefas = new JTable(modeloTabela);
        tabelaTarefas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabelaTarefas.setFont(new Font("Arial", Font.PLAIN, 12));
        tabelaTarefas.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabelaTarefas.setRowHeight(25);
        
        // Scroll pane para a tabela
        JScrollPane scrollPane = new JScrollPane(tabelaTarefas);
        scrollPane.setPreferredSize(new Dimension(900, 400));
        
        // Botões
        botaoAtualizar = criarBotao("Atualizar", new Color(108, 117, 125), Color.WHITE);
        botaoMarcarConcluida = criarBotao("Marcar como Concluída", new Color(40, 167, 69), Color.WHITE);
        
        // Campo de busca
        campoBusca = new JTextField(20);
        campoBusca.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Combo de status para filtro
        comboStatus = new JComboBox<>();
        comboStatus.addItem(null); // Todos os status
        for (StatusTarefa status : StatusTarefa.values()) {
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
        botao.setPreferredSize(new Dimension(150, 35));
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
        
        JScrollPane scrollPane = new JScrollPane(tabelaTarefas);
        painelCentral.add(scrollPane, BorderLayout.CENTER);
        
        add(painelCentral, BorderLayout.CENTER);
        
        // Painel inferior com botões
        JPanel painelInferior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        painelInferior.setBackground(Color.WHITE);
        painelInferior.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        painelInferior.add(botaoMarcarConcluida);
        
        add(painelInferior, BorderLayout.SOUTH);
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Botão atualizar
        botaoAtualizar.addActionListener(e -> carregarTarefas());
        
        // Botão marcar como concluída
        botaoMarcarConcluida.addActionListener(e -> marcarTarefaComoConcluida());
        
        // Filtro de busca
        campoBusca.addActionListener(e -> filtrarTarefas());
        comboStatus.addActionListener(e -> filtrarTarefas());
        
        // Duplo clique na tabela para ver detalhes
        tabelaTarefas.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    mostrarDetalhesTarefa();
                }
            }
        });
    }
    
    /**
     * Carrega as tarefas na tabela
     */
    private void carregarTarefas() {
        modeloTabela.setRowCount(0);
        
        try {
            List<Tarefa> tarefas = tarefaDAO.listarPorResponsavel(usuarioLogado.getId());
            
            for (Tarefa tarefa : tarefas) {
                Object[] linha = {
                    tarefa.getId(),
                    tarefa.getTitulo(),
                    tarefa.getProjeto() != null ? tarefa.getProjeto().getNome() : "N/A",
                    tarefa.getStatus().getDescricao(),
                    tarefa.getDataInicio() != null ? tarefa.getDataInicio().toString() : "N/A",
                    tarefa.getDataFimPrevista() != null ? tarefa.getDataFimPrevista().toString() : "N/A",
                    tarefa.getDataFimReal() != null ? tarefa.getDataFimReal().toString() : "N/A",
                    tarefa.isAtrasada() ? "Sim" : "Não"
                };
                modeloTabela.addRow(linha);
            }
            
            // Aplica filtros se houver
            filtrarTarefas();
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Erro ao carregar tarefas: " + e.getMessage(), 
                                        "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    /**
     * Filtra as tarefas na tabela
     */
    private void filtrarTarefas() {
        String textoBusca = campoBusca.getText().toLowerCase();
        StatusTarefa statusSelecionado = (StatusTarefa) comboStatus.getSelectedItem();
        
        // Implementação simples de filtro
        // Em uma implementação mais robusta, usar RowFilter
        for (int i = 0; i < modeloTabela.getRowCount(); i++) {
            boolean mostrar = true;
            
            // Filtro por texto
            if (!textoBusca.isEmpty()) {
                String titulo = modeloTabela.getValueAt(i, 1).toString().toLowerCase();
                String projeto = modeloTabela.getValueAt(i, 2).toString().toLowerCase();
                
                mostrar = titulo.contains(textoBusca) || projeto.contains(textoBusca);
            }
            
            // Filtro por status
            if (mostrar && statusSelecionado != null) {
                String statusTabela = modeloTabela.getValueAt(i, 3).toString();
                mostrar = statusTabela.equals(statusSelecionado.getDescricao());
            }
            
            // Aqui você implementaria a lógica para mostrar/ocultar linhas
            // Por simplicidade, vamos apenas recarregar os dados
        }
    }
    
    /**
     * Marca a tarefa selecionada como concluída
     */
    private void marcarTarefaComoConcluida() {
        int linhaSelecionada = tabelaTarefas.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma tarefa para marcar como concluída.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String statusAtual = modeloTabela.getValueAt(linhaSelecionada, 3).toString();
        
        if (statusAtual.equals("Concluída")) {
            JOptionPane.showMessageDialog(this, "Esta tarefa já está concluída.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idTarefa = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
        String tituloTarefa = modeloTabela.getValueAt(linhaSelecionada, 1).toString();
        
        int opcao = JOptionPane.showConfirmDialog(
            this,
            "Deseja marcar a tarefa '" + tituloTarefa + "' como concluída?",
            "Confirmação",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE
        );
        
        if (opcao == JOptionPane.YES_OPTION) {
            if (tarefaDAO.marcarComoConcluida(idTarefa)) {
                JOptionPane.showMessageDialog(this, "Tarefa marcada como concluída com sucesso!", 
                                            "Sucesso", JOptionPane.INFORMATION_MESSAGE);
                carregarTarefas();
            } else {
                JOptionPane.showMessageDialog(this, "Erro ao marcar tarefa como concluída.", 
                                            "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * Mostra os detalhes da tarefa selecionada
     */
    private void mostrarDetalhesTarefa() {
        int linhaSelecionada = tabelaTarefas.getSelectedRow();
        
        if (linhaSelecionada == -1) {
            JOptionPane.showMessageDialog(this, "Selecione uma tarefa para ver os detalhes.", 
                                        "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int idTarefa = (Integer) modeloTabela.getValueAt(linhaSelecionada, 0);
        Tarefa tarefa = tarefaDAO.buscarPorId(idTarefa);
        
        if (tarefa != null) {
            String detalhes = String.format(
                "Título: %s\n" +
                "Descrição: %s\n" +
                "Projeto: %s\n" +
                "Status: %s\n" +
                "Data de Início: %s\n" +
                "Data Prevista: %s\n" +
                "Data Real: %s\n" +
                "Atrasada: %s",
                tarefa.getTitulo(),
                tarefa.getDescricao() != null ? tarefa.getDescricao() : "N/A",
                tarefa.getProjeto() != null ? tarefa.getProjeto().getNome() : "N/A",
                tarefa.getStatus().getDescricao(),
                tarefa.getDataInicio() != null ? tarefa.getDataInicio().toString() : "N/A",
                tarefa.getDataFimPrevista() != null ? tarefa.getDataFimPrevista().toString() : "N/A",
                tarefa.getDataFimReal() != null ? tarefa.getDataFimReal().toString() : "N/A",
                tarefa.isAtrasada() ? "Sim" : "Não"
            );
            
            JOptionPane.showMessageDialog(this, detalhes, "Detalhes da Tarefa", JOptionPane.INFORMATION_MESSAGE);
        }
    }
}
