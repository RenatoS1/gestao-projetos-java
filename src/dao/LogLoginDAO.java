package dao;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para operações com logs de login no banco de dados
 * Registra tentativas de login para auditoria e segurança
 */
public class LogLoginDAO {
    
    /**
     * Registra uma tentativa de login
     * @param usuarioId - ID do usuário
     * @param ipAddress - Endereço IP da tentativa
     * @param sucesso - true se login foi bem-sucedido, false caso contrário
     * @return true se registrado com sucesso, false caso contrário
     */
    public boolean registrarLogin(int usuarioId, String ipAddress, boolean sucesso) {
        String sql = "INSERT INTO logs_login (usuario_id, ip_address, sucesso) VALUES (?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioId);
            stmt.setString(2, ipAddress);
            stmt.setBoolean(3, sucesso);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao registrar log de login: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Lista logs de login de um usuário
     * @param usuarioId - ID do usuário
     * @return Lista de logs do usuário
     */
    public List<LogLogin> listarPorUsuario(int usuarioId) {
        String sql = "SELECT ll.*, u.nome as usuario_nome FROM logs_login ll " +
                    "LEFT JOIN usuarios u ON ll.usuario_id = u.id " +
                    "WHERE ll.usuario_id = ? " +
                    "ORDER BY ll.data_login DESC";
        List<LogLogin> logs = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    logs.add(criarLogDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar logs por usuário: " + e.getMessage());
        }
        
        return logs;
    }
    
    /**
     * Lista todos os logs de login
     * @return Lista de todos os logs
     */
    public List<LogLogin> listarTodos() {
        String sql = "SELECT ll.*, u.nome as usuario_nome FROM logs_login ll " +
                    "LEFT JOIN usuarios u ON ll.usuario_id = u.id " +
                    "ORDER BY ll.data_login DESC";
        List<LogLogin> logs = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                logs.add(criarLogDoResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar todos os logs: " + e.getMessage());
        }
        
        return logs;
    }
    
    /**
     * Lista logs de login de hoje
     * @return Lista de logs de hoje
     */
    public List<LogLogin> listarHoje() {
        String sql = "SELECT ll.*, u.nome as usuario_nome FROM logs_login ll " +
                    "LEFT JOIN usuarios u ON ll.usuario_id = u.id " +
                    "WHERE DATE(ll.data_login) = CURDATE() " +
                    "ORDER BY ll.data_login DESC";
        List<LogLogin> logs = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                logs.add(criarLogDoResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar logs de hoje: " + e.getMessage());
        }
        
        return logs;
    }
    
    /**
     * Obtém estatísticas de login
     * @return Array com [total_logins, logins_hoje, logins_sucesso, logins_falha]
     */
    public int[] obterEstatisticas() {
        String sql = "SELECT " +
                    "COUNT(*) as total_logins, " +
                    "SUM(CASE WHEN DATE(data_login) = CURDATE() THEN 1 ELSE 0 END) as logins_hoje, " +
                    "SUM(CASE WHEN sucesso = true THEN 1 ELSE 0 END) as logins_sucesso, " +
                    "SUM(CASE WHEN sucesso = false THEN 1 ELSE 0 END) as logins_falha " +
                    "FROM logs_login";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return new int[]{
                    rs.getInt("total_logins"),
                    rs.getInt("logins_hoje"),
                    rs.getInt("logins_sucesso"),
                    rs.getInt("logins_falha")
                };
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao obter estatísticas de login: " + e.getMessage());
        }
        
        return new int[]{0, 0, 0, 0};
    }
    
    /**
     * Cria um objeto LogLogin a partir de um ResultSet
     * @param rs - ResultSet com os dados do log
     * @return LogLogin criado
     * @throws SQLException se houver erro ao acessar os dados
     */
    private LogLogin criarLogDoResultSet(ResultSet rs) throws SQLException {
        LogLogin log = new LogLogin();
        log.setId(rs.getInt("id"));
        log.setUsuarioId(rs.getInt("usuario_id"));
        log.setIpAddress(rs.getString("ip_address"));
        log.setSucesso(rs.getBoolean("sucesso"));
        
        // Converte Timestamp para LocalDateTime
        Timestamp timestamp = rs.getTimestamp("data_login");
        if (timestamp != null) {
            log.setDataLogin(timestamp.toLocalDateTime());
        }
        
        // Se houver nome do usuário, define
        String usuarioNome = rs.getString("usuario_nome");
        if (usuarioNome != null) {
            log.setUsuarioNome(usuarioNome);
        }
        
        return log;
    }
    
    /**
     * Classe interna para representar um log de login
     */
    public static class LogLogin {
        private int id;
        private int usuarioId;
        private String usuarioNome;
        private LocalDateTime dataLogin;
        private String ipAddress;
        private boolean sucesso;
        
        // Getters e Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        
        public int getUsuarioId() { return usuarioId; }
        public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }
        
        public String getUsuarioNome() { return usuarioNome; }
        public void setUsuarioNome(String usuarioNome) { this.usuarioNome = usuarioNome; }
        
        public LocalDateTime getDataLogin() { return dataLogin; }
        public void setDataLogin(LocalDateTime dataLogin) { this.dataLogin = dataLogin; }
        
        public String getIpAddress() { return ipAddress; }
        public void setIpAddress(String ipAddress) { this.ipAddress = ipAddress; }
        
        public boolean isSucesso() { return sucesso; }
        public void setSucesso(boolean sucesso) { this.sucesso = sucesso; }
        
        @Override
        public String toString() {
            return "LogLogin{" +
                    "id=" + id +
                    ", usuarioId=" + usuarioId +
                    ", usuarioNome='" + usuarioNome + '\'' +
                    ", dataLogin=" + dataLogin +
                    ", ipAddress='" + ipAddress + '\'' +
                    ", sucesso=" + sucesso +
                    '}';
        }
    }
}
