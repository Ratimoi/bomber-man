package modelo.threads;

import modelo.Jogo;
import modelo.inimigos.Inimigo;

/** Patrulha de um inimigo: a cada intervalo (conforme sua velocidade) ele age. */
public class ThreadInimigo extends ThreadJogo {
    private final Inimigo inimigo;

    public ThreadInimigo(Jogo jogo, Inimigo inimigo) {
        super(jogo, "inimigo-" + inimigo.getSimbolo());
        this.inimigo = inimigo;
    }

    @Override
    protected long intervaloMs() {
        return inimigo.getIntervaloMs();
    }

    @Override
    protected boolean ciclo() {
        return jogo.agirInimigo(inimigo);
    }
}
