package com.example.achadosperdidosucsal;

public class ItemAchado {
    private long id;
    private String nome;
    private String descricao;
    private String local;
    private String data;
    private String status;
    private String tipoMidia;
    private String caminhoMidia;

    public ItemAchado(String nome, String descricao, String local, String data, String status, String tipoMidia, String caminhoMidia) {
        this.nome = nome;
        this.descricao = descricao;
        this.local = local;
        this.data = data;
        this.status = status;
        this.tipoMidia = tipoMidia;
        this.caminhoMidia = caminhoMidia;
    }

    public ItemAchado(long id, String nome, String descricao, String local, String data, String status, String tipoMidia, String caminhoMidia) {
        this(nome, descricao, local, data, status, tipoMidia, caminhoMidia);
        this.id = id;
    }

    public long getId() { return id; }
    public String getNome() { return nome; }
    public String getDescricao() { return descricao; }
    public String getLocal() { return local; }
    public String getData() { return data; }
    public String getStatus() { return status; }
    public String getTipoMidia() { return tipoMidia; }
    public String getCaminhoMidia() { return caminhoMidia; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
