package model;

/**
 * Enum que define os status possíveis de uma tarefa
 */
public enum StatusTarefa {
    PENDENTE("Pendente"),
    EM_EXECUCAO("Em Execução"),
    CONCLUIDA("Concluída"),
    CANCELADA("Cancelada");

    private final String descricao;

    StatusTarefa(String descricao) {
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
    public static StatusTarefa fromString(String status) {
        if (status == null) return null;
        
        switch (status.toLowerCase()) {
            case "pendente":
                return PENDENTE;
            case "em_execucao":
                return EM_EXECUCAO;
            case "concluida":
                return CONCLUIDA;
            case "cancelada":
                return CANCELADA;
            default:
                throw new IllegalArgumentException("Status inválido: " + status);
        }
    }

    /**
     * Converte enum para string (útil para salvar no banco de dados)
     */
    public String toDatabaseString() {
        switch (this) {
            case PENDENTE:
                return "pendente";
            case EM_EXECUCAO:
                return "em_execucao";
            case CONCLUIDA:
                return "concluida";
            case CANCELADA:
                return "cancelada";
            default:
                throw new IllegalArgumentException("Status não mapeado: " + this);
        }
    }
}
