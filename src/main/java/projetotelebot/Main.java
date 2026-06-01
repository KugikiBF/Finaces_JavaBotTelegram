package projetotelebot;

import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class Main {
    public static void main(String[] args) {
        String criarTabelaUsuariosSQL = "CREATE TABLE IF NOT EXISTS usuarios (id_telegram VARCHAR(50) PRIMARY KEY, nome VARCHAR(100) NOT NULL)";
        String criarTabelaTransacoesSQL = "CREATE TABLE IF NOT EXISTS transacoes (" +
                "id_transacao INT AUTO_INCREMENT PRIMARY KEY, " +
                "id_telegram VARCHAR(50), " +
                "valor DECIMAL(10,2) NOT NULL, " +
                "tipo VARCHAR(10) NOT NULL DEFAULT 'DESPESA', " +
                "descricao VARCHAR(100), " +
                "data_transacao TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (id_telegram) REFERENCES usuarios(id_telegram)" +
                ")";
        try (Connection conn = ConnectionFactory.conectarMySQL();
             Statement stmt = conn.createStatement()) {

            if (conn != null) {
                stmt.execute(criarTabelaUsuariosSQL);
                stmt.execute(criarTabelaTransacoesSQL);
                System.out.println("Banco de dados e tabela criados");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao criar a tabela: " + e.getMessage());
            return;
        }

        try {
            TelegramBotsApi botsApi = new TelegramBotsApi(DefaultBotSession.class);
            botsApi.registerBot(new TelegramBot());
            System.out.println("Bot do Telegram iniciado e aguardando sua mensagem");
        } catch (Exception e) {
            System.out.println("Erro ao inciar o Bot: " + e.getMessage());
        }


    }

}
