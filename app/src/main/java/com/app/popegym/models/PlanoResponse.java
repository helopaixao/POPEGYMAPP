package com.app.popegym.models;

public class PlanoResponse {
    private String nome_plano;
    private String descricao;
    private double valor;
    private String status;
    private String data_vencimento;

    public String getNomePlano() { return nome_plano; }
    public String getDescricao() { return descricao; }
    public double getValor() { return valor; }
    public String getStatus() { return status; }
    public String getDataVencimento() { return data_vencimento; }
}