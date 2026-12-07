package persistencia;

import excecoes.ArquivoException;
import modelo.Jogo;

/** Fachada da persistencia: delega para PartidaSalva e RankingArquivo. */
public class GerenciadorArquivo {
    public static final String CAMINHO_RANKING = "data/ranking.txt";
    public static final String CAMINHO_SAVE = "data/saves/jogo_salvo.txt";

    private final PartidaSalva partida = new PartidaSalva();
    private final RankingArquivo ranking = new RankingArquivo();

    public Jogo carregarJogo(String caminho) throws ArquivoException {
        return partida.carregar(caminho);
    }

    public Ranking carregarRanking() throws ArquivoException {
        return ranking.carregar();
    }

    public void salvarJogo(Jogo jogo, String caminho) throws ArquivoException {
        partida.salvar(jogo, caminho);
    }

    public void salvarRanking(Ranking r) throws ArquivoException {
        ranking.salvar(r);
    }
}
