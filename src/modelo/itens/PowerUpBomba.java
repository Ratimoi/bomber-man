package modelo.itens;

import modelo.Posicao;
import modelo.personagens.Jogador;

public class PowerUpBomba extends PowerUp {
    public PowerUpBomba(Posicao posicao) {
        super(posicao);
    }

    @Override
    public void aplicar(Jogador j) {
        j.aumentarBomba();
    }

    @Override
    public String getMensagemColeta() {
        return "Power-up! Agora voce pode plantar mais uma bomba.";
    }

    @Override
    public char getSimbolo() {
        return 'U';
    }
}
