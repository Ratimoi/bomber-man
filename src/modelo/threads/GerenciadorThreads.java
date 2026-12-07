package modelo.threads;

import java.util.ArrayList;
import java.util.List;

/** Guarda as threads de inimigos e bombas em execucao para poder inicia-las e para-las. */
public class GerenciadorThreads {
    private final List<ThreadJogo> threads = new ArrayList<>();

    public void iniciar(ThreadJogo thread) {
        threads.removeIf(antiga -> !antiga.isAlive());
        threads.add(thread);
        thread.start();
    }

    public void pararTodas() {
        for (ThreadJogo thread : threads) {
            thread.parar();
        }

        threads.clear();
    }
}
