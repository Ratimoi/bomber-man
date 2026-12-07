package modelo.inimigos;

import java.util.concurrent.ThreadLocalRandom;

import excecoes.MovimentoInvalidoException;
import modelo.Direcao;
import modelo.Posicao;
import modelo.Tabuleiro;
import modelo.personagens.Jogador;
import modelo.personagens.Personagem;

abstract public class Inimigo extends Personagem {
    private static final int INTERVALO_BASE_MS = 800;

    protected final int pontos;
    protected final int velocidade;

    Inimigo(Posicao posicao, int pontos, int velocidade) {
        super(posicao);
        this.pontos = pontos;
        this.velocidade = velocidade;
    }

    public void agir(Tabuleiro tab, Jogador j) {
        Direcao dir = decidirMovimento(tab, j);

        try {
            this.mover(dir, tab);
        } catch (MovimentoInvalidoException ignored) {
            // bateu na parede: o inimigo fica parado neste ciclo
        }
    }

    public int getIntervaloMs() {
        return INTERVALO_BASE_MS / velocidade;
    }

    public int getPontos() {
        return pontos;
    }

    /** Uma das quatro direcoes, sorteada com a mesma chance. */
    protected static Direcao direcaoAleatoria() {
        Direcao[] direcoes = Direcao.values();

        return direcoes[ThreadLocalRandom.current().nextInt(direcoes.length)];
    }

    abstract public Direcao decidirMovimento(Tabuleiro tab, Jogador j);
}
