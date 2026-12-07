package modelo;

import excecoes.LimiteDicaException;
import modelo.blocos.BlocoDestrutivo;
import modelo.itens.PowerUp;

/** Dicas do jogador: informam se ha power-up escondido perto de uma posicao. */
public class Dica {
    private static final int ALCANCE = 2;

    private int restantes;

    public Dica(int restantes) {
        this.restantes = restantes;
    }

    public int getRestantes() {
        return restantes;
    }

    /** Procura power-up escondido a ate 2 casas do centro; so gasta a dica se a posicao for valida. */
    public String pedir(Tabuleiro tabuleiro, Posicao centro) throws LimiteDicaException {
        if (restantes <= 0) {
            throw new LimiteDicaException();
        }

        if (!tabuleiro.posicaoValida(centro)) {
            return "Posicao fora do tabuleiro. A dica nao foi gasta.";
        }

        restantes--;

        String local = (char) ('A' + centro.getLinha()) + "" + centro.getColuna();

        return temPowerUpPerto(tabuleiro, centro)
                ? "Ha um power-up escondido perto de " + local + "."
                : "Nao ha power-up escondido perto de " + local + ".";
    }

    private boolean temPowerUpPerto(Tabuleiro tabuleiro, Posicao centro) {
        for (int linha = centro.getLinha() - ALCANCE; linha <= centro.getLinha() + ALCANCE; linha++) {
            for (int coluna = centro.getColuna() - ALCANCE; coluna <= centro.getColuna() + ALCANCE; coluna++) {
                Celula celula = tabuleiro.getCelula(new Posicao(coluna, linha));

                if (celula != null && celula.getBloco() instanceof BlocoDestrutivo destrutivo
                        && destrutivo.getItemOculto() instanceof PowerUp) {
                    return true;
                }
            }
        }

        return false;
    }
}
