package dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Classe responsável por gerenciar a conexão com o banco de dados MySQL
 * Utiliza HikariCP para pool de conexões para melhor performance
 */
public class DatabaseConnection {
    private static HikariDataSource dataSource;
    private static final String DB_URL = "jdbc:mysql://localhost:3306/gestao_projetos";
    private static final String DB_USER = "gestao";
    private static final String DB_PASSWORD = "123456"; // Altere para sua senha do MySQL
    private static final String DB_DRIVER = "com.mysql.cj.jdbc.Driver";

    static {
        try {
            // Configuração do HikariCP
            HikariConfig config = new HikariConfig();
            config.setJdbcUrl(DB_URL);
            config.setUsername(DB_USER);
            config.setPassword(DB_PASSWORD);
            config.setDriverClassName(DB_DRIVER);
            
            // Configurações do pool de conexões
            config.setMaximumPoolSize(10);
            config.setMinimumIdle(5);
            config.setConnectionTimeout(30000);
            config.setIdleTimeout(600000);
            config.setMaxLifetime(1800000);
            config.setLeakDetectionThreshold(60000);
            
            // Configurações específicas do MySQL
            config.addDataSourceProperty("cachePrepStmts", "true");
            config.addDataSourceProperty("prepStmtCacheSize", "250");
            config.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
            config.addDataSourceProperty("useServerPrepStmts", "true");
            config.addDataSourceProperty("useLocalSessionState", "true");
            config.addDataSourceProperty("rewriteBatchedStatements", "true");
            config.addDataSourceProperty("cacheResultSetMetadata", "true");
            config.addDataSourceProperty("cacheServerConfiguration", "true");
            config.addDataSourceProperty("elideSetAutoCommits", "true");
            config.addDataSourceProperty("maintainTimeStats", "false");
            
            dataSource = new HikariDataSource(config);
            
            System.out.println("✅ Conexão com banco de dados configurada com sucesso!");
            
        } catch (Exception e) {
            System.err.println("❌ Erro ao configurar conexão com banco de dados: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Obtém uma conexão do pool
     * @return Connection - conexão com o banco de dados
     * @throws SQLException se houver erro ao obter conexão
     */
    public static Connection getConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource não foi inicializado corretamente");
        }
        return dataSource.getConnection();
    }

    /**
     * Fecha a conexão (retorna para o pool)
     * @param connection - conexão a ser fechada
     */
    public static void closeConnection(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.err.println("Erro ao fechar conexão: " + e.getMessage());
            }
        }
    }

    /**
     * Fecha o DataSource e todas as conexões
     */
    public static void closeDataSource() {
        if (dataSource != null && !dataSource.isClosed()) {
            dataSource.close();
            System.out.println("🔒 Pool de conexões fechado");
        }
    }

    /**
     * Testa a conexão com o banco de dados
     * @return true se a conexão estiver funcionando
     */
    public static boolean testConnection() {
        try (Connection conn = getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("❌ Erro ao testar conexão: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtém informações sobre o pool de conexões
     */
    public static String getPoolInfo() {
        if (dataSource == null) {
            return "DataSource não inicializado";
        }
        
        return String.format(
            "Pool Status - Ativo: %d, Idle: %d, Total: %d, Aguardando: %d",
            dataSource.getHikariPoolMXBean().getActiveConnections(),
            dataSource.getHikariPoolMXBean().getIdleConnections(),
            dataSource.getHikariPoolMXBean().getTotalConnections(),
            dataSource.getHikariPoolMXBean().getThreadsAwaitingConnection()
        );
    }
}
