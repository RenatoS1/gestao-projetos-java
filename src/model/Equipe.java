package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe que representa uma equipe no sistema
 * Uma equipe pode ter vários membros e atuar em vários projetos
 */
public class Equipe {
    private int id;
    private String nome;
    private String descricao;
    private LocalDateTime dataCriacao;
    private boolean ativo;
    private List<Usuario> membros; // Lista de membros da equipe

    // Construtor padrão
    public Equipe() {
        this.ativo = true;
        this.dataCriacao = LocalDateTime.now();
        this.membros = new ArrayList<>();
    }

    // Construtor com parâmetros principais
    public Equipe(String nome, String descricao) {
        this();
        this.nome = nome;
        this.descricao = descricao;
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

    public LocalDateTime getDataCriacao() {
        return dataCriacao;
    }

    public void setDataCriacao(LocalDateTime dataCriacao) {
        this.dataCriacao = dataCriacao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public void setAtivo(boolean ativo) {
        this.ativo = ativo;
    }

    public List<Usuario> getMembros() {
        return membros;
    }

    public void setMembros(List<Usuario> membros) {
        this.membros = membros;
    }

    /**
     * Adiciona um membro à equipe
     */
    public void adicionarMembro(Usuario usuario) {
        if (usuario != null && !membros.contains(usuario)) {
            membros.add(usuario);
        }
    }

    /**
     * Remove um membro da equipe
     */
    public void removerMembro(Usuario usuario) {
        membros.remove(usuario);
    }

    /**
     * Verifica se um usuário é membro da equipe
     */
    public boolean temMembro(Usuario usuario) {
        return membros.contains(usuario);
    }

    /**
     * Retorna o número de membros da equipe
     */
    public int getQuantidadeMembros() {
        return membros.size();
    }

    @Override
    public String toString() {
        return "Equipe{" +
                "id=" + id +
                ", nome='" + nome + '\'' +
                ", descricao='" + descricao + '\'' +
                ", ativo=" + ativo +
                ", membros=" + membros.size() +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Equipe equipe = (Equipe) obj;
        return id == equipe.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
