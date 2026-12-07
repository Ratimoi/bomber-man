package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import excecoes.MovimentoInvalidoException;
import modelo.Direcao;
import modelo.EstadoJogo;
import modelo.Jogo;
import modelo.personagens.Jogador;

/** Tela do jogo: tabuleiro desenhado, atributos do personagem e botoes de acao. */
public class PainelJogo extends JPanel {
    private final JanelaPrincipal janela;
    private final DialogosJogo dialogos;
    private final Jogo jogo;
    private final Timer relogio;
    private final JLabel linhaStatus1 = new JLabel(" ");
    private final JLabel linhaStatus2 = new JLabel(" ");
    private final JLabel linhaMensagem = new JLabel(" ");
    private final JButton botaoPausar = new JButton("Pausar");
    private final DesenhoTabuleiro area;
    private boolean emDialogo;

    public PainelJogo(JanelaPrincipal janela, Jogo jogo) {
        this.janela = janela;
        this.jogo = jogo;
        this.dialogos = new DialogosJogo(janela, jogo);
        this.area = new DesenhoTabuleiro(jogo);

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
            dialogos.pedirDica();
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
            dialogos.vidaPerdida();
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
}
