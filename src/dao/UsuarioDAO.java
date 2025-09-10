package dao;

import model.Usuario;
import model.PerfilUsuario;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO (Data Access Object) para operações com usuários no banco de dados
 * Implementa operações CRUD (Create, Read, Update, Delete) para usuários
 */
public class UsuarioDAO {
    
    /**
     * Insere um novo usuário no banco de dados
     * @param usuario - usuário a ser inserido
     * @return true se inserido com sucesso, false caso contrário
     */
    public boolean inserir(Usuario usuario) {
        String sql = "INSERT INTO usuarios (nome, cpf, email, cargo, login, senha, perfil) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getCpf());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getCargo());
            stmt.setString(5, usuario.getLogin());
            stmt.setString(6, usuario.getSenha());
            stmt.setString(7, usuario.getPerfil().toDatabaseString());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Obtém o ID gerado
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        usuario.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao inserir usuário: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Busca um usuário pelo ID
     * @param id - ID do usuário
     * @return Usuario encontrado ou null se não encontrado
     */
    public Usuario buscarPorId(int id) {
        String sql = "SELECT * FROM usuarios WHERE id = ? AND ativo = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarUsuarioDoResultSet(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário por ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Busca um usuário pelo login (para autenticação)
     * @param login - login do usuário
     * @return Usuario encontrado ou null se não encontrado
     */
    public Usuario buscarPorLogin(String login) {
        String sql = "SELECT * FROM usuarios WHERE login = ? AND ativo = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, login);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return criarUsuarioDoResultSet(rs);
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao buscar usuário por login: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Lista todos os usuários ativos
     * @return Lista de usuários
     */
    public List<Usuario> listarTodos() {
        String sql = "SELECT * FROM usuarios WHERE ativo = true ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                usuarios.add(criarUsuarioDoResultSet(rs));
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários: " + e.getMessage());
        }
        
        return usuarios;
    }
    
    /**
     * Lista usuários por perfil
     * @param perfil - perfil dos usuários a serem listados
     * @return Lista de usuários com o perfil especificado
     */
    public List<Usuario> listarPorPerfil(PerfilUsuario perfil) {
        String sql = "SELECT * FROM usuarios WHERE perfil = ? AND ativo = true ORDER BY nome";
        List<Usuario> usuarios = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, perfil.toDatabaseString());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    usuarios.add(criarUsuarioDoResultSet(rs));
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao listar usuários por perfil: " + e.getMessage());
        }
        
        return usuarios;
    }
    
    /**
     * Atualiza um usuário existente
     * @param usuario - usuário com dados atualizados
     * @return true se atualizado com sucesso, false caso contrário
     */
    public boolean atualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET nome = ?, cpf = ?, email = ?, cargo = ?, login = ?, senha = ?, perfil = ? WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, usuario.getNome());
            stmt.setString(2, usuario.getCpf());
            stmt.setString(3, usuario.getEmail());
            stmt.setString(4, usuario.getCargo());
            stmt.setString(5, usuario.getLogin());
            stmt.setString(6, usuario.getSenha());
            stmt.setString(7, usuario.getPerfil().toDatabaseString());
            stmt.setInt(8, usuario.getId());
            
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao atualizar usuário: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Remove um usuário (soft delete - marca como inativo)
     * @param id - ID do usuário a ser removido
     * @return true se removido com sucesso, false caso contrário
     */
    public boolean remover(int id) {
        String sql = "UPDATE usuarios SET ativo = false WHERE id = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
            
        } catch (SQLException e) {
            System.err.println("Erro ao remover usuário: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Verifica se um login já existe
     * @param login - login a ser verificado
     * @param idExcluir - ID do usuário a ser excluído da verificação (para atualizações)
     * @return true se o login já existe, false caso contrário
     */
    public boolean loginExiste(String login, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE login = ? AND id != ? AND ativo = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, login);
            stmt.setInt(2, idExcluir);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao verificar se login existe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Verifica se um email já existe
     * @param email - email a ser verificado
     * @param idExcluir - ID do usuário a ser excluído da verificação (para atualizações)
     * @return true se o email já existe, false caso contrário
     */
    public boolean emailExiste(String email, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE email = ? AND id != ? AND ativo = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, email);
            stmt.setInt(2, idExcluir);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao verificar se email existe: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Verifica se um CPF já existe
     * @param cpf - CPF a ser verificado
     * @param idExcluir - ID do usuário a ser excluído da verificação (para atualizações)
     * @return true se o CPF já existe, false caso contrário
     */
    public boolean cpfExiste(String cpf, int idExcluir) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE cpf = ? AND id != ? AND ativo = true";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, cpf);
            stmt.setInt(2, idExcluir);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Erro ao verificar se CPF existe: " + e.getMessage());
        }
        
        return false;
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
        usuario.setPerfil(PerfilUsuario.fromString(rs.getString("perfil")));
        usuario.setAtivo(rs.getBoolean("ativo"));
        
        // Converte Timestamp para LocalDateTime
        Timestamp timestamp = rs.getTimestamp("data_criacao");
        if (timestamp != null) {
            usuario.setDataCriacao(timestamp.toLocalDateTime());
        }
        
        return usuario;
    }
}
