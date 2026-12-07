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
import modelo.personagens.Jogador;
import modelo.threads.ThreadBomba;
import modelo.threads.ThreadInimigo;
import modelo.threads.GerenciadorThreads;
import persistencia.GeradorMapa;

public class Jogo {
    private static final int TAMANHO_PADRAO = 11;
    private static final int TEMPO_BOMBA = 5;

    private Bomba bombaPlantadaNoTurno;
    private Bomba[] bombas;
    private Dica dica = new Dica(0);
    private Dificuldade dificuldade;
    private EstadoJogo estado;
    private final Fogo fogo = new Fogo();
    private Inimigo[] inimigos;
    private Jogador jogador;
    private final Mensagens mensagens = new Mensagens();
    private boolean modoDebug;
    private Runnable ouvinte;
    private final Relogio relogio = new Relogio();
    private String nomeJogador;
    private boolean reinicioPendente;
    private long semente;
    private Tabuleiro tabuleiro;
    private boolean tempoReal;
    private final GerenciadorThreads threads = new GerenciadorThreads();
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
        return dica.getRestantes();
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
        return mensagens.getUltimas();
    }

    public synchronized long getSemente() {
        return semente;
    }

    public synchronized Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    public synchronized long getTempoSegundos() {
        return relogio.getSegundos();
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
        this.dica = new Dica(dicasRestantes);
        this.modoDebug = modoDebug;
        this.semente = semente;
        this.estado = EstadoJogo.EM_ANDAMENTO;
        this.reinicioPendente = false;
        this.bombaPlantadaNoTurno = null;
        limparTurno();
        relogio.reiniciar(tempoSegundos);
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

            registrar(item.getMensagemColeta());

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
        fogo.adicionar(celulas, tempoReal);
    }

    private void explodirBomba(Bomba bomba, Celula celula) {
        Explosao explosao = bomba.explodir(this.tabuleiro);

        celula.removerBomba();
        bomba.getDono().liberarBomba();
        registrar("Uma bomba explodiu!");
        adicionarFogo(explosao.getCelulasAtingidas());
        aplicarDanoExplosao(explosao);
    }

    private void iniciarThreads() {
        if (!tempoReal) {
            return;
        }

        threads.pararTodas();

        for (Inimigo inimigo : inimigos) {
            if (!inimigo.isDestruido()) {
                threads.iniciar(new ThreadInimigo(this, inimigo));
            }
        }

        for (Bomba bomba : bombas) {
            threads.iniciar(new ThreadBomba(this, bomba));
        }
    }

    private void notificar() {
        if (ouvinte != null) {
            ouvinte.run();
        }
    }

    private void registrar(String mensagem) {
        mensagens.registrar(mensagem);
    }

    private void removerBomba(Bomba bomba) {
        List<Bomba> restantes = new ArrayList<>(Arrays.asList(bombas));

        restantes.remove(bomba);
        this.bombas = restantes.toArray(new Bomba[0]);
    }

    private void limparTurno() {
        if (!tempoReal) {
            fogo.limpar();
            mensagens.limpar();
        }
    }

    public synchronized void esperar() {
        limparTurno();
        avancarTurno();
    }

    private void montarFase() {
        threads.pararTodas();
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
        this.dica = new Dica(3);
        this.estado = EstadoJogo.EM_ANDAMENTO;
        relogio.reiniciar(0);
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

    public synchronized String pedirDica(Posicao centro) throws LimiteDicaException {
        return dica.pedir(tabuleiro, centro);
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
            threads.iniciar(new ThreadBomba(this, bomba));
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
        threads.pararTodas();
    }

    public synchronized boolean isTempoReal() {
        return tempoReal;
    }

    public synchronized boolean isPausado() {
        return relogio.isPausado();
    }

    public synchronized void pausar() {
        relogio.pausar();
    }

    public synchronized void continuar() {
        relogio.continuar();
    }

    public synchronized void setOuvinte(Runnable ouvinte) {
        this.ouvinte = ouvinte;
    }

    public synchronized List<Posicao> getFogo() {
        return fogo.getCelulas(tempoReal);
    }

    /** Chamado pela thread de um inimigo; devolve false quando ela deve terminar. */
    public synchronized boolean agirInimigo(Inimigo inimigo) {
        if (estado != EstadoJogo.EM_ANDAMENTO || inimigo.isDestruido() || !Arrays.asList(inimigos).contains(inimigo)) {
            return false;
        }

        if (relogio.isPausado() || reinicioPendente) {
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

        if (relogio.isPausado() || reinicioPendente) {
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
