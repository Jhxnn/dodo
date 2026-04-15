package com.dodo.model;

public class Tarefa {

    public enum Status { PENDENTE, EM_ANDAMENTO, CONCLUIDA }
    public enum Prioridade { BAIXA, MEDIA, ALTA }

    private static int contador = 1;

    private final int id;
    private String titulo;
    private String descricao;
    private Status status;
    private Prioridade prioridade;

    public Tarefa(String titulo, String descricao, Prioridade prioridade) {
        this.id = contador++;
        this.titulo = titulo;
        this.descricao = descricao;
        this.status = Status.PENDENTE;
        this.prioridade = prioridade;
    }

    public int getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public Prioridade getPrioridade() { return prioridade; }
    public void setPrioridade(Prioridade prioridade) { this.prioridade = prioridade; }

    @Override
    public String toString() {
        return titulo;
    }
}
