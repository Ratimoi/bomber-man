package modelo.inimigos;

import java.util.concurrent.ThreadLocalRandom;

import modelo.Celula;
import modelo.Direcao;
import modelo.Posicao;
import modelo.Tabuleiro;
import modelo.bombas.Bomba;
import modelo.bombas.BombaArmadilha;
import modelo.personagens.Jogador;

public class InimigoSabotador extends Inimigo {
    public InimigoSabotador(Posicao posicao) {
        super(posicao, 15, 1);
    }

    @Override
    public void agir(Tabuleiro tab, Jogador j) {
        Bomba bombaEncontrada = procurarBomba(tab);

        if (bombaEncontrada != null && !bombaEncontrada.getPosicao().mesmaCasa(j.getPosicao())) {
            BombaArmadilha armadilha = desarmar(bombaEncontrada);

            if (armadilha != null) {
                Celula celula = tab.getCelula(bombaEncontrada.getPosicao());
                celula.removerBomba();
                celula.setBloco(armadilha);
                return;
            }
        }

        super.agir(tab, j);
    }

    @Override
    public Direcao decidirMovimento(Tabuleiro tab, Jogador j) {
        return direcaoAleatoria();
    }

    public BombaArmadilha desarmar(Bomba b) {
        if (!b.naMetadeInicial()) {
            return null;
        }

        char disfarce = ThreadLocalRandom.current().nextBoolean() ? '█' : '#';

        return new BombaArmadilha(b.getPosicao(), b, disfarce);
    }

    @Override
    public char getSimbolo() {
        return 'S';
    }

    public Bomba procurarBomba(Tabuleiro tab) {
        for (Direcao dir : Direcao.values()) {
            for (int passo = 1; passo <= 2; passo++) {
                int linha = this.posicao.getLinha() + dir.getdLinha() * passo;
                int coluna = this.posicao.getColuna() + dir.getdColuna() * passo;

                Posicao posicaoAtual = new Posicao(coluna, linha);
                Celula celula = tab.getCelula(posicaoAtual);

                if (celula == null || celula.getBloco() != null) {
                    break;
                }

                Bomba bomba = celula.getBomba();

                if (bomba != null) {
                    return bomba;
                }
            }
        }

        return null;
    }
}
