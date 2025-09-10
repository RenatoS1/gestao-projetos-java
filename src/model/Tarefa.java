package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Classe que representa uma tarefa no sistema
 * Cada tarefa pertence a um projeto e tem um responsável
 */
public class Tarefa {
    private int id;
    private String titulo;
    private String descricao;
    private int projetoId;
    private Projeto projeto; // Objeto do projeto (carregado quando necessário)
    private int responsavelId;
    private Usuario responsavel; // Objeto do responsável (carregado quando necessário)
    private StatusTarefa status;
    private LocalDate dataInicio;
    private LocalDate dataFimPrevista;
    private LocalDate dataFimReal;
    private LocalDateTime dataCriacao;

    // Construtor padrão
    public Tarefa() {
        this.status = StatusTarefa.PENDENTE;
        this.dataCriacao = LocalDateTime.now();
    }

    // Construtor com parâmetros principais
    public Tarefa(String titulo, String descricao, int projetoId, int responsavelId) {
        this();
        this.titulo = titulo;
        this.descricao = descricao;
        this.projetoId = projetoId;
        this.responsavelId = responsavelId;
    }

    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public int getProjetoId() {
        return projetoId;
    }

    public void setProjetoId(int projetoId) {
        this.projetoId = projetoId;
    }

    public Projeto getProjeto() {
        return projeto;
    }

    public void setProjeto(Projeto projeto) {
        this.projeto = projeto;
    }

    public int getResponsavelId() {
        return responsavelId;
    }

    public void setResponsavelId(int responsavelId) {
        this.responsavelId = responsavelId;
    }

    public Usuario getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Usuario responsavel) {
        this.responsavel = responsavel;
    }

    public StatusTarefa getStatus() {
        return status;
    }

    public void setStatus(StatusTarefa status) {
        this.status = status;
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

    public LocalDate getDataFimReal() {
        return dataFimReal;
    }

    public void setDataFimReal(LocalDate dataFimReal) {
        this.dataFimReal = dataFimReal;
    }

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    /**
     * Verifica se a tarefa está atrasada
     */
    public boolean isAtrasada() {
        return LocalDate.now().isAfter(dataFimPrevista) && 
               (status == StatusTarefa.PENDENTE || status == StatusTarefa.EM_EXECUCAO);
    }

    /**
     * Verifica se a tarefa está concluída
     */
    public boolean isConcluida() {
        return status == StatusTarefa.CONCLUIDA;
    }

    /**
     * Marca a tarefa como concluída
     */
    public void marcarComoConcluida() {
        this.status = StatusTarefa.CONCLUIDA;
        this.dataFimReal = LocalDate.now();
    }

    /**
     * Marca a tarefa como cancelada
     */
    public void marcarComoCancelada() {
        this.status = StatusTarefa.CANCELADA;
    }

    @Override
    public String toString() {
        return "Tarefa{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", projetoId=" + projetoId +
                ", responsavelId=" + responsavelId +
                ", status=" + status +
                ", dataFimPrevista=" + dataFimPrevista +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Tarefa tarefa = (Tarefa) obj;
        return id == tarefa.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
