package projetotelebot;

public class Usuario {
    private String idTelegram, nome;

    public Usuario (String idTelegram, String nome){
        this.nome = nome;
        this.idTelegram = idTelegram;
    }

    public String getIdTelegram() {
        return idTelegram;
    }

    public String getNome() {
        return nome;
    }

    public void setIdTelegram(String idTelegram) {
        this.idTelegram = idTelegram;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }
}
