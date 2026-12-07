package modelo;

/** Cronometro da partida, com suporte a pausa (o tempo pausado nao e contado). */
public class Relogio {
    private long inicioMs = System.currentTimeMillis();
    private boolean pausado;
    private long pausadoDesdeMs;
    private long tempoAnteriorMs;

    public void reiniciar(long segundosAnteriores) {
        this.tempoAnteriorMs = segundosAnteriores * 1000;
        this.inicioMs = System.currentTimeMillis();
        this.pausado = false;
    }

    public long getSegundos() {
        long agora = pausado ? pausadoDesdeMs : System.currentTimeMillis();

        return (tempoAnteriorMs + agora - inicioMs) / 1000;
    }

    public boolean isPausado() {
        return pausado;
    }

    public void pausar() {
        if (!pausado) {
            pausado = true;
            pausadoDesdeMs = System.currentTimeMillis();
        }
    }

    public void continuar() {
        if (pausado) {
            inicioMs += System.currentTimeMillis() - pausadoDesdeMs;
            pausado = false;
        }
    }
}
