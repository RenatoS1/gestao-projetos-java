import dao.DatabaseConnection;
import view.TelaLogin;

/**
 * Classe principal do Sistema de Gestão de Projetos e Equipes
 * Ponto de entrada da aplicação
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("🚀 Iniciando Sistema de Gestão de Projetos e Equipes...");
        
        // Testa a conexão com o banco de dados
        if (!DatabaseConnection.testConnection()) {
            System.err.println("❌ ERRO: Não foi possível conectar ao banco de dados MySQL!");
            System.err.println("📋 Verifique se:");
            System.err.println("   - O MySQL está rodando");
            System.err.println("   - O banco 'gestao_projetos' existe");
            System.err.println("   - As credenciais estão corretas no DatabaseConnection.java");
            System.err.println("   - O script SQL foi executado");
            System.exit(1);
        }
        
        System.out.println("✅ Conexão com banco de dados estabelecida com sucesso!");
        System.out.println("📊 Informações do pool de conexões: " + DatabaseConnection.getPoolInfo());
        
        // Configura o look and feel do sistema
        try {
            // javax.swing.UIManager.setLookAndFeel(javax.swing.UIManager.getSystemLookAndFeel());
        } catch (Exception e) {
            System.err.println("⚠️ Aviso: Erro ao configurar look and feel: " + e.getMessage());
        }
        
        // Executa a aplicação na EDT (Event Dispatch Thread)
        javax.swing.SwingUtilities.invokeLater(() -> {
            try {
                System.out.println("🖥️ Abrindo interface gráfica...");
                new TelaLogin().setVisible(true);
                System.out.println("✅ Sistema iniciado com sucesso!");
            } catch (Exception e) {
                System.err.println("❌ Erro ao iniciar interface gráfica: " + e.getMessage());
                e.printStackTrace();
                System.exit(1);
            }
        });
        
        // Adiciona hook para fechar o pool de conexões ao sair
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("🔒 Fechando pool de conexões...");
            DatabaseConnection.closeDataSource();
            System.out.println("👋 Sistema finalizado!");
        }));
    }
}
