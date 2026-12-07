package interfaces;

import modelo.Tabuleiro;

public interface IDestrutivel {
    boolean isDestruido();
    void receberDano(Tabuleiro tab);
}
