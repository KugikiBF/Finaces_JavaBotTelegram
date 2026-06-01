package projetotelebot;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

public class TelegramBot extends TelegramLongPollingBot{

    @Override
    public String getBotToken() {
        return System.getenv("TELEGRAM_BOT_TOKEN");
    }

    @Override
    public void onUpdateReceived(Update update) {

        if (update.hasMessage() && update.getMessage().hasText()) {
            double valorObtido = 0.0;
            String descricaoObtida = "";
            String tipoTransacao = "";
            String respostaBot = "";
            String textoRecebido = update.getMessage().getText();
            String idTelegram = update.getMessage().getChatId().toString();
            String nomeUsuario = update.getMessage().getFrom().getFirstName();

            try {
                UsuarioDAO db = new UsuarioMySQLDAO();
                if (!db.existeUsuario(idTelegram)) {
                    Usuario user = new Usuario(idTelegram, nomeUsuario);
                    db.salvar(user);
                    System.out.println("Novo usuário cadastrado: " + nomeUsuario);
                }
            } catch (Exception e) {
                System.out.println("Erro de conexão com o banco de dados: " + e.getMessage());

                enviarMensagemSegura(idTelegram, "⚠️ O sistema está passando por uma instabilidade temporária no servidor de dados. Por favor, tente novamente em alguns minutos!");
                return;
            }

            System.out.println("Mensagem recebida de " + nomeUsuario + ": " + textoRecebido);

            if(textoRecebido.equalsIgnoreCase("/start")) {
                respostaBot = "Fala, " + nomeUsuario + "! Beleza? 👊\n\n" +
                        "Eu sou seu **Bot de Finanças Pessoal**. Estou aqui para te ajudar a manter o controle do seu dinheiro de forma simples e rápida.\n\n" +
                        "Aqui estão os comandos que você pode usar:\n\n" +
                        "💰 `/ganhei [valor] [descrição]` - Registra uma nova receita\n" +
                        "💸 `/gastei [valor] [descrição]` - Registra uma nova despesa\n" +
                        "📊 `/saldo` - Verifica quanto você tem disponível\n" +
                        "📋 `/extrato` - Veja suas últimas movimentações\n" +
                        "📁 `/historico` - Receba seu relatório completo em arquivo\n" +
                        "🔄 `/deletar` - Remove a última transação feita\n" +
                        "🚨 `/limpar` - Zera todo o seu histórico financeiro\n";

            } else if (textoRecebido.startsWith("/ganhei")) {
                String[] partes = textoRecebido.split(" ",3);
                if (partes.length >= 2) {
                    try{
                        valorObtido = Double.parseDouble(partes[1]);
                        descricaoObtida = (partes.length == 3) ? partes[2] : "Não informada";
                        tipoTransacao = "RECEITA";
                        respostaBot = "💰 *Receita de R$ " + valorObtido + " *registrada: " + descricaoObtida;
                        Transacao transacao = new Transacao(idTelegram,valorObtido,tipoTransacao,descricaoObtida);
                        TransacaoDAO transacaoDAO = new TransacaoMySQLDAO();
                        transacaoDAO.salvar(transacao);
                    } catch (NumberFormatException e){
                        respostaBot = "❌ Erro: O valor que você digitou não é um número válido! Ex: `/ganhei 50.00`";
                    } catch (Exception e) {
                        respostaBot = "❌ Erro ao salvar sua receita no banco de dados.";
                    }
                } else {
                    respostaBot = "⚠️ Opa! Você esqueceu de informar o valor. Use assim: `/ganhei 1500.00 Salário`";
                }

            } else if (textoRecebido.startsWith("/gastei")) {
                String[] partes = textoRecebido.split(" ",3);
                if (partes.length >= 2) {
                    try {
                        valorObtido = Double.parseDouble(partes[1]);
                        descricaoObtida = (partes.length == 3) ? partes[2] : "Não informada";
                        tipoTransacao = "DESPESA";
                        respostaBot = "💸 *Despesa de R$ " + valorObtido + " *registrada: " + descricaoObtida;
                        Transacao transacao = new Transacao(idTelegram,valorObtido,tipoTransacao,descricaoObtida);
                        TransacaoDAO transacaoDAO = new TransacaoMySQLDAO();
                        transacaoDAO.salvar(transacao);
                    } catch (NumberFormatException e) {
                        respostaBot = "❌ Erro: O valor que você digitou não é um número válido! Ex: `/gastei 25.50 Lanche`";
                    } catch (Exception e) {
                        respostaBot = "❌ Erro ao salvar sua despesa no banco de dados.";
                    }
                } else {
                    respostaBot = "⚠️ Opa! Você esqueceu de informar o valor. Use assim: `/gastei 50.00 Gasolina`";
                }

            } else if (textoRecebido.equalsIgnoreCase("/saldo")) {
                try {
                    TransacaoDAO transacaoDAO = new TransacaoMySQLDAO();
                    double saldoAtual = transacaoDAO.buscarSaldoTotal(idTelegram);

                    respostaBot = "📊 *Seu Saldo Atual:* R$ " + String.format("%.2f", saldoAtual) + "\n\n" +
                            (saldoAtual >= 0 ? "🟢 O Saldo está positivo!." : "🔴 Cuidado! Saldo no vermelho.");
                } catch (Exception e) {
                    respostaBot = "❌ Erro ao buscar seu saldo no banco.";
                    System.out.println("Erro no saldo do bot: " + e.getMessage());
                }

            } else if (textoRecebido.equalsIgnoreCase("/extrato")) {
                try {
                    TransacaoDAO transacaoDAO = new TransacaoMySQLDAO();
                    String extratoTexto = transacaoDAO.buscarExtratoTexto(idTelegram);
                    respostaBot = extratoTexto;
                } catch (Exception e) {
                    respostaBot = "❌ Erro ao processar seu extrato.";
                    System.out.println("Erro no extrato do bot: " + e.getMessage());
                }

            } else if (textoRecebido.equalsIgnoreCase("/deletar")) {
                try {
                    TransacaoDAO transacaoDAO = new TransacaoMySQLDAO();
                    boolean deletadoComSucesso = transacaoDAO.deletarUltimaTransacao(idTelegram);

                    if (deletadoComSucesso) {
                        respostaBot = "🔄 *Deletado!* A sua última transação foi deletada do banco de dados.";
                    } else {
                        respostaBot = "⚠️ Você não possui nenhuma transação cadastrada para deletar.";
                    }
                } catch (Exception e) {
                    respostaBot = "❌ Erro ao tentar estornar a transação.";
                    System.out.println("Erro no estorno do bot: " + e.getMessage());
                }

            } else if (textoRecebido.equalsIgnoreCase("/limpar")) {
                try {
                    TransacaoDAO transacaoDAO = new TransacaoMySQLDAO();
                    boolean limpou = transacaoDAO.deletarHistoricoTransacoes(idTelegram);

                    if (limpou) {
                        respostaBot = "🚨 *Histórico Zerado!* Todas as suas transações foram apagadas com sucesso. Pronto para começar do zero!";
                    } else {
                        respostaBot = "⚠️ Você não tem nenhuma transação registrada para apagar.";
                    }
                } catch (Exception e) {
                    respostaBot = "❌ Erro ao tentar limpar seu histórico.";
                    System.out.println("Erro no reset do bot: " + e.getMessage());
                }

            } else if (textoRecebido.equalsIgnoreCase("/historico")) {
                try {
                    TransacaoDAO transacaoDAO = new TransacaoMySQLDAO();
                    java.io.File arquivotxt = transacaoDAO.gerarArquivoHistorico(idTelegram);

                    if(arquivotxt.exists()) {
                        org.telegram.telegrambots.meta.api.methods.send.SendDocument enviarDocumento = new org.telegram.telegrambots.meta.api.methods.send.SendDocument();
                        enviarDocumento.setChatId(idTelegram);
                        enviarDocumento.setCaption("Aqui está o seu relatório financeiro completo");
                        enviarDocumento.setDocument(new org.telegram.telegrambots.meta.api.objects.InputFile(arquivotxt));

                        execute(enviarDocumento);
                        arquivotxt.delete();
                        return;
                    } else {
                        respostaBot = "❌ Não foi possível gerar o seu histórico.";
                    }
                } catch (Exception e ){
                    System.out.println("Erro ao enviar historico por arquivo: " + e.getMessage());
                    respostaBot = "❌ Erro ao gerar o arquivo de histórico.";
                }

            } else {
                respostaBot = "Não entendi esse comando. Digite /start para ver meus comandos";
            }


            enviarMensagemSegura(idTelegram, respostaBot);
        }
    }


    private void enviarMensagemSegura(String chatId, String texto) {
        if (texto == null || texto.isEmpty()) return;

        SendMessage mensagemParaEnviar = SendMessage.builder()
                .chatId(chatId)
                .text(texto)
                .parseMode("Markdown")
                .build();
        try {
            execute(mensagemParaEnviar);
        } catch (TelegramApiException e) {
            System.out.println("Erro ao enviar mensagem: " + e.getMessage());
        }
    }

    @Override
    public String getBotUsername() {
        return System.getenv("TELEGRAM_BOT_USERNAME");
    }
}