package console;

import java.util.Scanner;

import excecoes.ArquivoException;
import excecoes.LimiteDicaException;
import excecoes.MovimentoInvalidoException;
import modelo.EstadoJogo;
import modelo.Jogo;
import modelo.Posicao;
import modelo.bombas.Bomba;
import modelo.personagens.Jogador;
import persistencia.GerenciadorArquivo;
import persistencia.Ranking;
import persistencia.RegistroRanking;

/** Partida no console, por turnos: leitura de comandos e desenho da tela. */
public class ModoConsole {
    private enum Saida {
        FIM_DE_JOGO, MENU, REINICIAR
    }

    public static void jogar(Scanner scanner, GerenciadorArquivo arquivos, Jogo jogo) {
        while (true) {
            Saida saida = rodarPartida(scanner, arquivos, jogo);

            if (saida == Saida.MENU) {
                return;
            }

            if (saida == Saida.FIM_DE_JOGO) {
                registrarNoRanking(arquivos, jogo);

                String resultado = jogo.getEstado() == EstadoJogo.VITORIA ? "VITORIA!" : "GAME OVER";
                String resumo = resultado + "\nPontos: " + jogo.getJogador().getPontuacao() + " | Tempo: " + jogo.getTempoSegundos() + "s";

                if (Tela.escolher(scanner, "FIM DE JOGO", resumo, "Reiniciar Jogo", "Novo Jogo") == 2) {
                    return;
                }
            }

            jogo.reiniciarJogo();
        }
    }

    private static Saida rodarPartida(Scanner scanner, GerenciadorArquivo arquivos, Jogo jogo) {
        String aviso = null;

        while (!jogo.verificarFimJogo()) {
            imprimirTela(jogo, aviso);
            aviso = null;

            if (jogo.isReinicioPendente()) {
                Tela.pausar(scanner, "Pressione ENTER para reiniciar a fase...");
                jogo.reiniciarFase();
                continue;
            }

            System.out.print("Comando: ");
            String entrada = scanner.nextLine().trim().toUpperCase();

            if (entrada.isEmpty()) {
                continue;
            }

            switch (entrada.charAt(0)) {
                case 'Q':
                    Saida saida = menuSair(scanner, arquivos, jogo);

                    if (saida != null) {
                        return saida;
                    }
                    break;
                case 'W':
                    aviso = executar(jogo, 'N');
                    break;
                case 'A':
                    aviso = executar(jogo, 'O');
                    break;
                case 'S':
                    aviso = executar(jogo, 'S');
                    break;
                case 'D':
                    aviso = executar(jogo, 'L');
                    break;
                case 'B':
                    aviso = executar(jogo, 'B');
                    break;
                case 'H':
                    aviso = pedirDica(scanner, jogo);
                    break;
                case 'E':
                    jogo.esperar();
                    break;
                case 'X':
                    jogo.alternarDebug();
                    aviso = jogo.isModoDebug()
                            ? "DEBUG ligado: power-ups e a porta aparecem sob os caixotes."
                            : "DEBUG desligado.";
                    break;
                default:
                    aviso = "Comando invalido.";
                    break;
            }
        }

        imprimirTela(jogo, null);
        System.out.println();
        System.out.println(jogo.getEstado() == EstadoJogo.VITORIA ? "*** VOCE VENCEU! ***" : "*** GAME OVER ***");
        Tela.pausar(scanner, "Pressione ENTER para continuar...");

        return Saida.FIM_DE_JOGO;
    }

    private static String pedirDica(Scanner scanner, Jogo jogo) {
        if (jogo.getDicasRestantes() <= 0) {
            return "Sem dicas restantes.";
        }

        System.out.print("Informe uma posicao (ex.: C5): ");
        Posicao posicao = Posicao.deCoordenada(scanner.nextLine());

        if (posicao == null) {
            return "Posicao invalida. Use uma letra e um numero, como C5.";
        }

        try {
            return jogo.pedirDica(posicao);
        } catch (LimiteDicaException e) {
            return "Sem dicas restantes.";
        }
    }

    private static String executar(Jogo jogo, char comando) {
        try {
            jogo.processarTurno(comando);
            return null;
        } catch (MovimentoInvalidoException e) {
            return "Movimento invalido: ha uma parede ou o limite do mapa. Tente outra direcao.";
        }
    }

    private static Saida menuSair(Scanner scanner, GerenciadorArquivo arquivos, Jogo jogo) {
        int opcao = Tela.escolher(scanner, "PAUSA", null,
                "Salvar jogo e voltar ao menu",
                "Reiniciar jogo",
                "Novo jogo (volta ao menu sem salvar)",
                "Continuar jogando");

        switch (opcao) {
            case 1:
                try {
                    arquivos.salvarJogo(jogo, GerenciadorArquivo.CAMINHO_SAVE);
                    Tela.limpar();
                    Tela.cabecalho("JOGO SALVO");
                    Tela.pausar(scanner, "Jogo salvo em " + GerenciadorArquivo.CAMINHO_SAVE + ". Pressione ENTER...");
                    return Saida.MENU;
                } catch (ArquivoException e) {
                    Tela.mostrarErro(scanner, e);
                    return null;
                }
            case 2:
                return Saida.REINICIAR;
            case 3:
                return Saida.MENU;
            default:
                return null;
        }
    }

    private static void imprimirTela(Jogo jogo, String aviso) {
        Jogador jogador = jogo.getJogador();

        Tela.limpar();
        Tela.cabecalho("BOMBERMAN | " + jogador.getNome() + " | " + jogo.getDificuldade() + (jogo.isModoDebug() ? " | DEBUG" : ""));
        Tela.imprimirTabuleiro(jogo);
        Tela.separador();
        System.out.println("Vidas: " + jogador.getVidas()
                + " | Bombas: " + jogador.getBombasAtivas() + "/" + jogador.getMaxBombas()
                + " | Raio: " + jogador.getRaioExplosao()
                + " | Pontos: " + jogador.getPontuacao()
                + " | Dicas: " + jogo.getDicasRestantes());
        System.out.println("Turno: " + jogo.getTurno()
                + " | Tempo: " + jogo.getTempoSegundos() + "s"
                + " | Inimigos: " + jogo.getInimigosRestantes()
                + " | Explosao em: " + temposDasBombas(jogo));
        Tela.separador();

        for (String mensagem : jogo.getMensagens()) {
            System.out.println("> " + mensagem);
        }

        if (aviso != null) {
            System.out.println("> " + aviso);
        }

        System.out.println();
        Tela.legenda();
        Tela.comandos();
    }

    private static String temposDasBombas(Jogo jogo) {
        Bomba[] bombas = jogo.getBombas();

        if (bombas.length == 0) {
            return "-";
        }

        StringBuilder tempos = new StringBuilder();

        for (int i = 0; i < bombas.length; i++) {
            tempos.append(i == 0 ? "" : ", ").append(bombas[i].getTempoRestante());
        }

        return tempos + " turno(s)";
    }

    private static void registrarNoRanking(GerenciadorArquivo arquivos, Jogo jogo) {
        Ranking ranking;

        try {
            ranking = arquivos.carregarRanking();
        } catch (ArquivoException e) {
            ranking = new Ranking();
        }

        Jogador jogador = jogo.getJogador();

        ranking.adicionar(new RegistroRanking(jogador.getNome(), jogador.getPontuacao(), jogo.getTempoSegundos()));

        try {
            arquivos.salvarRanking(ranking);
        } catch (ArquivoException e) {
            System.out.println(e.getMessage().trim());
        }
    }
}
