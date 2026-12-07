package modelo.blocos;

import modelo.Posicao;
import modelo.itens.Item;

public class BlocoDestrutivo extends Bloco {
    private final Item itemOculto;

    public BlocoDestrutivo(Posicao posicao, Item itemOculto) {
        super(posicao);
        this.itemOculto = itemOculto;
    }

    @Override
    public char getSimbolo() {
        return '#';
    }

    public Item getItemOculto() {
        return itemOculto;
    }
}
