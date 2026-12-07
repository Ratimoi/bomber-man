package gui;

import javax.swing.JOptionPane;

import excecoes.LimiteDicaException;
import modelo.Jogo;
import modelo.Posicao;

/** Janelas de dialogo da tela do jogo: pedir dica e aviso de vida perdida. */
class DialogosJogo {
    private final JanelaPrincipal janela;
    private final Jogo jogo;

    DialogosJogo(JanelaPrincipal janela, Jogo jogo) {
        this.janela = janela;
        this.jogo = jogo;
    }

    void pedirDica() {
        String texto = JOptionPane.showInputDialog(janela,
                "Informe uma posicao (linha em letra e coluna em numero, ex.: C5).\nDicas restantes: "
                        + jogo.getDicasRestantes(),
                "Dica", JOptionPane.QUESTION_MESSAGE);

        if (texto == null) {
            return;
        }

        Posicao posicao = Posicao.deCoordenada(texto);

        if (posicao == null) {
            JOptionPane.showMessageDialog(janela, "Posicao invalida. Use uma letra e um numero, como C5.");
            return;
        }

        try {
            JOptionPane.showMessageDialog(janela, jogo.pedirDica(posicao), "Dica", JOptionPane.INFORMATION_MESSAGE);
        } catch (LimiteDicaException e) {
            JOptionPane.showMessageDialog(janela, "Voce nao tem mais dicas.", "Dica", JOptionPane.WARNING_MESSAGE);
        }
    }

    void vidaPerdida() {
        JOptionPane.showMessageDialog(janela,
                "Voce perdeu uma vida! Vidas restantes: " + jogo.getJogador().getVidas()
                        + ".\nA fase sera reiniciada.",
                "Vida perdida", JOptionPane.WARNING_MESSAGE);
    }
}
