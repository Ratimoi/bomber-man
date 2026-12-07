package modelo.bombas;

import interfaces.ITemporizavel;
import modelo.ElementoMapa;
import modelo.Posicao;
import modelo.Tabuleiro;
import modelo.personagens.Jogador;

public class Bomba extends ElementoMapa implements ITemporizavel {
    private final Jogador dono;
    private final int raio;
    private int tempoRestante;
    private final int tempoTotal;

    public Bomba(Posicao posicao, Jogador dono, int raio, int tempoRestante, int tempoTotal) {
        super(posicao);
        this.dono = dono;
        this.raio = raio;
        this.tempoRestante = tempoRestante;
        this.tempoTotal = tempoTotal;
    }

    public Explosao explodir(Tabuleiro tab) {
        Explosao explosao = new Explosao(this.posicao, raio);

        explosao.propagar(tab);

        return explosao;
    }

    public Jogador getDono() {
        return dono;
    }

    public int getRaio() {
        return raio;
    }

    @Override
    public char getSimbolo() {
        return 'B';
    }

    @Override
    public int getTempoRestante() {
        return tempoRestante;
    }

    public int getTempoTotal() {
        return tempoTotal;
    }

    public boolean naMetadeInicial() {
        return this.tempoRestante >= this.tempoTotal / 2;
    }

    @Override
    public void tick() {
        if (tempoRestante > 0) {
            tempoRestante--;
        }
    }
}
