package modelo.blocos;

import modelo.ElementoMapa;
import modelo.Posicao;

abstract public class Bloco extends ElementoMapa {
    protected Bloco(Posicao posicao) {
        super(posicao);
    }
}
