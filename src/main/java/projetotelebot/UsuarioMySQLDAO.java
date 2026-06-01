package projetotelebot;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioMySQLDAO implements UsuarioDAO {

    @Override
    public void salvar(Usuario usuario) {
        String sql = "INSERT INTO usuarios (id_telegram, nome) VALUES (?, ?)";
        try (Connection conn = ConnectionFactory.conectarMySQL();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1, usuario.getIdTelegram());
            stmt.setString(2, usuario.getNome());
            stmt.executeUpdate();
            System.out.println("Usuario salvo no MySQL.");
        } catch (SQLException e) {
            System.out.println("Erro ao salvar no bando de dados: " + e.getMessage());
        }
    }

    @Override
    public boolean existeUsuario(String idTelegram) {
        String sql = "SELECT id_telegram FROM usuarios WHERE id_telegram = ?";

        try (Connection conn = ConnectionFactory.conectarMySQL();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, idTelegram);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            System.out.println("Erro ao conectar ao verificar o ID: " + e.getMessage());
            return false;
        }
    }
}


