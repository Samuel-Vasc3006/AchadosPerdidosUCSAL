package com.example.achadosperdidosucsal;

public class Endereco {
    private final String cep;
    private final String logradouro;
    private final String bairro;
    private final String localidade;
    private final String uf;

    public Endereco(String cep, String logradouro, String bairro, String localidade, String uf) {
        this.cep = cep;
        this.logradouro = logradouro;
        this.bairro = bairro;
        this.localidade = localidade;
        this.uf = uf;
    }

    public String getCep() { return cep; }
    public String getLogradouro() { return logradouro; }
    public String getBairro() { return bairro; }
    public String getLocalidade() { return localidade; }
    public String getUf() { return uf; }

    public String formatado() {
        String rua = logradouro.isEmpty() ? "(CEP geral da cidade)" : logradouro;
        StringBuilder texto = new StringBuilder(rua);
        if (!bairro.isEmpty()) texto.append(" - ").append(bairro);
        if (!localidade.isEmpty() || !uf.isEmpty()) {
            texto.append(" - ").append(localidade);
            if (!uf.isEmpty()) texto.append("/").append(uf);
        }
        return texto.toString();
    }
}
