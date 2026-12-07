package modelo.blocos;

import modelo.Posicao;

public class BlocoIndestrutivo extends Bloco {
    public BlocoIndestrutivo(Posicao posicao) {
        super(posicao);
    }

    @Override
    public char getSimbolo() {
        return '█';
    }
}
