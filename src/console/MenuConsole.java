package console;

import java.util.ArrayList;
import java.util.Scanner;

import excecoes.ArquivoException;
import modelo.Dificuldade;
import modelo.Jogo;
import persistencia.GerenciadorArquivo;
import persistencia.RegistroRanking;

/** Menus do console: jogar, ranking e sair. */
public class MenuConsole {
    public static void executar() {
        Scanner scanner = new Scanner(System.in);
        GerenciadorArquivo arquivos = new GerenciadorArquivo();
        boolean sair = false;

        while (!sair) {
            int opcao = Tela.escolher(scanner, "BOMBERMAN",
                    "Bem-vindo! Destrua os caixotes, derrote todos os\ninimigos e encontre a porta de saída.",
                    "Jogar", "Ranking", "Sair");

            switch (opcao) {
                case 1:
                    menuJogar(scanner, arquivos);
                    break;
                case 2:
                    mostrarRanking(scanner, arquivos);
                    break;
                default:
                    sair = true;
                    break;
            }
        }

        Tela.limpar();
        System.out.println("Ate a proxima!");
        scanner.close();
    }

    private static void menuJogar(Scanner scanner, GerenciadorArquivo arquivos) {
        int opcao = Tela.escolher(scanner, "JOGAR", null, "Novo jogo", "Carregar jogo salvo", "Voltar");

        if (opcao == 1) {
            Tela.limpar();
            Tela.cabecalho("NOVO JOGO");
            System.out.println();
            System.out.print("Digite seu nome: ");
            String nome = scanner.nextLine().trim();

            int nivel = Tela.escolher(scanner, "DIFICULDADE", "O nivel facil nao tem inimigo sabotador.", "Facil", "Medio", "Dificil");
            Dificuldade dificuldade = Dificuldade.values()[nivel - 1];

            Jogo jogo = new Jogo(dificuldade, nome.isEmpty() ? "Jogador" : nome);
            jogo.iniciar();
            ModoConsole.jogar(scanner, arquivos, jogo);
        } else if (opcao == 2) {
            try {
                ModoConsole.jogar(scanner, arquivos, arquivos.carregarJogo(GerenciadorArquivo.CAMINHO_SAVE));
            } catch (ArquivoException e) {
                Tela.mostrarErro(scanner, e);
            }
        }
    }

    private static void mostrarRanking(Scanner scanner, GerenciadorArquivo arquivos) {
        Tela.limpar();
        Tela.cabecalho("RANKING - TOP 10");
        System.out.println();

        try {
            ArrayList<RegistroRanking> top10 = arquivos.carregarRanking().getTop10();

            if (top10.isEmpty()) {
                System.out.println("Nenhum registro ainda. Jogue uma partida!");
            }

            for (int i = 0; i < top10.size(); i++) {
                System.out.println(String.format("%2d. ", i + 1) + top10.get(i));
            }
        } catch (ArquivoException e) {
            System.out.println(e.getMessage().trim());
        }

        Tela.pausar(scanner, "Pressione ENTER para voltar...");
    }
}
