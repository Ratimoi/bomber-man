package modelo.inimigos;

import modelo.Celula;
import modelo.Direcao;
import modelo.Posicao;
import modelo.Tabuleiro;
import modelo.personagens.Jogador;

public class InimigoRastreador extends Inimigo {
    private boolean perseguindo;

    public InimigoRastreador(Posicao posicao) {
        super(posicao, 10, 2);
    }

    public boolean avistar(Tabuleiro tab, Jogador j) {
        for (Direcao dir : Direcao.values()) {
            for (int passo = 1; passo <= tab.getTamanho(); passo++) {
                int linha = this.posicao.getLinha() + dir.getdLinha() * passo;
                int coluna = this.posicao.getColuna() + dir.getdColuna() * passo;

                Posicao posicaoAtual = new Posicao(coluna, linha);

                Celula celula = tab.getCelula(posicaoAtual);

                if (celula == null || celula.getBloco() != null) {
                    break;
                }

                if (posicaoAtual.mesmaCasa(j.getPosicao())) {
                    perseguindo = true;
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public Direcao decidirMovimento(Tabuleiro tab, Jogador j) {
        if (perseguindo || avistar(tab, j)) {
            if (j.getPosicao().getLinha() < this.posicao.getLinha()) {
                return Direcao.NORTE;
            }

            if (j.getPosicao().getLinha() > this.posicao.getLinha()) {
                return Direcao.SUL;
            }

            if (j.getPosicao().getColuna() < this.posicao.getColuna()) {
                return Direcao.OESTE;
            }

            if (j.getPosicao().getColuna() > this.posicao.getColuna()) {
                return Direcao.LESTE;
            }
        }

        return direcaoAleatoria();
    }

    @Override
    public char getSimbolo() {
        return 'R';
    }
}
