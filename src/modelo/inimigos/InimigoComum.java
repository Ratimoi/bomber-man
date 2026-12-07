package modelo.inimigos;

import modelo.Direcao;
import modelo.Posicao;
import modelo.Tabuleiro;
import modelo.personagens.Jogador;

public class InimigoComum extends Inimigo {
    public InimigoComum(Posicao posicao) {
        super(posicao, 5, 1);
    }

    @Override
    public Direcao decidirMovimento(Tabuleiro tab, Jogador j) {
        return direcaoAleatoria();
    }

    @Override
    public char getSimbolo() {
        return 'C';
    }
}
