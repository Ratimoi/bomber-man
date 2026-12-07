package persistencia;

import excecoes.ArquivoException;
import modelo.Jogo;
import modelo.personagens.Jogador;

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

    /** Adiciona o resultado da partida ao ranking; se o ranking estiver ilegivel, recomeca um novo. */
    public void registrarNoRanking(Jogo jogo) throws ArquivoException {
        Ranking atual;

        try {
            atual = carregarRanking();
        } catch (ArquivoException e) {
            atual = new Ranking();
        }

        Jogador jogador = jogo.getJogador();

        atual.adicionar(new RegistroRanking(jogador.getNome(), jogador.getPontuacao(), jogo.getTempoSegundos()));
        salvarRanking(atual);
    }

    public void salvarJogo(Jogo jogo, String caminho) throws ArquivoException {
        partida.salvar(jogo, caminho);
    }

    public void salvarRanking(Ranking r) throws ArquivoException {
        ranking.salvar(r);
    }
}
