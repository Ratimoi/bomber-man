package gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.JPanel;

import modelo.Celula;
import modelo.Jogo;
import modelo.Posicao;

/** Desenha o tabuleiro, as chamas, os personagens e o aviso de pausa. */
class DesenhoTabuleiro extends JPanel {
    private static final int MARGEM = 26;

    private final Jogo jogo;

    DesenhoTabuleiro(Jogo jogo) {
        this.jogo = jogo;
        setBackground(new Color(30, 32, 38));
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int n = jogo.getTabuleiro().getTamanho();
        int celula = Math.max(8, Math.min((getWidth() - MARGEM) / n, (getHeight() - MARGEM) / n));
        int x0 = (getWidth() - celula * n - MARGEM) / 2 + MARGEM;
        int y0 = (getHeight() - celula * n - MARGEM) / 2 + MARGEM;

        g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, Math.max(9, Math.min(13, celula / 2))));
        g2.setColor(new Color(190, 190, 190));

        for (int i = 0; i < n; i++) {
            texto(g2, String.valueOf(i), x0 + i * celula, y0 - MARGEM, celula, MARGEM);
            texto(g2, String.valueOf((char) ('A' + i)), x0 - MARGEM, y0 + i * celula, MARGEM, celula);
        }

        for (int linha = 0; linha < n; linha++) {
            for (int coluna = 0; coluna < n; coluna++) {
                Posicao posicao = new Posicao(coluna, linha);

                desenharCelula(g2, jogo.getSimboloNaPosicao(posicao), jogo.getTabuleiro().getCelula(posicao),
                        x0 + coluna * celula, y0 + linha * celula, celula);
            }
        }

        if (jogo.isPausado()) {
            g2.setColor(new Color(0, 0, 0, 150));
            g2.fillRect(x0, y0, celula * n, celula * n);
            g2.setColor(Color.WHITE);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 36));
            texto(g2, "PAUSADO", x0, y0, celula * n, celula * n);
        }

        g2.dispose();
    }

    private void desenharCelula(Graphics2D g2, char simbolo, Celula celula, int x, int y, int t) {
        g2.setColor(new Color(46, 90, 52));
        g2.fillRect(x, y, t, t);
        g2.setColor(new Color(40, 78, 46));
        g2.drawRect(x, y, t, t);

        boolean itemSobCaixote = (simbolo == 'U' || simbolo == 'O' || simbolo == 'D') && celula.getBloco() != null;

        if (simbolo == '█') {
            g2.setColor(new Color(120, 124, 135));
            g2.fillRect(x, y, t, t);
            g2.setColor(new Color(85, 88, 98));
            g2.drawRect(x + 1, y + 1, t - 3, t - 3);
        } else if (simbolo == '#' || itemSobCaixote) {
            caixote(g2, x, y, t);
        }

        int m = Math.max(2, t / 8);

        switch (simbolo) {
            case 'B':
                g2.setColor(Color.BLACK);
                g2.fillOval(x + m, y + m, t - 2 * m, t - 2 * m);
                g2.setColor(new Color(255, 200, 0));
                g2.fillOval(x + t / 2, y + m / 2, Math.max(3, t / 6), Math.max(3, t / 6));
                break;
            case '+':
                g2.setColor(new Color(255, 120, 0));
                g2.fillRect(x + 1, y + 1, t - 2, t - 2);
                g2.setColor(new Color(255, 230, 80));
                g2.fillOval(x + t / 4, y + t / 4, t / 2, t / 2);
                break;
            case 'P':
                bolinha(g2, x, y, t, new Color(70, 150, 255), "P");
                break;
            case 'C':
                bolinha(g2, x, y, t, new Color(120, 200, 80), "C");
                break;
            case 'R':
                bolinha(g2, x, y, t, new Color(225, 70, 70), "R");
                break;
            case 'S':
                bolinha(g2, x, y, t, new Color(170, 90, 210), "S");
                break;
            case 'U':
                item(g2, x, y, t, new Color(0, 200, 200), "B+", itemSobCaixote);
                break;
            case 'O':
                item(g2, x, y, t, new Color(255, 200, 0), "R+", itemSobCaixote);
                break;
            case 'D':
                item(g2, x, y, t, new Color(240, 240, 240), "D", itemSobCaixote);
                break;
            default:
                break;
        }
    }

    private void caixote(Graphics2D g2, int x, int y, int t) {
        g2.setColor(new Color(165, 115, 60));
        g2.fillRect(x + 1, y + 1, t - 2, t - 2);
        g2.setColor(new Color(110, 72, 34));
        g2.setStroke(new BasicStroke(2));
        g2.drawRect(x + 2, y + 2, t - 5, t - 5);
        g2.drawLine(x + 2, y + 2, x + t - 3, y + t - 3);
        g2.drawLine(x + t - 3, y + 2, x + 2, y + t - 3);
        g2.setStroke(new BasicStroke(1));
    }

    private void bolinha(Graphics2D g2, int x, int y, int t, Color cor, String letra) {
        int m = Math.max(2, t / 8);

        g2.setColor(cor);
        g2.fillOval(x + m, y + m, t - 2 * m, t - 2 * m);
        g2.setColor(Color.BLACK);
        g2.drawOval(x + m, y + m, t - 2 * m, t - 2 * m);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(9, t / 2)));
        texto(g2, letra, x, y, t, t);
    }

    private void item(Graphics2D g2, int x, int y, int t, Color cor, String letra, boolean sobCaixote) {
        int m = sobCaixote ? t / 4 : Math.max(2, t / 6);

        g2.setColor(cor);
        g2.fillRoundRect(x + m, y + m, t - 2 * m, t - 2 * m, 6, 6);
        g2.setColor(Color.BLACK);
        g2.drawRoundRect(x + m, y + m, t - 2 * m, t - 2 * m, 6, 6);
        g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, t / 3)));
        texto(g2, letra, x, y, t, t);
    }

    private void texto(Graphics2D g2, String texto, int x, int y, int largura, int altura) {
        FontMetrics fm = g2.getFontMetrics();

        g2.drawString(texto, x + (largura - fm.stringWidth(texto)) / 2, y + (altura - fm.getHeight()) / 2 + fm.getAscent());
    }
}
