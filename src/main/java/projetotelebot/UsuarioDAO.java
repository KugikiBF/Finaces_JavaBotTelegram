package projetotelebot;

public interface UsuarioDAO {
    void salvar(Usuario usuario);
    boolean existeUsuario (String idTelegram);
}
