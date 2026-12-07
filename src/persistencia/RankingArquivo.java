package persistencia;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import excecoes.ArquivoException;

/** Le e grava o ranking em arquivo de texto. */
public class RankingArquivo {
    public Ranking carregar() throws ArquivoException {
        Ranking ranking = new Ranking();

        if (!new File(GerenciadorArquivo.CAMINHO_RANKING).exists()) {
            return ranking;
        }

        try {
            for (String linha : ArquivoTexto.lerLinhas(GerenciadorArquivo.CAMINHO_RANKING)) {
                if (linha.isBlank()) {
                    continue;
                }

                String[] campos = linha.split(";");

                if (campos.length != 3) {
                    throw new ArquivoException("linha invalida no ranking");
                }

                ranking.adicionar(new RegistroRanking(campos[0], Integer.parseInt(campos[1]), Long.parseLong(campos[2])));
            }
        } catch (NumberFormatException e) {
            throw new ArquivoException("ranking corrompido");
        }

        return ranking;
    }

    public void salvar(Ranking r) throws ArquivoException {
        File arquivo = new File(GerenciadorArquivo.CAMINHO_RANKING);

        ArquivoTexto.criarPasta(arquivo);

        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(arquivo, StandardCharsets.UTF_8))) {
            for (RegistroRanking registro : r.getRegistros()) {
                ArquivoTexto.escrever(escritor, registro.getNome() + ";" + registro.getPontuacao() + ";" + registro.getTempoSegundos());
            }
        } catch (IOException e) {
            throw new ArquivoException("nao foi possivel salvar o ranking");
        }
    }
}
