package modelo.threads;

import modelo.Jogo;
import modelo.bombas.Bomba;

/** Fusivel de uma bomba: avanca o cronometro de 1 em 1 segundo ate detonar. */
public class ThreadBomba extends ThreadJogo {
    private static final long UM_SEGUNDO_MS = 1000;

    private final Bomba bomba;

    public ThreadBomba(Jogo jogo, Bomba bomba) {
        super(jogo, "bomba");
        this.bomba = bomba;
    }

    @Override
    protected long intervaloMs() {
        return UM_SEGUNDO_MS;
    }

    @Override
    protected boolean ciclo() {
        return jogo.tickBomba(bomba);
    }
}
