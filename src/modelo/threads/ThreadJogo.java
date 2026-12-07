package modelo.threads;

import modelo.Jogo;

/**
 * Base das threads do jogo: dorme um intervalo e executa um ciclo, ate que a
 * thread seja parada ou o ciclo informe que acabou. Nao trava a interface
 * grafica, pois roda separada dela.
 */
public abstract class ThreadJogo extends Thread {
    protected final Jogo jogo;
    private volatile boolean ativa = true;

    protected ThreadJogo(Jogo jogo, String nome) {
        super(nome);
        this.jogo = jogo;
        setDaemon(true);
    }

    public void parar() {
        ativa = false;
        interrupt();
    }

    protected abstract long intervaloMs();

    /** Executa um passo; devolve false quando a thread deve terminar. */
    protected abstract boolean ciclo();

    @Override
    public void run() {
        try {
            while (ativa) {
                Thread.sleep(intervaloMs());

                if (!ativa || !ciclo()) {
                    break;
                }
            }
        } catch (InterruptedException e) {
            // thread parada
        }
    }
}
