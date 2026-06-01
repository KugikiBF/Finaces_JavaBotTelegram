package projetotelebot;

import java.io.File;

public interface TransacaoDAO {
    void salvar (Transacao transacao);
    double buscarSaldoTotal (String idTelegram);
    String buscarExtratoTexto (String idTelegram);
    boolean deletarUltimaTransacao (String idTelegram);
    boolean deletarHistoricoTransacoes (String idTelegram);
    File gerarArquivoHistorico (String idTelegram);
}
