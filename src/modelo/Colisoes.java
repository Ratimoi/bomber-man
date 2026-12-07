package modelo;

import modelo.inimigos.Inimigo;
import modelo.personagens.Jogador;

/**
 * Regras de encontro entre jogador e inimigos. Nao tem sincronizacao propria:
 * so e chamada por metodos synchronized de Jogo.
 */
class Colisoes {
    private final Jogo jogo;

    Colisoes(Jogo jogo) {
        this.jogo = jogo;
    }

    /** O jogador perde uma vida (ou o jogo, se foi a ultima) e a fase fica pendente de reinicio. */
    void jogadorAtingido(String motivo) {
        Jogador jogador = jogo.getJogador();

        if (jogo.isReinicioPendente() || jogador.isDestruido()) {
            return;
        }

        jogador.receberDano(jogo.getTabuleiro());

        if (jogador.isDestruido()) {
            jogo.registrar(motivo + " Suas vidas acabaram.");
        } else {
            jogo.marcarReinicioPendente();
            jogo.registrar(motivo + " Vidas restantes: " + jogador.getVidas() + ".");
        }
    }

    /** Se algum inimigo vivo esta na mesma casa do jogador, o jogador e atingido. */
    void verificar() {
        Jogador jogador = jogo.getJogador();

        if (jogador.isDestruido()) {
            return;
        }

        for (Inimigo inimigo : jogo.getInimigos()) {
            if (!inimigo.isDestruido() && inimigo.getPosicao().mesmaCasa(jogador.getPosicao())) {
                jogadorAtingido("Um inimigo te pegou!");
                return;
            }
        }
    }

    /** O inimigo age, mas volta atras se terminar na mesma casa de outro inimigo vivo. */
    void agirSemSobrepor(Inimigo inimigo) {
        Posicao anterior = inimigo.getPosicao();

        inimigo.agir(jogo.getTabuleiro(), jogo.getJogador());

        for (Inimigo outro : jogo.getInimigos()) {
            if (outro != inimigo && !outro.isDestruido() && outro.getPosicao().mesmaCasa(inimigo.getPosicao())) {
                inimigo.setPosicao(anterior);
                return;
            }
        }
    }
}
