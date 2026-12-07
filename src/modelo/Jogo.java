package modelo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

import excecoes.ArquivoException;
import excecoes.LimiteBombaException;
import excecoes.LimiteDicaException;
import excecoes.MovimentoInvalidoException;
import modelo.blocos.BlocoDestrutivo;
import modelo.bombas.Bomba;
import modelo.bombas.BombaArmadilha;
import modelo.bombas.Explosao;
import modelo.inimigos.Inimigo;
import modelo.itens.Item;
import modelo.itens.PortaSaida;
import modelo.itens.PowerUp;
import modelo.itens.PowerUpBomba;
import modelo.itens.PowerUpRaio;
import modelo.personagens.Jogador;
import modelo.threads.ThreadBomba;
import modelo.threads.ThreadInimigo;
import modelo.threads.ThreadJogo;
import persistencia.GeradorMapa;

public class Jogo {
    private static final int TAMANHO_PADRAO = 11;
    private static final int TEMPO_BOMBA = 5;
    private static final long DURACAO_FOGO_MS = 700;
    private static final int MAX_MENSAGENS = 20;

    private Bomba bombaPlantadaNoTurno;
    private Bomba[] bombas;
    private int dicasRestantes;
    private Dificuldade dificuldade;
    private EstadoJogo estado;
    private List<Posicao> fogo = new ArrayList<>();
    private long fogoAteMs = Long.MAX_VALUE;
    private long inicioMs;
    private Inimigo[] inimigos;
    private Jogador jogador;
    private List<String> mensagens = new ArrayList<>();
    private boolean modoDebug;
    private Runnable ouvinte;
    private boolean pausado;
    private long pausadoDesdeMs;
    private String nomeJogador;
    private boolean reinicioPendente;
    private long semente;
    private Tabuleiro tabuleiro;
    private long tempoAnteriorMs;
    private boolean tempoReal;
    private final List<ThreadJogo> threads = new ArrayList<>();
    private int turno;

    public Jogo(Dificuldade dificuldade, String nomeJogador) {
        this.dificuldade = dificuldade;
        this.nomeJogador = nomeJogador;
    }

    public synchronized void alternarDebug() {
        this.modoDebug = !this.modoDebug;
    }

    public synchronized Bomba[] getBombas() {
        return bombas.clone();
    }

    public synchronized int getDicasRestantes() {
        return dicasRestantes;
    }

    public synchronized Dificuldade getDificuldade() {
        return dificuldade;
    }

    public synchronized EstadoJogo getEstado() {
        return estado;
    }

    public synchronized Inimigo[] getInimigos() {
        return inimigos.clone();
    }

    public synchronized int getInimigosRestantes() {
        int vivos = 0;

        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido()) {
                vivos++;
            }
        }

        return vivos;
    }

    public synchronized Jogador getJogador() {
        return jogador;
    }

    public synchronized List<String> getMensagens() {
        int de = Math.max(0, mensagens.size() - 5);

        return new ArrayList<>(mensagens.subList(de, mensagens.size()));
    }

    public synchronized long getSemente() {
        return semente;
    }

    public synchronized Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public synchronized long getTempoSegundos() {
        long agora = pausado ? pausadoDesdeMs : System.currentTimeMillis();

        return (tempoAnteriorMs + agora - inicioMs) / 1000;
    }

    public synchronized int getTurno() {
        return turno;
    }

    public synchronized boolean isModoDebug() {
        return modoDebug;
    }

    public synchronized boolean isReinicioPendente() {
        return reinicioPendente;
    }

    public synchronized void restaurar(Tabuleiro tabuleiro, Jogador jogador, List<Inimigo> inimigos, List<Bomba> bombas, int turno, int dicasRestantes, boolean modoDebug, long semente, long tempoSegundos) {
        this.tabuleiro = tabuleiro;
        this.jogador = jogador;
        this.inimigos = inimigos.toArray(new Inimigo[0]);
        this.bombas = bombas.toArray(new Bomba[0]);
        this.turno = turno;
        this.dicasRestantes = dicasRestantes;
        this.modoDebug = modoDebug;
        this.semente = semente;
        this.estado = EstadoJogo.EM_ANDAMENTO;
        this.reinicioPendente = false;
        this.bombaPlantadaNoTurno = null;
        limparTurno();
        this.tempoAnteriorMs = tempoSegundos * 1000;
        this.inicioMs = System.currentTimeMillis();
    }

    public synchronized void imprimir() {
        int tamanho = this.tabuleiro.getTamanho();
        StringBuilder cabecalho = new StringBuilder("  ");

        for (int coluna = 0; coluna < tamanho; coluna++) {
            cabecalho.append(String.format("%2d ", coluna));
        }

        System.out.println(cabecalho);

        for (int linha = 0; linha < tamanho; linha++) {
            System.out.print((char) ('A' + linha) + " ");

            for (int coluna = 0; coluna < tamanho; coluna++) {
                System.out.print(" " + getSimboloNaPosicao(new Posicao(coluna, linha)) + " ");
            }
            System.out.println();
        }
    }

    public synchronized char getSimboloNaPosicao(Posicao posicao) {
        for (Posicao emChamas : getFogo()) {
            if (mesmaPosicao(emChamas, posicao)) {
                return '+';
            }
        }

        if (!jogador.isDestruido() && mesmaPosicao(jogador.getPosicao(), posicao)) {
            return jogador.getSimbolo();
        }

        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido() && mesmaPosicao(inimigo.getPosicao(), posicao)) {
                return inimigo.getSimbolo();
            }
        }

        Celula celula = this.tabuleiro.getCelula(posicao);

        if (modoDebug && celula.getBloco() instanceof BlocoDestrutivo) {
            Item oculto = ((BlocoDestrutivo) celula.getBloco()).getItemOculto();

            if (oculto != null) {
                return oculto.getSimbolo();
            }
        }

        return celula.getSimbolo();
    }

    public synchronized void atualizarBombas() {
        List<Bomba> restantes = new ArrayList<>();

        for (Bomba bomba : bombas) {
            Celula celula = this.tabuleiro.getCelula(bomba.getPosicao());

            if (celula == null || celula.getBomba() != bomba) {
                bomba.getDono().liberarBomba();
                continue;
            }

            if (bomba != bombaPlantadaNoTurno) {
                bomba.tick();
            }

            if (bomba.getTempoRestante() <= 0) {
                explodirBomba(bomba, celula);
            } else {
                restantes.add(bomba);
            }
        }

        this.bombas = restantes.toArray(new Bomba[0]);
        this.bombaPlantadaNoTurno = null;
    }

    private void aplicarDanoExplosao(Explosao explosao) {
        if (!jogador.isDestruido() && explosao.atinge(jogador.getPosicao())) {
            jogadorAtingido("Voce foi atingido pela explosao!");
        }

        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido() && explosao.atinge(inimigo.getPosicao())) {
                inimigo.receberDano(this.tabuleiro);
                jogador.adicionarPontos(inimigo.getPontos());
                registrar("Inimigo derrotado! +" + inimigo.getPontos() + " pontos.");
            }
        }
    }

    private void avancarTurno() {
        moverInimigos();
        atualizarBombas();
        verificarColisoes();
        verificarFimJogo();
        this.turno++;
    }

    private boolean mesmaPosicao(Posicao a, Posicao b) {
        return a.getLinha() == b.getLinha() && a.getColuna() == b.getColuna();
    }

    private void coletarItemNaPosicao(Posicao posicao) {
        Celula celula = this.tabuleiro.getCelula(posicao);
        Item item = celula.getItem();

        if (item != null) {
            item.coletar(this.jogador, this);

            if (item instanceof PowerUpBomba) {
                registrar("Power-up! Agora voce pode plantar mais uma bomba.");
            } else if (item instanceof PowerUpRaio) {
                registrar("Power-up! O raio da explosao aumentou.");
            } else if (item instanceof PortaSaida) {
                registrar(((PortaSaida) item).isAberta()
                        ? "Voce escapou pela porta de saida!"
                        : "A porta esta trancada: derrote todos os inimigos primeiro.");
            }

            if (!(item instanceof PortaSaida) || ((PortaSaida) item).isAberta()) {
                celula.setItem(null);
            }
        }
    }

    private Direcao direcaoDe(char cmd) {
        return switch (cmd) {
            case 'N' -> Direcao.NORTE;
            case 'S' -> Direcao.SUL;
            case 'L' -> Direcao.LESTE;
            case 'O' -> Direcao.OESTE;
            default -> null;
        };
    }

    private void detonarArmadilha(Celula celula, BombaArmadilha armadilha) {
        celula.removerBloco();

        Explosao explosao = armadilha.getBombaOriginal().explodir(this.tabuleiro);

        registrar("Era uma armadilha! Ela detonou.");
        adicionarFogo(explosao.getCelulasAtingidas());
        aplicarDanoExplosao(explosao);
    }

    private void jogadorAtingido(String motivo) {
        if (reinicioPendente || jogador.isDestruido()) {
            return;
        }

        jogador.receberDano(this.tabuleiro);

        if (jogador.isDestruido()) {
            registrar(motivo + " Suas vidas acabaram.");
        } else {
            reinicioPendente = true;
            registrar(motivo + " Vidas restantes: " + jogador.getVidas() + ".");
        }
    }

    /** O inimigo age, mas volta atras se terminar na mesma casa de outro inimigo vivo. */
    private void agirSemSobrepor(Inimigo inimigo) {
        Posicao anterior = inimigo.getPosicao();

        inimigo.agir(this.tabuleiro, this.jogador);

        for (Inimigo outro : inimigos) {
            if (outro != inimigo && !outro.isDestruido() && mesmaPosicao(outro.getPosicao(), inimigo.getPosicao())) {
                inimigo.setPosicao(anterior);
                return;
            }
        }
    }

    private void adicionarFogo(List<Posicao> celulas) {
        fogo.addAll(celulas);
        fogoAteMs = tempoReal ? System.currentTimeMillis() + DURACAO_FOGO_MS : Long.MAX_VALUE;
    }

    private void explodirBomba(Bomba bomba, Celula celula) {
        Explosao explosao = bomba.explodir(this.tabuleiro);

        celula.removerBomba();
        bomba.getDono().liberarBomba();
        registrar("Uma bomba explodiu!");
        adicionarFogo(explosao.getCelulasAtingidas());
        aplicarDanoExplosao(explosao);
    }

    private void iniciarThread(ThreadJogo thread) {
        threads.add(thread);
        thread.start();
    }

    private void iniciarThreads() {
        if (!tempoReal) {
            return;
        }

        pararThreads();

        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido()) {
                iniciarThread(new ThreadInimigo(this, inimigo));
            }
        }

        for (Bomba bomba : bombas) {
            iniciarThread(new ThreadBomba(this, bomba));
        }
    }

    private void notificar() {
        if (ouvinte != null) {
            ouvinte.run();
        }
    }

    private void pararThreads() {
        for (ThreadJogo thread : threads) {
            thread.parar();
        }

        threads.clear();
    }

    private void registrar(String mensagem) {
        mensagens.add(mensagem);

        if (mensagens.size() > MAX_MENSAGENS) {
            mensagens.remove(0);
        }
    }

    private void removerBomba(Bomba bomba) {
        List<Bomba> restantes = new ArrayList<>(Arrays.asList(bombas));

        restantes.remove(bomba);
        this.bombas = restantes.toArray(new Bomba[0]);
    }

    private void limparTurno() {
        if (!tempoReal) {
            fogo.clear();
            mensagens.clear();
        }
    }

    public synchronized void esperar() {
        limparTurno();
        avancarTurno();
    }

    private void montarFase() {
        pararThreads();
        GeradorMapa gerador = new GeradorMapa(this.semente);

        try {
            this.tabuleiro = gerador.carregarArquivo(dificuldade.getArquivoMapa());
            gerador.espalharCaixotes(this.tabuleiro, dificuldade);
            gerador.espalharItens(this.tabuleiro);
        } catch (ArquivoException e) {
            this.tabuleiro = gerador.gerar(TAMANHO_PADRAO, dificuldade);
        }

        this.inimigos = gerador.espalharInimigos(this.tabuleiro, dificuldade).toArray(new Inimigo[0]);
        this.bombas = new Bomba[0];
        this.bombaPlantadaNoTurno = null;
        this.reinicioPendente = false;
        this.turno = 0;
        limparTurno();
    }

    private void comecar() {
        montarFase();

        this.jogador = new Jogador(new Posicao(0, 0), nomeJogador);
        this.dicasRestantes = 3;
        this.estado = EstadoJogo.EM_ANDAMENTO;
        this.tempoAnteriorMs = 0;
        this.inicioMs = System.currentTimeMillis();
        this.pausado = false;
        iniciarThreads();
    }

    public synchronized void iniciar() {
        this.semente = new Random().nextLong();
        comecar();
    }

    public synchronized void moverInimigos() {
        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido()) {
                agirSemSobrepor(inimigo);
            }
        }
    }

    public synchronized void moverJogador(Direcao dir) throws MovimentoInvalidoException {
        Posicao atual = jogador.getPosicao();
        Posicao destino = new Posicao(atual.getColuna() + dir.getdColuna(), atual.getLinha() + dir.getdLinha());
        Celula celulaDestino = this.tabuleiro.getCelula(destino);

        if (celulaDestino != null && celulaDestino.getBloco() instanceof BombaArmadilha) {
            limparTurno();
            detonarArmadilha(celulaDestino, (BombaArmadilha) celulaDestino.getBloco());

            if (tempoReal) {
                verificarFimJogo();
            }

            return;
        }

        jogador.mover(dir, this.tabuleiro);
        limparTurno();
        coletarItemNaPosicao(jogador.getPosicao());

        if (tempoReal) {
            verificarColisoes();
            verificarFimJogo();
        }
    }

    /** Dica: informa se ha power-up escondido a ate 2 casas da posicao indicada. */
    public synchronized String pedirDica(Posicao centro) throws LimiteDicaException {
        if (dicasRestantes <= 0) {
            throw new LimiteDicaException();
        }

        if (!tabuleiro.posicaoValida(centro)) {
            return "Posicao fora do tabuleiro. A dica nao foi gasta.";
        }

        dicasRestantes--;

        boolean achou = false;

        for (int linha = centro.getLinha() - 2; linha <= centro.getLinha() + 2; linha++) {
            for (int coluna = centro.getColuna() - 2; coluna <= centro.getColuna() + 2; coluna++) {
                Celula celula = tabuleiro.getCelula(new Posicao(coluna, linha));

                if (celula != null && celula.getBloco() instanceof BlocoDestrutivo
                        && ((BlocoDestrutivo) celula.getBloco()).getItemOculto() instanceof PowerUp) {
                    achou = true;
                }
            }
        }

        String local = (char) ('A' + centro.getLinha()) + "" + centro.getColuna();

        return achou
                ? "Ha um power-up escondido perto de " + local + "."
                : "Nao ha power-up escondido perto de " + local + ".";
    }

    public synchronized void plantarBomba() {
        Celula celula = this.tabuleiro.getCelula(jogador.getPosicao());

        if (celula.getBomba() != null) {
            registrar("Ja existe uma bomba aqui.");
            return;
        }

        try {
            jogador.plantarBomba();
        } catch (LimiteBombaException e) {
            registrar("Limite de bombas atingido!");
            return;
        }

        Bomba bomba = new Bomba(jogador.getPosicao(), jogador, this, jogador.getRaioExplosao(), TEMPO_BOMBA, TEMPO_BOMBA);
        celula.setBomba(bomba);

        Bomba[] novas = Arrays.copyOf(bombas, bombas.length + 1);
        novas[bombas.length] = bomba;
        this.bombas = novas;
        this.bombaPlantadaNoTurno = bomba;
        registrar("Bomba plantada! Ela explode em " + TEMPO_BOMBA + (tempoReal ? " segundos." : " turnos."));

        if (tempoReal) {
            iniciarThread(new ThreadBomba(this, bomba));
        }
    }

    public synchronized void processarTurno(char cmd) throws MovimentoInvalidoException {
        Direcao dir = direcaoDe(cmd);

        if (dir != null) {
            moverJogador(dir);
        } else {
            limparTurno();

            if (cmd == 'B') {
                plantarBomba();
            }
        }

        avancarTurno();
    }

    // ---------- modo tempo real (threads) ----------

    public synchronized void iniciarTempoReal() {
        this.tempoReal = true;
        iniciarThreads();
    }

    public synchronized void encerrar() {
        pararThreads();
    }

    public synchronized boolean isTempoReal() {
        return tempoReal;
    }

    public synchronized boolean isPausado() {
        return pausado;
    }

    public synchronized void pausar() {
        if (!pausado) {
            pausado = true;
            pausadoDesdeMs = System.currentTimeMillis();
        }
    }

    public synchronized void continuar() {
        if (pausado) {
            inicioMs += System.currentTimeMillis() - pausadoDesdeMs;
            pausado = false;
        }
    }

    public synchronized void setOuvinte(Runnable ouvinte) {
        this.ouvinte = ouvinte;
    }

    public synchronized List<Posicao> getFogo() {
        if (tempoReal && System.currentTimeMillis() > fogoAteMs) {
            fogo.clear();
        }

        return new ArrayList<>(fogo);
    }

    /** Chamado pela thread de um inimigo; devolve false quando ela deve terminar. */
    public synchronized boolean agirInimigo(Inimigo inimigo) {
        if (estado != EstadoJogo.EM_ANDAMENTO || inimigo.isDestruido() || !Arrays.asList(inimigos).contains(inimigo)) {
            return false;
        }

        if (pausado || reinicioPendente) {
            return true;
        }

        agirSemSobrepor(inimigo);
        verificarColisoes();
        verificarFimJogo();
        notificar();

        return estado == EstadoJogo.EM_ANDAMENTO && !inimigo.isDestruido();
    }

    /** Chamado pela thread de uma bomba a cada segundo; devolve false quando ela deve terminar. */
    public synchronized boolean tickBomba(Bomba bomba) {
        if (estado != EstadoJogo.EM_ANDAMENTO || !Arrays.asList(bombas).contains(bomba)) {
            return false;
        }

        if (pausado || reinicioPendente) {
            return true;
        }

        Celula celula = this.tabuleiro.getCelula(bomba.getPosicao());

        if (celula == null || celula.getBomba() != bomba) {
            removerBomba(bomba);
            bomba.getDono().liberarBomba();
            notificar();
            return false;
        }

        bomba.tick();

        if (bomba.getTempoRestante() <= 0) {
            removerBomba(bomba);
            explodirBomba(bomba, celula);
            verificarFimJogo();
            notificar();
            return false;
        }

        notificar();
        return true;
    }

    public synchronized void reiniciarFase() {
        montarFase();

        this.jogador.setPosicao(new Posicao(0, 0));
        this.jogador.zerarBombasAtivas();
        this.estado = EstadoJogo.EM_ANDAMENTO;
        registrar("Fase reiniciada.");
        iniciarThreads();
    }

    public synchronized void reiniciarJogo() {
        comecar();
    }

    public synchronized void verificarColisoes() {
        if (jogador.isDestruido()) {
            return;
        }

        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido() && mesmaPosicao(inimigo.getPosicao(), jogador.getPosicao())) {
                jogadorAtingido("Um inimigo te pegou!");
                return;
            }
        }
    }

    public synchronized boolean todosInimigosDerrotados() {
        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido()) {
                return false;
            }
        }
        return true;
    }

    public synchronized void vencer() {
        this.estado = EstadoJogo.VITORIA;
    }

    public synchronized boolean verificarFimJogo() {
        if (jogador.isDestruido()) {
            this.estado = EstadoJogo.DERROTA;
            return true;
        }

        return this.estado == EstadoJogo.VITORIA;
    }
}
