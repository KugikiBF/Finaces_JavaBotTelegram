package projetotelebot;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class TransacaoMySQLDAO implements TransacaoDAO{

    @Override
    public void salvar(Transacao transacao) {
        String sql = "INSERT INTO transacoes (id_telegram, valor, tipo, descricao) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionFactory.conectarMySQL();
        PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1,transacao.getIdTelegram());
            stmt.setDouble(2,transacao.getValor());
            stmt.setString(3,transacao.getTipo());
            stmt.setString(4,transacao.getDescricao());
            stmt.executeUpdate();
            System.out.println("Transação salva no DB");
        } catch (SQLException e ){
            System.out.println("Erro ao salvar transação no DB" + e.getMessage());
        }
    }

    @Override
    public double buscarSaldoTotal(String idTelegram) {
        String sql = "SELECT SUM(CASE WHEN tipo = 'RECEITA' THEN valor " +
                "WHEN tipo = 'DESPESA' THEN -valor " +
                "ELSE 0 END) AS saldo " +
                "FROM transacoes " +
                "WHERE id_telegram = ?";
        double saldo = 0.0;
        try (Connection conn = ConnectionFactory.conectarMySQL();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1,idTelegram);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    saldo = rs.getDouble("saldo");
                }
            }

        } catch (SQLException e) {
            System.out.println("Erro ao retirar o saldo");
        }
        return saldo;
    }

    @Override
    public String buscarExtratoTexto(String idTelegram){
        String sql = "SELECT valor, tipo, descricao, DATE_FORMAT(data_transacao, '%d-%m-%H:%i') AS data_formatada " +
                     "FROM transacoes " +
                     "WHERE id_telegram = ? " +
                     "ORDER BY id_transacao DESC " +
                     "LIMIT 10";
        String extrato = "*Suas ultimas 10 transações:*\n\n";
        try (Connection conn = ConnectionFactory.conectarMySQL();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1,idTelegram);

            try(ResultSet rs = stmt.executeQuery()) {
                boolean temDados = false;

                while (rs.next()){
                    temDados = true;
                    double valor = rs.getDouble("valor");
                    String tipo = rs.getString("tipo");
                    String desc = rs.getString("descricao");
                    String data = rs.getString("data_formatada");

                    String tipo_formatado = tipo.equalsIgnoreCase("RECEITA") ? "\uD83D\uDFE2" : "\uD83D\uDD34";

                    extrato = extrato + tipo_formatado + tipo + " - R$ " + valor + " - * " + data + " * - " + desc + "\n";
                }

                if (!temDados){
                    extrato = "Voce ainda não tem nenhuma transação cadastrada!";
                }
            }


        }catch (SQLException e ) {
            System.out.println("ERRO ao puxar suas transações: " + e.getMessage());
            return "Erro ao recuperar o extrato do DB";
        }
        return  extrato;
    }

    @Override
    public boolean deletarUltimaTransacao (String idTelegram) {
        String sql = "DELETE FROM transacoes WHERE id_telegram = ? ORDER BY id_transacao DESC LIMIT 1";

        try (Connection conn = ConnectionFactory.conectarMySQL();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1,idTelegram);
            int linhasAfetadas = stmt.executeUpdate();
            return linhasAfetadas > 0;

        }catch (SQLException e){
            System.out.println("Erro ao limpar a ultima transação: "+ e.getMessage());
            return false;
        }

    }

    @Override
    public boolean deletarHistoricoTransacoes (String idTelegram) {
        String sql = "DELETE FROM transacoes WHERE id_telegram = ?";

        try (Connection conn = ConnectionFactory.conectarMySQL();
        PreparedStatement stmt = conn.prepareStatement(sql)){
            stmt.setString(1,idTelegram);
            int linhaAfetadas = stmt.executeUpdate();

            return linhaAfetadas > 0;

        } catch (SQLException e){
            System.out.println("Erro ao excluir os dados: " + e.getMessage());
            return false;
        }
    }

    @Override
    public File gerarArquivoHistorico (String idTelegram){
        String sql = "SELECT valor, tipo, descricao, DATE_FORMAT(data_transacao, '%d/%m/%Y %H:%i') AS data_formatada " + "FROM transacoes WHERE id_telegram = ? ORDER BY id_transacao ASC";

        double saldoAtual = buscarSaldoTotal(idTelegram);
        File arquivo = new File("historico_" + idTelegram + ".txt");

        try(Connection conn = ConnectionFactory.conectarMySQL();
        PreparedStatement stmt = conn.prepareStatement(sql);
        java.io.BufferedWriter writer = new java.io.BufferedWriter(new java.io.FileWriter(arquivo))){
            stmt.setString(1,idTelegram);

            try (ResultSet rs = stmt.executeQuery()) {
                writer.write("==================================================\n");
                writer.write("        HISTÓRICO FINANCEIRO COMPLETO             \n");
                writer.write("==================================================\n\n");

                boolean temDados = false;

                while (rs.next()){
                    temDados = true;
                    double valor = rs.getDouble("valor");
                    String tipo = rs.getString("tipo");
                    String desc = rs.getString("descricao");
                    String data = rs.getString("data_formatada");

                    String emoji = tipo.equalsIgnoreCase("RECEITA") ? "(+) 🟢" : "(-) \uD83D\uDD34";

                    writer.write(data + " | " + emoji + " R$ " + String.format("%.2f", valor) + " | " + desc + "\n");
                }

                writer.write("\n==================================================\n");
                writer.write(" 📊 SALDO ATUAL: R$ " + String.format("%.2f", saldoAtual) + "\n");
                writer.write("==================================================\n");

                if (!temDados){
                    writer.write("Nenhuma transação encontrada no histórico");
                }
            }

            writer.flush();

        }catch (Exception e){
            System.out.println("ERRO ao gerar o arquivo: "+ e.getMessage());
        }

        return arquivo;
    }
}
