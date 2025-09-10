package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Classe que representa um projeto no sistema
 * Contém informações sobre o projeto e seu gerente responsável
 */
public class Projeto {
    private int id;
    private String nome;
    private String descricao;
    private LocalDate dataInicio;
    private LocalDate dataFimPrevista;
    private StatusProjeto status;
    private int gerenteId;
    private Usuario gerente; // Objeto do gerente (carregado quando necessário)
    private LocalDateTime dataCriacao;

    // Construtor padrão
    public Projeto() {
        this.status = StatusProjeto.PLANEJADO;
        this.dataCriacao = LocalDateTime.now();
    }

    // Construtor com parâmetros principais
    public Projeto(String nome, String descricao, LocalDate dataInicio, 
                   LocalDate dataFimPrevista, int gerenteId) {
        this();
        this.nome = nome;
        this.descricao = descricao;
        this.dataInicio = dataInicio;
        this.dataFimPrevista = dataFimPrevista;
        this.gerenteId = gerenteId;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public LocalDate getDataInicio() {
        return dataInicio;
    }

    public void setDataInicio(LocalDate dataInicio) {
        this.dataInicio = dataInicio;
    }

    public LocalDate getDataFimPrevista() {
        return dataFimPrevista;
    }

    public void setDataFimPrevista(LocalDate dataFimPrevista) {
        this.dataFimPrevista = dataFimPrevista;
    }

    public StatusProjeto getStatus() {
        return status;
    }

    public void setStatus(StatusProjeto status) {
        this.status = status;
    }

    public int getGerenteId() {
        return gerenteId;
    }

    public void setGerenteId(int gerenteId) {
        this.gerenteId = gerenteId;
    }

    public Usuario getGerente() {
        return gerente;
    }

    public void setGerente(Usuario gerente) {
        this.gerente = gerente;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    /**
     * Verifica se o projeto está atrasado
     */
    public boolean isAtrasado() {
        return LocalDate.now().isAfter(dataFimPrevista) && 
               (status == StatusProjeto.PLANEJADO || status == StatusProjeto.EM_ANDAMENTO);
    }

    /**
     * Verifica se o projeto está concluído
     */
    public boolean isConcluido() {
        return status == StatusProjeto.CONCLUIDO;
    }

    @Override
    public String toString() {
        return "Projeto{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", dataInicio=" + dataInicio +
                ", dataFimPrevista=" + dataFimPrevista +
                ", status=" + status +
                ", gerenteId=" + gerenteId +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Projeto projeto = (Projeto) obj;
        return id == projeto.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
