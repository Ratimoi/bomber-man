package modelo;

import modelo.bombas.Bomba;
import modelo.bombas.BombaArmadilha;
import modelo.bombas.Explosao;
import modelo.inimigos.Inimigo;
import modelo.personagens.Jogador;

/**
 * O que acontece quando uma bomba ou armadilha explode: fogo, dano ao jogador e
 * aos inimigos e pontos. Nao tem sincronizacao propria: so e chamada por Jogo.
 */
class Explosoes {
    private final Colisoes colisoes;
    private final Fogo fogo;
    private final Jogo jogo;

    Explosoes(Jogo jogo, Colisoes colisoes, Fogo fogo) {
        this.jogo = jogo;
        this.colisoes = colisoes;
        this.fogo = fogo;
    }

    void explodirBomba(Bomba bomba, Celula celula) {
        Explosao explosao = bomba.explodir(jogo.getTabuleiro());

        celula.removerBomba();
        bomba.getDono().liberarBomba();
        jogo.registrar("Uma bomba explodiu!");
        aplicar(explosao);
    }

    void detonarArmadilha(Celula celula, BombaArmadilha armadilha) {
        celula.removerBloco();

        Explosao explosao = armadilha.getBombaOriginal().explodir(jogo.getTabuleiro());

        jogo.registrar("Era uma armadilha! Ela detonou.");
        aplicar(explosao);
    }

    private void aplicar(Explosao explosao) {
        Jogador jogador = jogo.getJogador();

        fogo.adicionar(explosao.getCelulasAtingidas(), jogo.isTempoReal());

        if (!jogador.isDestruido() && explosao.atinge(jogador.getPosicao())) {
            colisoes.jogadorAtingido("Voce foi atingido pela explosao!");
        }

        for (Inimigo inimigo : jogo.getInimigos()) {
            if (!inimigo.isDestruido() && explosao.atinge(inimigo.getPosicao())) {
                inimigo.receberDano(jogo.getTabuleiro());
                jogador.adicionarPontos(inimigo.getPontos());
                jogo.registrar("Inimigo derrotado! +" + inimigo.getPontos() + " pontos.");
            }
        }
    }
}
