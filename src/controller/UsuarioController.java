package controller;

import dao.UsuarioDAO;
import model.Usuario;
import model.PerfilUsuario;
import java.util.List;

/**
 * Controller para gerenciar operações relacionadas a usuários
 * Implementa a lógica de negócio e validações
 */
public class UsuarioController {
    private UsuarioDAO usuarioDAO;
    
    public UsuarioController() {
        this.usuarioDAO = new UsuarioDAO();
    }
    
    /**
     * Autentica um usuário no sistema
     * @param login - login do usuário
     * @param senha - senha do usuário
     * @return Usuario autenticado ou null se credenciais inválidas
     */
    public Usuario autenticar(String login, String senha) {
        if (login == null || login.trim().isEmpty()) {
            System.err.println("❌ Login não pode ser vazio");
            return null;
        }
        
        if (senha == null || senha.trim().isEmpty()) {
            System.err.println("❌ Senha não pode ser vazia");
            return null;
        }
        
        Usuario usuario = usuarioDAO.buscarPorLogin(login);
        
        if (usuario == null) {
            System.err.println("❌ Usuário não encontrado: " + login);
            return null;
        }
        
        if (!usuario.isAtivo()) {
            System.err.println("❌ Usuário inativo: " + login);
            return null;
        }
        
        // Para este protótipo, comparação simples de senha
        // Em produção, usar hash com salt (BCrypt, Argon2, etc.)
        if (!senha.equals(usuario.getSenha())) {
            System.err.println("❌ Senha incorreta para usuário: " + login);
            return null;
        }
        
        System.out.println("✅ Login realizado com sucesso: " + usuario.getNome() + " (" + usuario.getPerfil() + ")");
        return usuario;
    }
    
    /**
     * Cria um novo usuário
     * @param usuario - dados do usuário
     * @return true se criado com sucesso, false caso contrário
     */
    public boolean criarUsuario(Usuario usuario) {
        // Validações
        if (!validarUsuario(usuario)) {
            return false;
        }
        
        // Verifica se login já existe
        if (usuarioDAO.loginExiste(usuario.getLogin(), 0)) {
            System.err.println("❌ Login já existe: " + usuario.getLogin());
            return false;
        }
        
        // Verifica se email já existe
        if (usuarioDAO.emailExiste(usuario.getEmail(), 0)) {
            System.err.println("❌ Email já existe: " + usuario.getEmail());
            return false;
        }
        
        // Verifica se CPF já existe
        if (usuarioDAO.cpfExiste(usuario.getCpf(), 0)) {
            System.err.println("❌ CPF já existe: " + usuario.getCpf());
            return false;
        }
        
        boolean sucesso = usuarioDAO.inserir(usuario);
        if (sucesso) {
            System.out.println("✅ Usuário criado com sucesso: " + usuario.getNome());
        } else {
            System.err.println("❌ Erro ao criar usuário: " + usuario.getNome());
        }
        
        return sucesso;
    }
    
    /**
     * Atualiza um usuário existente
     * @param usuario - dados atualizados do usuário
     * @return true se atualizado com sucesso, false caso contrário
     */
    public boolean atualizarUsuario(Usuario usuario) {
        // Validações
        if (!validarUsuario(usuario)) {
            return false;
        }
        
        // Verifica se login já existe (excluindo o próprio usuário)
        if (usuarioDAO.loginExiste(usuario.getLogin(), usuario.getId())) {
            System.err.println("❌ Login já existe: " + usuario.getLogin());
            return false;
        }
        
        // Verifica se email já existe (excluindo o próprio usuário)
        if (usuarioDAO.emailExiste(usuario.getEmail(), usuario.getId())) {
            System.err.println("❌ Email já existe: " + usuario.getEmail());
            return false;
        }
        
        // Verifica se CPF já existe (excluindo o próprio usuário)
        if (usuarioDAO.cpfExiste(usuario.getCpf(), usuario.getId())) {
            System.err.println("❌ CPF já existe: " + usuario.getCpf());
            return false;
        }
        
        boolean sucesso = usuarioDAO.atualizar(usuario);
        if (sucesso) {
            System.out.println("✅ Usuário atualizado com sucesso: " + usuario.getNome());
        } else {
            System.err.println("❌ Erro ao atualizar usuário: " + usuario.getNome());
        }
        
        return sucesso;
    }
    
    /**
     * Remove um usuário (soft delete)
     * @param id - ID do usuário
     * @return true se removido com sucesso, false caso contrário
     */
    public boolean removerUsuario(int id) {
        Usuario usuario = usuarioDAO.buscarPorId(id);
        if (usuario == null) {
            System.err.println("❌ Usuário não encontrado: " + id);
            return false;
        }
        
        boolean sucesso = usuarioDAO.remover(id);
        if (sucesso) {
            System.out.println("✅ Usuário removido com sucesso: " + usuario.getNome());
        } else {
            System.err.println("❌ Erro ao remover usuário: " + usuario.getNome());
        }
        
        return sucesso;
    }
    
    /**
     * Lista todos os usuários
     * @return Lista de usuários
     */
    public List<Usuario> listarUsuarios() {
        return usuarioDAO.listarTodos();
    }
    
    /**
     * Lista usuários por perfil
     * @param perfil - perfil dos usuários
     * @return Lista de usuários com o perfil especificado
     */
    public List<Usuario> listarUsuariosPorPerfil(PerfilUsuario perfil) {
        return usuarioDAO.listarPorPerfil(perfil);
    }
    
    /**
     * Busca um usuário por ID
     * @param id - ID do usuário
     * @return Usuario encontrado ou null
     */
    public Usuario buscarUsuario(int id) {
        return usuarioDAO.buscarPorId(id);
    }
    
    /**
     * Valida os dados de um usuário
     * @param usuario - usuário a ser validado
     * @return true se válido, false caso contrário
     */
    private boolean validarUsuario(Usuario usuario) {
        if (usuario == null) {
            System.err.println("❌ Usuário não pode ser nulo");
            return false;
        }
        
        if (usuario.getNome() == null || usuario.getNome().trim().isEmpty()) {
            System.err.println("❌ Nome é obrigatório");
            return false;
        }
        
        if (usuario.getCpf() == null || usuario.getCpf().trim().isEmpty()) {
            System.err.println("❌ CPF é obrigatório");
            return false;
        }
        
        if (!validarCPF(usuario.getCpf())) {
            System.err.println("❌ CPF inválido: " + usuario.getCpf());
            return false;
        }
        
        if (usuario.getEmail() == null || usuario.getEmail().trim().isEmpty()) {
            System.err.println("❌ Email é obrigatório");
            return false;
        }
        
        if (!validarEmail(usuario.getEmail())) {
            System.err.println("❌ Email inválido: " + usuario.getEmail());
            return false;
        }
        
        if (usuario.getCargo() == null || usuario.getCargo().trim().isEmpty()) {
            System.err.println("❌ Cargo é obrigatório");
            return false;
        }
        
        if (usuario.getLogin() == null || usuario.getLogin().trim().isEmpty()) {
            System.err.println("❌ Login é obrigatório");
            return false;
        }
        
        if (usuario.getSenha() == null || usuario.getSenha().trim().isEmpty()) {
            System.err.println("❌ Senha é obrigatória");
            return false;
        }
        
        if (usuario.getPerfil() == null) {
            System.err.println("❌ Perfil é obrigatório");
            return false;
        }
        
        return true;
    }
    
    /**
     * Valida CPF (algoritmo básico)
     * @param cpf - CPF a ser validado
     * @return true se válido, false caso contrário
     */
    private boolean validarCPF(String cpf) {
        // Remove caracteres não numéricos
        cpf = cpf.replaceAll("[^0-9]", "");
        
        // Verifica se tem 11 dígitos
        if (cpf.length() != 11) {
            return false;
        }
        
        // Verifica se todos os dígitos são iguais
        if (cpf.matches("(\\d)\\1{10}")) {
            return false;
        }
        
        // Algoritmo de validação do CPF
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (10 - i);
        }
        int resto = soma % 11;
        int digito1 = resto < 2 ? 0 : 11 - resto;
        
        if (Character.getNumericValue(cpf.charAt(9)) != digito1) {
            return false;
        }
        
        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(cpf.charAt(i)) * (11 - i);
        }
        resto = soma % 11;
        int digito2 = resto < 2 ? 0 : 11 - resto;
        
        return Character.getNumericValue(cpf.charAt(10)) == digito2;
    }
    
    /**
     * Valida email (regex básico)
     * @param email - email a ser validado
     * @return true se válido, false caso contrário
     */
    private boolean validarEmail(String email) {
        String regex = "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$";
        return email.matches(regex);
    }
}
