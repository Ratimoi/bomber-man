package modelo;

public class Tabuleiro {
    private final Celula[][] celulas;
    private final int tamanho;

    public Tabuleiro(int tamanho) {
        this.celulas = new Celula[tamanho][tamanho];
        this.tamanho = tamanho;

        for (int linha = 0; linha < tamanho; linha++) {
            for (int coluna = 0; coluna < tamanho; coluna++) {
                this.celulas[linha][coluna] = new Celula();
            }
        }
    }

    public Celula getCelula(Posicao p) {
        if (posicaoValida(p)) {
            return celulas[p.getLinha()][p.getColuna()];
        }
        return null;
    }

    public int getTamanho() {
        return tamanho;
    }

    public boolean isLivre(Posicao p) {
        Celula celula = getCelula(p);

        return celula != null && celula.isTransponivel();
    }

    public boolean posicaoValida(Posicao p) {
        return p.getColuna() >= 0 && p.getColuna() < tamanho && p.getLinha() >= 0 && p.getLinha() < tamanho;
    }
}
