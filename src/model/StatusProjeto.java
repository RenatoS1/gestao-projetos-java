package model;

/**
 * Enum que define os status possíveis de um projeto
 */
public enum StatusProjeto {
    PLANEJADO("Planejado"),
    EM_ANDAMENTO("Em Andamento"),
    CONCLUIDO("Concluído"),
    CANCELADO("Cancelado");

    private final String descricao;

    StatusProjeto(String descricao) {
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
    public static StatusProjeto fromString(String status) {
        if (status == null) return null;
        
        switch (status.toLowerCase()) {
            case "planejado":
                return PLANEJADO;
            case "em_andamento":
                return EM_ANDAMENTO;
            case "concluido":
                return CONCLUIDO;
            case "cancelado":
                return CANCELADO;
            default:
                throw new IllegalArgumentException("Status inválido: " + status);
        }
    }

    /**
     * Converte enum para string (útil para salvar no banco de dados)
     */
    public String toDatabaseString() {
        switch (this) {
            case PLANEJADO:
                return "planejado";
            case EM_ANDAMENTO:
                return "em_andamento";
            case CONCLUIDO:
                return "concluido";
            case CANCELADO:
                return "cancelado";
            default:
                throw new IllegalArgumentException("Status não mapeado: " + this);
        }
    }
}
