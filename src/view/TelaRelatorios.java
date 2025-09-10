package view;

import dao.ProjetoDAO;
import dao.TarefaDAO;
import dao.LogLoginDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Tela para visualização de relatórios e dashboards
 * Mostra estatísticas e relatórios do sistema
 */
public class TelaRelatorios extends JPanel {
    private ProjetoDAO projetoDAO;
    private TarefaDAO tarefaDAO;
    private LogLoginDAO logLoginDAO;
    private JTabbedPane tabbedPane;
    
    public TelaRelatorios() {
        this.projetoDAO = new ProjetoDAO();
        this.tarefaDAO = new TarefaDAO();
        this.logLoginDAO = new LogLoginDAO();
        
        inicializarComponentes();
        configurarLayout();
        configurarEventos();
        carregarRelatorios();
    }
    
    /**
     * Inicializa os componentes da interface
     */
    private void inicializarComponentes() {
        // Tabbed pane para diferentes relatórios
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Arial", Font.PLAIN, 12));
        
        // Abas dos relatórios
        tabbedPane.addTab("Dashboard Geral", criarPainelDashboard());
        tabbedPane.addTab("Projetos", criarPainelProjetos());
        tabbedPane.addTab("Tarefas", criarPainelTarefas());
        tabbedPane.addTab("Logs de Login", criarPainelLogs());
    }
    
    /**
     * Configura o layout da interface
     */
    private void configurarLayout() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);
        
        add(tabbedPane, BorderLayout.CENTER);
    }
    
    /**
     * Configura os eventos dos componentes
     */
    private void configurarEventos() {
        // Eventos específicos de cada aba são configurados nos métodos correspondentes
    }
    
    /**
     * Carrega todos os relatórios
     */
    private void carregarRelatorios() {
        // Os relatórios são carregados quando as abas são criadas
    }
    
    /**
     * Cria o painel do dashboard geral
     */
    private JPanel criarPainelDashboard() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Título
        JLabel titulo = new JLabel("Dashboard Geral do Sistema");
        titulo.setFont(new Font("Arial", Font.BOLD, 18));
        titulo.setForeground(new Color(0, 120, 215));
        titulo.setHorizontalAlignment(SwingConstants.CENTER);
        painel.add(titulo, BorderLayout.NORTH);
        
        // Painel central com cards de estatísticas
        JPanel painelCentral = new JPanel(new GridLayout(2, 3, 20, 20));
        painelCentral.setBackground(Color.WHITE);
        
        // Cards de estatísticas
        painelCentral.add(criarCardEstatistica("Total de Projetos", obterTotalProjetos(), new Color(40, 167, 69)));
        painelCentral.add(criarCardEstatistica("Projetos em Andamento", obterProjetosEmAndamento(), new Color(0, 123, 255)));
        painelCentral.add(criarCardEstatistica("Projetos Concluídos", obterProjetosConcluidos(), new Color(108, 117, 125)));
        painelCentral.add(criarCardEstatistica("Projetos Atrasados", obterProjetosAtrasados(), new Color(220, 53, 69)));
        painelCentral.add(criarCardEstatistica("Total de Tarefas", obterTotalTarefas(), new Color(255, 193, 7)));
        painelCentral.add(criarCardEstatistica("Logins Hoje", obterLoginsHoje(), new Color(23, 162, 184)));
        
        painel.add(painelCentral, BorderLayout.CENTER);
        
        return painel;
    }
    
    /**
     * Cria um card de estatística
     */
    private JPanel criarCardEstatistica(String titulo, int valor, Color cor) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(cor, 2),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        
        JLabel labelTitulo = new JLabel(titulo);
        labelTitulo.setFont(new Font("Arial", Font.BOLD, 14));
        labelTitulo.setForeground(Color.GRAY);
        labelTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        
        JLabel labelValor = new JLabel(String.valueOf(valor));
        labelValor.setFont(new Font("Arial", Font.BOLD, 36));
        labelValor.setForeground(cor);
        labelValor.setHorizontalAlignment(SwingConstants.CENTER);
        
        card.add(labelTitulo, BorderLayout.NORTH);
        card.add(labelValor, BorderLayout.CENTER);
        
        return card;
    }
    
    /**
     * Cria o painel de relatórios de projetos
     */
    private JPanel criarPainelProjetos() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        
        // Tabela de projetos
        String[] colunas = {"ID", "Nome", "Status", "Data Início", "Data Prevista", "Atrasado"};
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable tabela = new JTable(modelo);
        tabela.setFont(new Font("Arial", Font.PLAIN, 12));
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabela.setRowHeight(25);
        
        // Carrega dados dos projetos
        try {
            List<model.Projeto> projetos = projetoDAO.listarTodos();
            for (model.Projeto projeto : projetos) {
                Object[] linha = {
                    projeto.getId(),
                    projeto.getNome(),
                    projeto.getStatus().getDescricao(),
                    projeto.getDataInicio().toString(),
                    projeto.getDataFimPrevista().toString(),
                    projeto.isAtrasado() ? "Sim" : "Não"
                };
                modelo.addRow(linha);
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar projetos: " + e.getMessage());
        }
        
        JScrollPane scrollPane = new JScrollPane(tabela);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    /**
     * Cria o painel de relatórios de tarefas
     */
    private JPanel criarPainelTarefas() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        
        // Tabela de tarefas
        String[] colunas = {"ID", "Título", "Projeto", "Status", "Data Prevista", "Atrasada"};
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable tabela = new JTable(modelo);
        tabela.setFont(new Font("Arial", Font.PLAIN, 12));
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabela.setRowHeight(25);
        
        // Carrega dados das tarefas
        try {
            List<model.Tarefa> tarefas = tarefaDAO.listarTodas();
            for (model.Tarefa tarefa : tarefas) {
                Object[] linha = {
                    tarefa.getId(),
                    tarefa.getTitulo(),
                    tarefa.getProjeto() != null ? tarefa.getProjeto().getNome() : "N/A",
                    tarefa.getStatus().getDescricao(),
                    tarefa.getDataFimPrevista() != null ? tarefa.getDataFimPrevista().toString() : "N/A",
                    tarefa.isAtrasada() ? "Sim" : "Não"
                };
                modelo.addRow(linha);
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar tarefas: " + e.getMessage());
        }
        
        JScrollPane scrollPane = new JScrollPane(tabela);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    /**
     * Cria o painel de logs de login
     */
    private JPanel criarPainelLogs() {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBackground(Color.WHITE);
        
        // Tabela de logs
        String[] colunas = {"ID", "Usuário", "Data/Hora", "IP", "Sucesso"};
        DefaultTableModel modelo = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        JTable tabela = new JTable(modelo);
        tabela.setFont(new Font("Arial", Font.PLAIN, 12));
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        tabela.setRowHeight(25);
        
        // Carrega dados dos logs
        try {
            List<LogLoginDAO.LogLogin> logs = logLoginDAO.listarTodos();
            for (LogLoginDAO.LogLogin log : logs) {
                Object[] linha = {
                    log.getId(),
                    log.getUsuarioNome() != null ? log.getUsuarioNome() : "N/A",
                    log.getDataLogin() != null ? log.getDataLogin().toString() : "N/A",
                    log.getIpAddress() != null ? log.getIpAddress() : "N/A",
                    log.isSucesso() ? "Sim" : "Não"
                };
                modelo.addRow(linha);
            }
        } catch (Exception e) {
            System.err.println("Erro ao carregar logs: " + e.getMessage());
        }
        
        JScrollPane scrollPane = new JScrollPane(tabela);
        painel.add(scrollPane, BorderLayout.CENTER);
        
        return painel;
    }
    
    // Métodos para obter estatísticas
    private int obterTotalProjetos() {
        try {
            int[] stats = projetoDAO.obterEstatisticas();
            return stats[0]; // Total
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int obterProjetosEmAndamento() {
        try {
            int[] stats = projetoDAO.obterEstatisticas();
            return stats[2]; // Em andamento
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int obterProjetosConcluidos() {
        try {
            int[] stats = projetoDAO.obterEstatisticas();
            return stats[3]; // Concluídos
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int obterProjetosAtrasados() {
        try {
            List<model.Projeto> projetosAtrasados = projetoDAO.listarAtrasados();
            return projetosAtrasados.size();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int obterTotalTarefas() {
        try {
            List<model.Tarefa> tarefas = tarefaDAO.listarTodas();
            return tarefas.size();
        } catch (Exception e) {
            return 0;
        }
    }
    
    private int obterLoginsHoje() {
        try {
            int[] stats = logLoginDAO.obterEstatisticas();
            return stats[1]; // Logins hoje
        } catch (Exception e) {
            return 0;
        }
    }
}
