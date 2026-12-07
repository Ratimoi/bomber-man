package modelo;

import java.util.ArrayList;
import java.util.List;

/** Casas em chamas depois de uma explosao. No modo tempo real o fogo some sozinho apos um tempo. */
public class Fogo {
    private static final long DURACAO_MS = 700;

    private final List<Posicao> celulas = new ArrayList<>();
    private long ateMs = Long.MAX_VALUE;

    public void adicionar(List<Posicao> novas, boolean tempoReal) {
        celulas.addAll(novas);
        ateMs = tempoReal ? System.currentTimeMillis() + DURACAO_MS : Long.MAX_VALUE;
    }

    public void limpar() {
        celulas.clear();
    }

    public boolean contem(Posicao posicao, boolean tempoReal) {
        apagarSeExpirou(tempoReal);

        for (Posicao emChamas : celulas) {
            if (emChamas.mesmaCasa(posicao)) {
                return true;
            }
        }

        return false;
    }

    public List<Posicao> getCelulas(boolean tempoReal) {
        apagarSeExpirou(tempoReal);

        return new ArrayList<>(celulas);
    }

    private void apagarSeExpirou(boolean tempoReal) {
        if (tempoReal && System.currentTimeMillis() > ateMs) {
            celulas.clear();
        }
    }
}
