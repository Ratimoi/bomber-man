package gui;

import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import excecoes.ArquivoException;
import modelo.EstadoJogo;
import modelo.Jogo;
import persistencia.GerenciadorArquivo;
import persistencia.Ranking;
import persistencia.RegistroRanking;

/** Janela unica do programa: alterna entre o menu e a tela do jogo. */
public class JanelaPrincipal extends JFrame {
    private static final String CARTA_MENU = "menu";
    private static final String CARTA_JOGO = "jogo";

    private final GerenciadorArquivo arquivos = new GerenciadorArquivo();
    private final CardLayout cartas = new CardLayout();
    private final JPanel raiz = new JPanel(cartas);
    private Jogo jogoAtual;
    private PainelJogo painelJogo;
    private final PainelMenu painelMenu;

    public JanelaPrincipal() {
        super("Bomberman");

        this.painelMenu = new PainelMenu(this, arquivos);
        raiz.add(painelMenu, CARTA_MENU);
        setContentPane(raiz);

        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                encerrarPrograma();
            }
        });

        setSize(780, 860);
        setMinimumSize(new java.awt.Dimension(520, 600));
        setLocationRelativeTo(null);
        mostrarMenu();
        setVisible(true);
    }

    public void mostrarMenu() {
        pararJogoAtual();
        cartas.show(raiz, CARTA_MENU);
    }

    public void mostrarJogo(Jogo jogo) {
        pararJogoAtual();

        this.jogoAtual = jogo;
        jogo.iniciarTempoReal();

        this.painelJogo = new PainelJogo(this, jogo);
        raiz.add(painelJogo, CARTA_JOGO);
        cartas.show(raiz, CARTA_JOGO);
        raiz.revalidate();
        painelJogo.iniciar();
    }

    /** Fim de partida: registra no ranking e oferece "Reiniciar Jogo" ou "Novo Jogo". */
    public void mostrarFimDeJogo(boolean venceu) {
        registrarNoRanking(jogoAtual);

        String mensagem = (venceu ? "VOCE VENCEU!" : "GAME OVER") + "\nPontos: " + jogoAtual.getJogador().getPontuacao()
                + "  |  Tempo: " + jogoAtual.getTempoSegundos() + "s";
        String[] opcoes = { "Reiniciar Jogo", "Novo Jogo" };
        int escolha = JOptionPane.showOptionDialog(this, mensagem, venceu ? "Vitoria" : "Derrota",
                JOptionPane.DEFAULT_OPTION, venceu ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE,
                null, opcoes, opcoes[0]);

        if (escolha == 0) {
            jogoAtual.reiniciarJogo();
            painelJogo.iniciar();
        } else {
            mostrarMenu();
        }
    }

    /** Botao "Sair" da tela do jogo. */
    public void sairDoJogo() {
        String[] opcoes = { "Salvar e voltar ao menu", "Reiniciar Jogo", "Novo Jogo", "Continuar" };
        int escolha = JOptionPane.showOptionDialog(this, "O que voce deseja fazer?", "Sair",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[3]);

        switch (escolha) {
            case 0:
                if (salvar()) {
                    mostrarMenu();
                }
                break;
            case 1:
                jogoAtual.reiniciarJogo();
                break;
            case 2:
                mostrarMenu();
                break;
            default:
                break;
        }
    }

    /** Fechar a janela ou escolher "Sair" no menu: oferece salvar ou encerrar. */
    public void encerrarPrograma() {
        boolean emPartida = jogoAtual != null && painelJogo != null && painelJogo.isShowing()
                && jogoAtual.getEstado() == EstadoJogo.EM_ANDAMENTO;

        if (emPartida) {
            jogoAtual.pausar();

            String[] opcoes = { "Salvar e sair", "Sair sem salvar", "Cancelar" };
            int escolha = JOptionPane.showOptionDialog(this, "Ha uma partida em andamento.", "Sair do jogo",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);

            if (escolha == 0 && salvar() || escolha == 1) {
                System.exit(0);
            }

            jogoAtual.continuar();
        } else if (JOptionPane.showConfirmDialog(this, "Deseja encerrar o jogo?", "Sair",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    private boolean salvar() {
        try {
            arquivos.salvarJogo(jogoAtual, GerenciadorArquivo.CAMINHO_SAVE);
            JOptionPane.showMessageDialog(this, "Jogo salvo em " + GerenciadorArquivo.CAMINHO_SAVE + ".");
            return true;
        } catch (ArquivoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage().trim(), "Erro ao salvar", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    private void pararJogoAtual() {
        if (painelJogo != null) {
            painelJogo.parar();
            raiz.remove(painelJogo);
            painelJogo = null;
        }

        if (jogoAtual != null) {
            jogoAtual.encerrar();
        }
    }

    private void registrarNoRanking(Jogo jogo) {
        Ranking ranking;

        try {
            ranking = arquivos.carregarRanking();
        } catch (ArquivoException e) {
            ranking = new Ranking();
        }

        ranking.adicionar(new RegistroRanking(jogo.getJogador().getNome(), jogo.getJogador().getPontuacao(),
                jogo.getTempoSegundos()));

        try {
            arquivos.salvarRanking(ranking);
        } catch (ArquivoException e) {
            JOptionPane.showMessageDialog(this, e.getMessage().trim(), "Erro no ranking", JOptionPane.ERROR_MESSAGE);
        }
    }
}
