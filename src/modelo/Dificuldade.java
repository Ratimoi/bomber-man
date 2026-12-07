package modelo;

public enum Dificuldade {
    FACIL("data/mapas/facil.txt", 5, 0.30),
    MEDIO("data/mapas/medio.txt", 10, 0.40),
    DIFICIL("data/mapas/dificil.txt", 15, 0.50);

    private final String arquivoMapa;
    private final int quantidadeInimigos;
    private final double densidadeCaixotes;

    Dificuldade(String arquivoMapa, int quantidadeInimigos, double densidadeCaixotes) {
        this.arquivoMapa = arquivoMapa;
        this.quantidadeInimigos = quantidadeInimigos;
        this.densidadeCaixotes = densidadeCaixotes;
    }

    public String getArquivoMapa() {
        return arquivoMapa;
    }

    public double getDensidadeCaixotes() {
        return densidadeCaixotes;
    }

    public boolean temSabotador() {
        return this != FACIL;
    }

    public int getQuantidadeInimigos() {
        return quantidadeInimigos;
    }
}
