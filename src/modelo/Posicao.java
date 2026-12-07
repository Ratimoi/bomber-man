package modelo;

public class Posicao {
    private final int coluna;
    private final int linha;

    public Posicao(int coluna, int linha) {
        this.coluna = coluna;
        this.linha = linha;
    }

    /** Converte uma coordenada como "C5" (linha C, coluna 5); devolve null se for invalida. */
    public static Posicao deCoordenada(String texto) {
        if (texto == null) {
            return null;
        }

        String t = texto.trim().toUpperCase();

        if (t.length() < 2 || t.charAt(0) < 'A' || t.charAt(0) > 'Z') {
            return null;
        }

        try {
            return new Posicao(Integer.parseInt(t.substring(1)), t.charAt(0) - 'A');
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public boolean mesmaCasa(Posicao outra) {
        return this.coluna == outra.coluna && this.linha == outra.linha;
    }

    public int getColuna() {
        return this.coluna;
    }

    public int getLinha() {
        return this.linha;
    }
}
