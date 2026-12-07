package modelo;

import modelo.blocos.Bloco;
import modelo.bombas.Bomba;
import modelo.itens.Item;

public class Celula {
    private Bloco bloco;
    private Bomba bomba;
    private Item item;

    public Bloco getBloco() {
        return bloco;
    }

    public Bomba getBomba() {
        return bomba;
    }

    public Item getItem() {
        return item;
    }

    public char getSimbolo() {
        if (bloco != null) {
            return bloco.getSimbolo();
        }

        if (bomba != null) {
            return bomba.getSimbolo();
        }

        return item != null ? item.getSimbolo() : ' ';
    }

    public boolean isTransponivel() {
        return bloco == null && bomba == null;
    }

    public void removerBloco() {
        bloco = null;
    }

    public void removerBomba() {
        bomba = null;
    }

    public void setBloco(Bloco bloco) {
        this.bloco = bloco;
    }

    public void setBomba(Bomba bomba) {
        this.bomba = bomba;
    }

    public void setItem(Item item) {
        this.item = item;
    }
}
