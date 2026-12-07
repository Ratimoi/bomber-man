package modelo;

import excecoes.ArquivoException;
import modelo.inimigos.Inimigo;
import persistencia.GeradorMapa;

/** Uma fase pronta para jogar: o tabuleiro com caixotes e itens e os inimigos espalhados. */
public class Fase {
    private static final int TAMANHO_PADRAO = 11;

    private final Inimigo[] inimigos;
    private final Tabuleiro tabuleiro;

    private Fase(Tabuleiro tabuleiro, Inimigo[] inimigos) {
        this.tabuleiro = tabuleiro;
        this.inimigos = inimigos;
    }

    /** Monta a fase da dificuldade; a mesma semente gera sempre a mesma fase. */
    public static Fase montar(long semente, Dificuldade dificuldade) {
        GeradorMapa gerador = new GeradorMapa(semente);
        Tabuleiro tabuleiro;

        try {
            tabuleiro = gerador.carregarArquivo(dificuldade.getArquivoMapa());
            gerador.espalharCaixotes(tabuleiro, dificuldade);
            gerador.espalharItens(tabuleiro);
        } catch (ArquivoException e) {
            tabuleiro = gerador.gerar(TAMANHO_PADRAO, dificuldade);
        }

        return new Fase(tabuleiro, gerador.espalharInimigos(tabuleiro, dificuldade).toArray(new Inimigo[0]));
    }

    public Inimigo[] getInimigos() {
        return inimigos;
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }
}
