package gui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import excecoes.LimiteDicaException;
import excecoes.MovimentoInvalidoException;
import modelo.Celula;
import modelo.Direcao;
import modelo.EstadoJogo;
import modelo.Jogo;
import modelo.Posicao;
import modelo.personagens.Jogador;

/** Tela do jogo: tabuleiro desenhado, atributos do personagem e botoes de acao. */
public class PainelJogo extends JPanel {
    private static final int MARGEM = 26;

    private final JanelaPrincipal janela;
    private final Jogo jogo;
    private final Timer relogio;
    private final JLabel linhaStatus1 = new JLabel(" ");
    private final JLabel linhaStatus2 = new JLabel(" ");
    private final JLabel linhaMensagem = new JLabel(" ");
    private final JButton botaoPausar = new JButton("Pausar");
    private final AreaTabuleiro area = new AreaTabuleiro();
    private boolean emDialogo;

    public PainelJogo(JanelaPrincipal janela, Jogo jogo) {
        this.janela = janela;
        this.jogo = jogo;

        setLayout(new BorderLayout());

        JPanel topo = new JPanel(new BorderLayout());
        JPanel textos = new JPanel(new java.awt.GridLayout(3, 1));

        textos.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        linhaStatus1.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        textos.add(linhaStatus1);
        textos.add(linhaStatus2);
        textos.add(linhaMensagem);
        topo.add(textos, BorderLayout.CENTER);

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));

        botoes.add(criarBotao(botaoPausar, this::alternarPausa));
        botoes.add(criarBotao(new JButton("Plantar bomba (B)"), this::plantarBomba));
        botoes.add(criarBotao(new JButton("Dica"), this::pedirDica));
        botoes.add(criarBotao(new JButton("DEBUG"), jogo::alternarDebug));
        botoes.add(criarBotao(new JButton("Sair"), this::sair));

        add(topo, BorderLayout.NORTH);
        add(area, BorderLayout.CENTER);
        add(botoes, BorderLayout.SOUTH);

        configurarTeclas();
        this.relogio = new Timer(80, e -> atualizar());
    }

    public void iniciar() {
        emDialogo = false;
        relogio.start();
        requestFocusInWindow();
    }

    public void parar() {
        relogio.stop();
    }

    private JButton criarBotao(JButton botao, Runnable acao) {
        botao.setFocusable(false);
        botao.addActionListener(e -> {
            if (!emDialogo && jogo.getEstado() == EstadoJogo.EM_ANDAMENTO) {
                acao.run();
            }
        });

        return botao;
    }

    private void configurarTeclas() {
        ligar(KeyEvent.VK_W, "cima", () -> mover(Direcao.NORTE));
        ligar(KeyEvent.VK_UP, "cima2", () -> mover(Direcao.NORTE));
        ligar(KeyEvent.VK_S, "baixo", () -> mover(Direcao.SUL));
        ligar(KeyEvent.VK_DOWN, "baixo2", () -> mover(Direcao.SUL));
        ligar(KeyEvent.VK_A, "esquerda", () -> mover(Direcao.OESTE));
        ligar(KeyEvent.VK_LEFT, "esquerda2", () -> mover(Direcao.OESTE));
        ligar(KeyEvent.VK_D, "direita", () -> mover(Direcao.LESTE));
        ligar(KeyEvent.VK_RIGHT, "direita2", () -> mover(Direcao.LESTE));
        ligar(KeyEvent.VK_B, "bomba", this::plantarBomba);
        ligar(KeyEvent.VK_SPACE, "bomba2", this::plantarBomba);
        ligar(KeyEvent.VK_P, "pausa", this::alternarPausa);
        ligar(KeyEvent.VK_X, "debug", jogo::alternarDebug);
        setFocusable(true);
    }

    private void ligar(int tecla, String nome, Runnable acao) {
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(tecla, 0), nome);
        getActionMap().put(nome, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (!emDialogo && jogo.getEstado() == EstadoJogo.EM_ANDAMENTO) {
                    acao.run();
                }
            }
        });
    }

    private boolean podeAgir() {
        return !jogo.isPausado() && !jogo.isReinicioPendente();
    }

    private void mover(Direcao direcao) {
        if (!podeAgir()) {
            return;
        }

        try {
            jogo.moverJogador(direcao);
        } catch (MovimentoInvalidoException e) {
            // movimento invalido: nada acontece, o jogador pode tentar outra direcao
        }
    }

    private void plantarBomba() {
        if (podeAgir()) {
            jogo.plantarBomba();
        }
    }

    private void alternarPausa() {
        if (jogo.isPausado()) {
            jogo.continuar();
        } else {
            jogo.pausar();
        }
    }

    private void pedirDica() {
        if (!podeAgir()) {
            return;
        }

        jogo.pausar();
        emDialogo = true;

        try {
            String texto = JOptionPane.showInputDialog(janela,
                    "Informe uma posicao (linha em letra e coluna em numero, ex.: C5).\nDicas restantes: "
                            + jogo.getDicasRestantes(),
                    "Dica", JOptionPane.QUESTION_MESSAGE);

            if (texto != null) {
                Posicao posicao = Posicao.deCoordenada(texto);

                if (posicao == null) {
                    JOptionPane.showMessageDialog(janela, "Posicao invalida. Use uma letra e um numero, como C5.");
                } else {
                    try {
                        JOptionPane.showMessageDialog(janela, jogo.pedirDica(posicao), "Dica", JOptionPane.INFORMATION_MESSAGE);
                    } catch (LimiteDicaException e) {
                        JOptionPane.showMessageDialog(janela, "Voce nao tem mais dicas.", "Dica", JOptionPane.WARNING_MESSAGE);
                    }
                }
            }
        } finally {
            emDialogo = false;
            jogo.continuar();
        }
    }

    private void sair() {
        boolean estavaPausado = jogo.isPausado();

        jogo.pausar();
        emDialogo = true;

        try {
            janela.sairDoJogo();
        } finally {
            emDialogo = false;

            if (!estavaPausado) {
                jogo.continuar();
            }
        }
    }

    /** Chamado a cada 80 ms na thread da interface: atualiza a tela e trata fim de fase e de jogo. */
    private void atualizar() {
        if (emDialogo) {
            return;
        }

        if (jogo.getEstado() != EstadoJogo.EM_ANDAMENTO) {
            emDialogo = true;
            relogio.stop();
            area.repaint();
            janela.mostrarFimDeJogo(jogo.getEstado() == EstadoJogo.VITORIA);
            return;
        }

        if (jogo.isReinicioPendente()) {
            emDialogo = true;
            area.repaint();
            JOptionPane.showMessageDialog(janela,
                    "Voce perdeu uma vida! Vidas restantes: " + jogo.getJogador().getVidas()
                            + ".\nA fase sera reiniciada.",
                    "Vida perdida", JOptionPane.WARNING_MESSAGE);
            jogo.reiniciarFase();
            emDialogo = false;
        }

        atualizarTextos();
        area.repaint();
    }

    private void atualizarTextos() {
        Jogador jogador = jogo.getJogador();

        linhaStatus1.setText("Vidas: " + jogador.getVidas()
                + "    Bombas: " + jogador.getBombasAtivas() + "/" + jogador.getMaxBombas()
                + "    Raio: " + jogador.getRaioExplosao()
                + "    Pontos: " + jogador.getPontuacao());
        linhaStatus2.setText("Tempo: " + jogo.getTempoSegundos() + "s"
                + "    Inimigos: " + jogo.getInimigosRestantes()
                + "    Dicas: " + jogo.getDicasRestantes()
                + "    " + jogo.getDificuldade()
                + (jogo.isModoDebug() ? "    [DEBUG]" : ""));

        List<String> mensagens = jogo.getMensagens();

        linhaMensagem.setText(mensagens.isEmpty() ? " " : mensagens.get(mensagens.size() - 1));
        botaoPausar.setText(jogo.isPausado() ? "Continuar" : "Pausar");
    }

    /** Area onde o tabuleiro e desenhado. */
    private class AreaTabuleiro extends JPanel {
        AreaTabuleiro() {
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
}
