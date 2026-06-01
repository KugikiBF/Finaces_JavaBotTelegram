package projetotelebot;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {

    private static  final String URL = System.getenv("DB_URL");
    private static final String USER = System.getenv("DB_USER");
    private static final String PASS = System.getenv("DB_PASSWORD");

    public static Connection conectarMySQL(){
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (SQLException e) {
            System.err.println("Falha ao conectar o MySQL da Aiven: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL não encontrado: ");
        }
        return null;
    }
}
