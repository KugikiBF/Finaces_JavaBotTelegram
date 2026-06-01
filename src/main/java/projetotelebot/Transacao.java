package projetotelebot;

import java.sql.Timestamp;

public class Transacao {
    private int idTransacao;
    private String idTelegram;
    private double valor;
    private String tipo; // "RECEITA" ou "DESPESA"
    private String descricao;
    private Timestamp dataTransacao;

    public Transacao(String idTelegram, double valorObtido, String tipoTransacao, String descricaoObtida) {
        this.idTelegram = idTelegram;
        this.valor = valorObtido;
        this.tipo = tipoTransacao;
        this.descricao = descricaoObtida;
    }


    public int getIdTransacao() {
        return idTransacao;
    }

    public void setIdTransacao(int idTransacao) {
        this.idTransacao = idTransacao;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public String getIdTelegram() {
        return idTelegram;
    }

    public void setIdTelegram(String idTelegram) {
        this.idTelegram = idTelegram;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Timestamp getDataTransacao() {
        return dataTransacao;
    }

    public void setDataTransacao(Timestamp dataTransacao) {
        this.dataTransacao = dataTransacao;
    }
}