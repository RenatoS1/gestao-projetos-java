package model;

/**
 * Enum que define os perfis de usuário no sistema
 * Cada perfil tem diferentes permissões de acesso
 */
public enum PerfilUsuario {
    ADMINISTRADOR("Administrador"),
    GERENTE("Gerente"),
    COLABORADOR("Colaborador");

    private final String descricao;

    PerfilUsuario(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }

    /**
     * Converte string para enum (útil para leitura do banco de dados)
     */
    public static PerfilUsuario fromString(String perfil) {
        if (perfil == null) return null;
        
        switch (perfil.toLowerCase()) {
            case "administrador":
                return ADMINISTRADOR;
            case "gerente":
                return GERENTE;
            case "colaborador":
                return COLABORADOR;
            default:
                throw new IllegalArgumentException("Perfil inválido: " + perfil);
        }
    }

    /**
     * Converte enum para string (útil para salvar no banco de dados)
     */
    public String toDatabaseString() {
        switch (this) {
            case ADMINISTRADOR:
                return "administrador";
            case GERENTE:
                return "gerente";
            case COLABORADOR:
                return "colaborador";
            default:
                throw new IllegalArgumentException("Perfil não mapeado: " + this);
        }
    }
}
