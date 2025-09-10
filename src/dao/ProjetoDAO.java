package dao;

import model.Projeto;
import model.StatusProjeto;
import model.Usuario;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para operações com projetos no banco de dados
 * Implementa operações CRUD (Create, Read, Update, Delete) para projetos
 */
public class ProjetoDAO {
    
    /**
     * Insere um novo projeto no banco de dados
     * @param projeto - projeto a ser inserido
     * @return true se inserido com sucesso, false caso contrário
     */
    public boolean inserir(Projeto projeto) {
        String sql = "INSERT INTO projetos (nome, descricao, data_inicio, data_fim_prevista, status, gerente_id) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, projeto.getNome());
            stmt.setString(2, projeto.getDescricao());
            stmt.setDate(3, Date.valueOf(projeto.getDataInicio()));
            stmt.setDate(4, Date.valueOf(projeto.getDataFimPrevista()));
            stmt.setString(5, projeto.getStatus().toDatabaseString());
            stmt.setInt(6, projeto.getGerenteId());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Obtém o ID gerado
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        projeto.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao inserir projeto: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Busca um projeto pelo ID
     * @param id - ID do projeto
     * @return Projeto encontrado ou null se não encontrado
     */
    public Projeto buscarPorId(int id) {
        String sql = "SELECT p.*, u.nome as gerente_nome FROM projetos p " +
                    "LEFT JOIN usuarios u ON p.gerente_id = u.id " +
                    "WHERE p.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarProjetoDoResultSet(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar projeto por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lista todos os projetos
     * @return Lista de projetos
     */
    public List<Projeto> listarTodos() {
        String sql = "SELECT p.*, u.nome as gerente_nome FROM projetos p " +
                    "LEFT JOIN usuarios u ON p.gerente_id = u.id " +
                    "ORDER BY p.data_criacao DESC";
        List<Projeto> projetos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                projetos.add(criarProjetoDoResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar projetos: " + e.getMessage());
        }
        
        return projetos;
    }
    
    /**
     * Lista projetos por status
     * @param status - status dos projetos a serem listados
     * @return Lista de projetos com o status especificado
     */
    public List<Projeto> listarPorStatus(StatusProjeto status) {
        String sql = "SELECT p.*, u.nome as gerente_nome FROM projetos p " +
                    "LEFT JOIN usuarios u ON p.gerente_id = u.id " +
                    "WHERE p.status = ? ORDER BY p.data_criacao DESC";
        List<Projeto> projetos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.toDatabaseString());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    projetos.add(criarProjetoDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar projetos por status: " + e.getMessage());
        }
        
        return projetos;
    }
    
    /**
     * Lista projetos de um gerente específico
     * @param gerenteId - ID do gerente
     * @return Lista de projetos do gerente
     */
    public List<Projeto> listarPorGerente(int gerenteId) {
        String sql = "SELECT p.*, u.nome as gerente_nome FROM projetos p " +
                    "LEFT JOIN usuarios u ON p.gerente_id = u.id " +
                    "WHERE p.gerente_id = ? ORDER BY p.data_criacao DESC";
        List<Projeto> projetos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, gerenteId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    projetos.add(criarProjetoDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar projetos por gerente: " + e.getMessage());
        }
        
        return projetos;
    }
    
    /**
     * Lista projetos atrasados
     * @return Lista de projetos atrasados
     */
    public List<Projeto> listarAtrasados() {
        String sql = "SELECT p.*, u.nome as gerente_nome FROM projetos p " +
                    "LEFT JOIN usuarios u ON p.gerente_id = u.id " +
                    "WHERE p.data_fim_prevista < CURDATE() " +
                    "AND p.status IN ('planejado', 'em_andamento') " +
                    "ORDER BY p.data_fim_prevista ASC";
        List<Projeto> projetos = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                projetos.add(criarProjetoDoResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar projetos atrasados: " + e.getMessage());
        }
        
        return projetos;
    }
    
    /**
     * Atualiza um projeto existente
     * @param projeto - projeto com dados atualizados
     * @return true se atualizado com sucesso, false caso contrário
     */
    public boolean atualizar(Projeto projeto) {
        String sql = "UPDATE projetos SET nome = ?, descricao = ?, data_inicio = ?, " +
                    "data_fim_prevista = ?, status = ?, gerente_id = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, projeto.getNome());
            stmt.setString(2, projeto.getDescricao());
            stmt.setDate(3, Date.valueOf(projeto.getDataInicio()));
            stmt.setDate(4, Date.valueOf(projeto.getDataFimPrevista()));
            stmt.setString(5, projeto.getStatus().toDatabaseString());
            stmt.setInt(6, projeto.getGerenteId());
            stmt.setInt(7, projeto.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar projeto: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove um projeto (cascade delete das tarefas)
     * @param id - ID do projeto a ser removido
     * @return true se removido com sucesso, false caso contrário
     */
    public boolean remover(int id) {
        String sql = "DELETE FROM projetos WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao remover projeto: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Cancela um projeto e todas suas tarefas
     * @param id - ID do projeto a ser cancelado
     * @return true se cancelado com sucesso, false caso contrário
     */
    public boolean cancelarProjeto(int id) {
        String sql = "UPDATE projetos SET status = 'cancelado' WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            boolean projetoCancelado = stmt.executeUpdate() > 0;
            
            if (projetoCancelado) {
                // Cancela todas as tarefas do projeto
                String sqlTarefas = "UPDATE tarefas SET status = 'cancelada' WHERE projeto_id = ?";
                try (PreparedStatement stmtTarefas = conn.prepareStatement(sqlTarefas)) {
                    stmtTarefas.setInt(1, id);
                    stmtTarefas.executeUpdate();
                }
            }
            
            return projetoCancelado;
            
        } catch (SQLException e) {
            System.err.println("Erro ao cancelar projeto: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Obtém estatísticas dos projetos
     * @return Array com [total, planejados, em_andamento, concluidos, cancelados]
     */
    public int[] obterEstatisticas() {
        String sql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'planejado' THEN 1 ELSE 0 END) as planejados, " +
                    "SUM(CASE WHEN status = 'em_andamento' THEN 1 ELSE 0 END) as em_andamento, " +
                    "SUM(CASE WHEN status = 'concluido' THEN 1 ELSE 0 END) as concluidos, " +
                    "SUM(CASE WHEN status = 'cancelado' THEN 1 ELSE 0 END) as cancelados " +
                    "FROM projetos";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            if (rs.next()) {
                return new int[]{
                    rs.getInt("total"),
                    rs.getInt("planejados"),
                    rs.getInt("em_andamento"),
                    rs.getInt("concluidos"),
                    rs.getInt("cancelados")
                };
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao obter estatísticas dos projetos: " + e.getMessage());
        }
        
        return new int[]{0, 0, 0, 0, 0};
    }
    
    /**
     * Cria um objeto Projeto a partir de um ResultSet
     * @param rs - ResultSet com os dados do projeto
     * @return Projeto criado
     * @throws SQLException se houver erro ao acessar os dados
     */
    private Projeto criarProjetoDoResultSet(ResultSet rs) throws SQLException {
        Projeto projeto = new Projeto();
        projeto.setId(rs.getInt("id"));
        projeto.setNome(rs.getString("nome"));
        projeto.setDescricao(rs.getString("descricao"));
        projeto.setDataInicio(rs.getDate("data_inicio").toLocalDate());
        projeto.setDataFimPrevista(rs.getDate("data_fim_prevista").toLocalDate());
        projeto.setStatus(StatusProjeto.fromString(rs.getString("status")));
        projeto.setGerenteId(rs.getInt("gerente_id"));
        
        // Converte Timestamp para LocalDateTime
        Timestamp timestamp = rs.getTimestamp("data_criacao");
        if (timestamp != null) {
            projeto.setDataCriacao(timestamp.toLocalDateTime());
        }
        
        // Se houver dados do gerente, cria o objeto
        String gerenteNome = rs.getString("gerente_nome");
        if (gerenteNome != null) {
            Usuario gerente = new Usuario();
            gerente.setId(projeto.getGerenteId());
            gerente.setNome(gerenteNome);
            projeto.setGerente(gerente);
        }
        
        return projeto;
    }
}
