package dao;

import model.Equipe;
import model.Usuario;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para operações com equipes no banco de dados
 * Implementa operações CRUD (Create, Read, Update, Delete) para equipes
 */
public class EquipeDAO {
    
    /**
     * Insere uma nova equipe no banco de dados
     * @param equipe - equipe a ser inserida
     * @return true se inserida com sucesso, false caso contrário
     */
    public boolean inserir(Equipe equipe) {
        String sql = "INSERT INTO equipes (nome, descricao) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, equipe.getNome());
            stmt.setString(2, equipe.getDescricao());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Obtém o ID gerado
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        equipe.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao inserir equipe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Busca uma equipe pelo ID
     * @param id - ID da equipe
     * @return Equipe encontrada ou null se não encontrada
     */
    public Equipe buscarPorId(int id) {
        String sql = "SELECT * FROM equipes WHERE id = ? AND ativo = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Equipe equipe = criarEquipeDoResultSet(rs);
                    // Carrega os membros da equipe
                    equipe.setMembros(listarMembros(equipe.getId()));
                    return equipe;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar equipe por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lista todas as equipes ativas
     * @return Lista de equipes
     */
    public List<Equipe> listarTodas() {
        String sql = "SELECT * FROM equipes WHERE ativo = true ORDER BY nome";
        List<Equipe> equipes = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                Equipe equipe = criarEquipeDoResultSet(rs);
                // Carrega os membros da equipe
                equipe.setMembros(listarMembros(equipe.getId()));
                equipes.add(equipe);
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar equipes: " + e.getMessage());
        }
        
        return equipes;
    }
    
    /**
     * Atualiza uma equipe existente
     * @param equipe - equipe com dados atualizados
     * @return true se atualizada com sucesso, false caso contrário
     */
    public boolean atualizar(Equipe equipe) {
        String sql = "UPDATE equipes SET nome = ?, descricao = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, equipe.getNome());
            stmt.setString(2, equipe.getDescricao());
            stmt.setInt(3, equipe.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar equipe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove uma equipe (soft delete - marca como inativa)
     * @param id - ID da equipe a ser removida
     * @return true se removida com sucesso, false caso contrário
     */
    public boolean remover(int id) {
        String sql = "UPDATE equipes SET ativo = false WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao remover equipe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Adiciona um membro à equipe
     * @param equipeId - ID da equipe
     * @param usuarioId - ID do usuário
     * @return true se adicionado com sucesso, false caso contrário
     */
    public boolean adicionarMembro(int equipeId, int usuarioId) {
        String sql = "INSERT INTO equipe_usuario (equipe_id, usuario_id) VALUES (?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, equipeId);
            stmt.setInt(2, usuarioId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao adicionar membro à equipe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove um membro da equipe
     * @param equipeId - ID da equipe
     * @param usuarioId - ID do usuário
     * @return true se removido com sucesso, false caso contrário
     */
    public boolean removerMembro(int equipeId, int usuarioId) {
        String sql = "DELETE FROM equipe_usuario WHERE equipe_id = ? AND usuario_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, equipeId);
            stmt.setInt(2, usuarioId);
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao remover membro da equipe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Lista os membros de uma equipe
     * @param equipeId - ID da equipe
     * @return Lista de usuários membros da equipe
     */
    public List<Usuario> listarMembros(int equipeId) {
        String sql = "SELECT u.* FROM usuarios u " +
                    "INNER JOIN equipe_usuario eu ON u.id = eu.usuario_id " +
                    "WHERE eu.equipe_id = ? AND u.ativo = true " +
                    "ORDER BY u.nome";
        List<Usuario> membros = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, equipeId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    membros.add(criarUsuarioDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar membros da equipe: " + e.getMessage());
        }
        
        return membros;
    }
    
    /**
     * Lista as equipes de um usuário
     * @param usuarioId - ID do usuário
     * @return Lista de equipes do usuário
     */
    public List<Equipe> listarEquipesDoUsuario(int usuarioId) {
        String sql = "SELECT e.* FROM equipes e " +
                    "INNER JOIN equipe_usuario eu ON e.id = eu.equipe_id " +
                    "WHERE eu.usuario_id = ? AND e.ativo = true " +
                    "ORDER BY e.nome";
        List<Equipe> equipes = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, usuarioId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    equipes.add(criarEquipeDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar equipes do usuário: " + e.getMessage());
        }
        
        return equipes;
    }
    
    /**
     * Verifica se um usuário é membro de uma equipe
     * @param equipeId - ID da equipe
     * @param usuarioId - ID do usuário
     * @return true se o usuário é membro da equipe, false caso contrário
     */
    public boolean isMembro(int equipeId, int usuarioId) {
        String sql = "SELECT COUNT(*) FROM equipe_usuario WHERE equipe_id = ? AND usuario_id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, equipeId);
            stmt.setInt(2, usuarioId);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao verificar se usuário é membro da equipe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Cria um objeto Equipe a partir de um ResultSet
     * @param rs - ResultSet com os dados da equipe
     * @return Equipe criada
     * @throws SQLException se houver erro ao acessar os dados
     */
    private Equipe criarEquipeDoResultSet(ResultSet rs) throws SQLException {
        Equipe equipe = new Equipe();
        equipe.setId(rs.getInt("id"));
        equipe.setNome(rs.getString("nome"));
        equipe.setDescricao(rs.getString("descricao"));
        equipe.setAtivo(rs.getBoolean("ativo"));
        
        // Converte Timestamp para LocalDateTime
        Timestamp timestamp = rs.getTimestamp("data_criacao");
        if (timestamp != null) {
            equipe.setDataCriacao(timestamp.toLocalDateTime());
        }
        
        return equipe;
    }
    
    /**
     * Cria um objeto Usuario a partir de um ResultSet
     * @param rs - ResultSet com os dados do usuário
     * @return Usuario criado
     * @throws SQLException se houver erro ao acessar os dados
     */
    private Usuario criarUsuarioDoResultSet(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNome(rs.getString("nome"));
        usuario.setCpf(rs.getString("cpf"));
        usuario.setEmail(rs.getString("email"));
        usuario.setCargo(rs.getString("cargo"));
        usuario.setLogin(rs.getString("login"));
        usuario.setSenha(rs.getString("senha"));
        usuario.setAtivo(rs.getBoolean("ativo"));
        
        return usuario;
    }
}
