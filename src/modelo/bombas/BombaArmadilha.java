package modelo.bombas;

import modelo.Posicao;
import modelo.blocos.Bloco;

public class BombaArmadilha extends Bloco {
    private final Bomba bombaOriginal;
    private final char simboloDisfarce;

    public BombaArmadilha(Posicao posicao, Bomba bombaOriginal, char simboloDisfarce) {
        super(posicao);
        this.bombaOriginal = bombaOriginal;
        this.simboloDisfarce = simboloDisfarce;
    }

    @Override
    public char getSimbolo() {
        return simboloDisfarce;
    }

    public Bomba getBombaOriginal() {
        return bombaOriginal;
    }
}