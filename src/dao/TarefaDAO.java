package dao;

import model.Tarefa;
import model.StatusTarefa;
import model.Projeto;
import model.Usuario;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para operações com tarefas no banco de dados
 * Implementa operações CRUD (Create, Read, Update, Delete) para tarefas
 */
public class TarefaDAO {
    
    /**
     * Insere uma nova tarefa no banco de dados
     * @param tarefa - tarefa a ser inserida
     * @return true se inserida com sucesso, false caso contrário
     */
    public boolean inserir(Tarefa tarefa) {
        String sql = "INSERT INTO tarefas (titulo, descricao, projeto_id, responsavel_id, status, data_inicio, data_fim_prevista) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, tarefa.getTitulo());
            stmt.setString(2, tarefa.getDescricao());
            stmt.setInt(3, tarefa.getProjetoId());
            stmt.setInt(4, tarefa.getResponsavelId());
            stmt.setString(5, tarefa.getStatus().toDatabaseString());
            
            if (tarefa.getDataInicio() != null) {
                stmt.setDate(6, Date.valueOf(tarefa.getDataInicio()));
            } else {
                stmt.setNull(6, Types.DATE);
            }
            
            if (tarefa.getDataFimPrevista() != null) {
                stmt.setDate(7, Date.valueOf(tarefa.getDataFimPrevista()));
            } else {
                stmt.setNull(7, Types.DATE);
            }
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Obtém o ID gerado
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        tarefa.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao inserir tarefa: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Busca uma tarefa pelo ID
     * @param id - ID da tarefa
     * @return Tarefa encontrada ou null se não encontrada
     */
    public Tarefa buscarPorId(int id) {
        String sql = "SELECT t.*, p.nome as projeto_nome, u.nome as responsavel_nome " +
                    "FROM tarefas t " +
                    "LEFT JOIN projetos p ON t.projeto_id = p.id " +
                    "LEFT JOIN usuarios u ON t.responsavel_id = u.id " +
                    "WHERE t.id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarTarefaDoResultSet(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar tarefa por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lista todas as tarefas
     * @return Lista de tarefas
     */
    public List<Tarefa> listarTodas() {
        String sql = "SELECT t.*, p.nome as projeto_nome, u.nome as responsavel_nome " +
                    "FROM tarefas t " +
                    "LEFT JOIN projetos p ON t.projeto_id = p.id " +
                    "LEFT JOIN usuarios u ON t.responsavel_id = u.id " +
                    "ORDER BY t.data_criacao DESC";
        List<Tarefa> tarefas = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                tarefas.add(criarTarefaDoResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar tarefas: " + e.getMessage());
        }
        
        return tarefas;
    }
    
    /**
     * Lista tarefas por projeto
     * @param projetoId - ID do projeto
     * @return Lista de tarefas do projeto
     */
    public List<Tarefa> listarPorProjeto(int projetoId) {
        String sql = "SELECT t.*, p.nome as projeto_nome, u.nome as responsavel_nome " +
                    "FROM tarefas t " +
                    "LEFT JOIN projetos p ON t.projeto_id = p.id " +
                    "LEFT JOIN usuarios u ON t.responsavel_id = u.id " +
                    "WHERE t.projeto_id = ? " +
                    "ORDER BY t.data_criacao DESC";
        List<Tarefa> tarefas = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, projetoId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tarefas.add(criarTarefaDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar tarefas por projeto: " + e.getMessage());
        }
        
        return tarefas;
    }
    
    /**
     * Lista tarefas por responsável
     * @param responsavelId - ID do responsável
     * @return Lista de tarefas do responsável
     */
    public List<Tarefa> listarPorResponsavel(int responsavelId) {
        String sql = "SELECT t.*, p.nome as projeto_nome, u.nome as responsavel_nome " +
                    "FROM tarefas t " +
                    "LEFT JOIN projetos p ON t.projeto_id = p.id " +
                    "LEFT JOIN usuarios u ON t.responsavel_id = u.id " +
                    "WHERE t.responsavel_id = ? " +
                    "ORDER BY t.data_criacao DESC";
        List<Tarefa> tarefas = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, responsavelId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tarefas.add(criarTarefaDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar tarefas por responsável: " + e.getMessage());
        }
        
        return tarefas;
    }
    
    /**
     * Lista tarefas por status
     * @param status - status das tarefas
     * @return Lista de tarefas com o status especificado
     */
    public List<Tarefa> listarPorStatus(StatusTarefa status) {
        String sql = "SELECT t.*, p.nome as projeto_nome, u.nome as responsavel_nome " +
                    "FROM tarefas t " +
                    "LEFT JOIN projetos p ON t.projeto_id = p.id " +
                    "LEFT JOIN usuarios u ON t.responsavel_id = u.id " +
                    "WHERE t.status = ? " +
                    "ORDER BY t.data_criacao DESC";
        List<Tarefa> tarefas = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, status.toDatabaseString());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    tarefas.add(criarTarefaDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar tarefas por status: " + e.getMessage());
        }
        
        return tarefas;
    }
    
    /**
     * Lista tarefas atrasadas
     * @return Lista de tarefas atrasadas
     */
    public List<Tarefa> listarAtrasadas() {
        String sql = "SELECT t.*, p.nome as projeto_nome, u.nome as responsavel_nome " +
                    "FROM tarefas t " +
                    "LEFT JOIN projetos p ON t.projeto_id = p.id " +
                    "LEFT JOIN usuarios u ON t.responsavel_id = u.id " +
                    "WHERE t.data_fim_prevista < CURDATE() " +
                    "AND t.status IN ('pendente', 'em_execucao') " +
                    "ORDER BY t.data_fim_prevista ASC";
        List<Tarefa> tarefas = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                tarefas.add(criarTarefaDoResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar tarefas atrasadas: " + e.getMessage());
        }
        
        return tarefas;
    }
    
    /**
     * Atualiza uma tarefa existente
     * @param tarefa - tarefa com dados atualizados
     * @return true se atualizada com sucesso, false caso contrário
     */
    public boolean atualizar(Tarefa tarefa) {
        String sql = "UPDATE tarefas SET titulo = ?, descricao = ?, projeto_id = ?, " +
                    "responsavel_id = ?, status = ?, data_inicio = ?, data_fim_prevista = ?, data_fim_real = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, tarefa.getTitulo());
            stmt.setString(2, tarefa.getDescricao());
            stmt.setInt(3, tarefa.getProjetoId());
            stmt.setInt(4, tarefa.getResponsavelId());
            stmt.setString(5, tarefa.getStatus().toDatabaseString());
            
            if (tarefa.getDataInicio() != null) {
                stmt.setDate(6, Date.valueOf(tarefa.getDataInicio()));
            } else {
                stmt.setNull(6, Types.DATE);
            }
            
            if (tarefa.getDataFimPrevista() != null) {
                stmt.setDate(7, Date.valueOf(tarefa.getDataFimPrevista()));
            } else {
                stmt.setNull(7, Types.DATE);
            }
            
            if (tarefa.getDataFimReal() != null) {
                stmt.setDate(8, Date.valueOf(tarefa.getDataFimReal()));
            } else {
                stmt.setNull(8, Types.DATE);
            }
            
            stmt.setInt(9, tarefa.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar tarefa: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove uma tarefa
     * @param id - ID da tarefa a ser removida
     * @return true se removida com sucesso, false caso contrário
     */
    public boolean remover(int id) {
        String sql = "DELETE FROM tarefas WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao remover tarefa: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Marca uma tarefa como concluída
     * @param id - ID da tarefa
     * @return true se marcada com sucesso, false caso contrário
     */
    public boolean marcarComoConcluida(int id) {
        String sql = "UPDATE tarefas SET status = 'concluida', data_fim_real = CURDATE() WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao marcar tarefa como concluída: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Marca uma tarefa como cancelada
     * @param id - ID da tarefa
     * @return true se marcada com sucesso, false caso contrário
     */
    public boolean marcarComoCancelada(int id) {
        String sql = "UPDATE tarefas SET status = 'cancelada' WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao marcar tarefa como cancelada: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Obtém estatísticas das tarefas de um usuário
     * @param responsavelId - ID do responsável
     * @return Array com [total, pendentes, em_execucao, concluidas, canceladas]
     */
    public int[] obterEstatisticasDoResponsavel(int responsavelId) {
        String sql = "SELECT " +
                    "COUNT(*) as total, " +
                    "SUM(CASE WHEN status = 'pendente' THEN 1 ELSE 0 END) as pendentes, " +
                    "SUM(CASE WHEN status = 'em_execucao' THEN 1 ELSE 0 END) as em_execucao, " +
                    "SUM(CASE WHEN status = 'concluida' THEN 1 ELSE 0 END) as concluidas, " +
                    "SUM(CASE WHEN status = 'cancelada' THEN 1 ELSE 0 END) as canceladas " +
                    "FROM tarefas WHERE responsavel_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, responsavelId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new int[]{
                        rs.getInt("total"),
                        rs.getInt("pendentes"),
                        rs.getInt("em_execucao"),
                        rs.getInt("concluidas"),
                        rs.getInt("canceladas")
                    };
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao obter estatísticas das tarefas: " + e.getMessage());
        }
        
        return new int[]{0, 0, 0, 0, 0};
    }
    
    /**
     * Cria um objeto Tarefa a partir de um ResultSet
     * @param rs - ResultSet com os dados da tarefa
     * @return Tarefa criada
     * @throws SQLException se houver erro ao acessar os dados
     */
    private Tarefa criarTarefaDoResultSet(ResultSet rs) throws SQLException {
        Tarefa tarefa = new Tarefa();
        tarefa.setId(rs.getInt("id"));
        tarefa.setTitulo(rs.getString("titulo"));
        tarefa.setDescricao(rs.getString("descricao"));
        tarefa.setProjetoId(rs.getInt("projeto_id"));
        tarefa.setResponsavelId(rs.getInt("responsavel_id"));
        tarefa.setStatus(StatusTarefa.fromString(rs.getString("status")));
        
        // Converte Date para LocalDate
        Date dataInicio = rs.getDate("data_inicio");
        if (dataInicio != null) {
            tarefa.setDataInicio(dataInicio.toLocalDate());
        }
        
        Date dataFimPrevista = rs.getDate("data_fim_prevista");
        if (dataFimPrevista != null) {
            tarefa.setDataFimPrevista(dataFimPrevista.toLocalDate());
        }
        
        Date dataFimReal = rs.getDate("data_fim_real");
        if (dataFimReal != null) {
            tarefa.setDataFimReal(dataFimReal.toLocalDate());
        }
        
        // Converte Timestamp para LocalDateTime
        Timestamp timestamp = rs.getTimestamp("data_criacao");
        if (timestamp != null) {
            tarefa.setDataCriacao(timestamp.toLocalDateTime());
        }
        
        // Se houver dados do projeto, cria o objeto
        String projetoNome = rs.getString("projeto_nome");
        if (projetoNome != null) {
            Projeto projeto = new Projeto();
            projeto.setId(tarefa.getProjetoId());
            projeto.setNome(projetoNome);
            tarefa.setProjeto(projeto);
        }
        
        // Se houver dados do responsável, cria o objeto
        String responsavelNome = rs.getString("responsavel_nome");
        if (responsavelNome != null) {
            Usuario responsavel = new Usuario();
            responsavel.setId(tarefa.getResponsavelId());
            responsavel.setNome(responsavelNome);
            tarefa.setResponsavel(responsavel);
        }
        
        return tarefa;
    }
}
