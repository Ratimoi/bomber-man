package gui;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import excecoes.ArquivoException;
import modelo.Dificuldade;
import modelo.Jogo;
import persistencia.GerenciadorArquivo;
import persistencia.RegistroRanking;

/** Tela de boas-vindas com os botoes Jogar, Ranking e Sair. */
public class PainelMenu extends JPanel {
    private final JanelaPrincipal janela;
    private final GerenciadorArquivo arquivos;

    public PainelMenu(JanelaPrincipal janela, GerenciadorArquivo arquivos) {
        this.janela = janela;
        this.arquivos = arquivos;

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createEmptyBorder(60, 40, 40, 40));

        JLabel titulo = new JLabel("BOMBERMAN");
        titulo.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 48));
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitulo = new JLabel("Destrua os caixotes, derrote os inimigos e encontre a porta de saida.");
        subtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(titulo);
        add(Box.createVerticalStrut(10));
        add(subtitulo);
        add(Box.createVerticalStrut(50));
        add(criarBotao("Jogar", this::onJogar));
        add(Box.createVerticalStrut(15));
        add(criarBotao("Ranking", this::onRanking));
        add(Box.createVerticalStrut(15));
        add(criarBotao("Sair", this::onSair));
    }

    private JButton criarBotao(String texto, Runnable acao) {
        JButton botao = new JButton(texto);

        botao.setAlignmentX(Component.CENTER_ALIGNMENT);
        botao.setMaximumSize(new Dimension(260, 48));
        botao.setPreferredSize(new Dimension(260, 48));
        botao.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 18));
        botao.addActionListener(e -> acao.run());

        return botao;
    }

    private void onJogar() {
        String[] opcoes = { "Novo jogo", "Carregar jogo salvo", "Cancelar" };
        int escolha = JOptionPane.showOptionDialog(janela, "O que voce deseja fazer?", "Jogar",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[0]);

        if (escolha == 0) {
            novoJogo();
        } else if (escolha == 1) {
            onCarregar();
        }
    }

    private void novoJogo() {
        JTextField campoNome = new JTextField(15);
        JComboBox<String> dificuldade = new JComboBox<>(new String[] { "Facil", "Medio", "Dificil" });
        JPanel formulario = new JPanel();

        formulario.setLayout(new BoxLayout(formulario, BoxLayout.Y_AXIS));
        formulario.add(new JLabel("Seu nome (para o ranking):"));
        formulario.add(campoNome);
        formulario.add(Box.createVerticalStrut(10));
        formulario.add(new JLabel("Dificuldade (o facil nao tem inimigo sabotador):"));
        formulario.add(dificuldade);

        int resposta = JOptionPane.showConfirmDialog(janela, formulario, "Novo jogo",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (resposta != JOptionPane.OK_OPTION) {
            return;
        }

        String nome = campoNome.getText().trim();
        Jogo jogo = new Jogo(Dificuldade.values()[dificuldade.getSelectedIndex()], nome.isEmpty() ? "Jogador" : nome);

        jogo.iniciar();
        janela.mostrarJogo(jogo);
    }

    private void onCarregar() {
        try {
            janela.mostrarJogo(arquivos.carregarJogo(GerenciadorArquivo.CAMINHO_SAVE));
        } catch (ArquivoException e) {
            JOptionPane.showMessageDialog(janela, e.getMessage().trim(), "Nao foi possivel carregar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void onRanking() {
        StringBuilder texto = new StringBuilder();

        try {
            ArrayList<RegistroRanking> top10 = arquivos.carregarRanking().getTop10();

            if (top10.isEmpty()) {
                texto.append("Nenhum registro ainda. Jogue uma partida!");
            }

            for (int i = 0; i < top10.size(); i++) {
                texto.append(String.format("%2d. ", i + 1)).append(top10.get(i)).append('\n');
            }
        } catch (ArquivoException e) {
            texto.append(e.getMessage().trim());
        }

        JTextArea area = new JTextArea(texto.toString(), 12, 32);

        area.setEditable(false);
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 14));

        JOptionPane.showMessageDialog(janela, new JScrollPane(area), "Ranking - Top 10", JOptionPane.PLAIN_MESSAGE);
    }

    private void onSair() {
        janela.encerrarPrograma();
    }
}
