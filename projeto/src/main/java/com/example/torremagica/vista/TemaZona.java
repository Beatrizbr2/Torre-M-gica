package com.example.torremagica.vista;

// Referência à enumeração de zonas do modelo para mapear o respetivo tema visual
import com.example.torremagica.modelo.ZonaTorre;

/**
 * Define as paletas cromáticas e atmosferas visuais associadas a cada
 * {@link ZonaTorre} na camada de vista da Torre Mágica, abrangendo o céu, o
 * corpo da torre, as estruturas de pedra, o cenário exterior, a lua e a
 * visibilidade das estrelas.
 */
public enum TemaZona {

    /** Ambiente noturno roxo com estrelas e pedra sombria. */
    MASMORRAS("#0b0716", "#2a2050", new String[]{"#2c2449", "#5b5086", "#4a4072", "#262040"},
            "#2a2142", "#4a3f70", "#7d72a8", "#8d84ad", "#a99fcc", "#241b45", "#1f3524", "#2e5a34",
            "#f5f0dc", true),
    /** Tons quentes de madeira, dourado e céu mágico noturno. */
    BIBLIOTECA("#120820", "#3a1f4d", new String[]{"#2b1a14", "#6e4a32", "#5a3c28", "#22140f"},
            "#26170f", "#5a3c28", "#b08355", "#d4a964", "#e9c98d", "#2c1a3c", "#231a2e", "#3d2d52",
            "#fff1c9", true),
    /** Tons azul-ardósia frios para a zona junto ao rio e ponte. */
    PONTE("#06101c", "#1c3550", new String[]{"#1e2838", "#56688a", "#46577a", "#192232"},
            "#1a2433", "#485a78", "#8aa3c8", "#a3bce0", "#c5d6ef", "#16283d", "#1c3a2e", "#2f5e48",
            "#f5f0dc", true),
    /** Paleta gelada em azul-gelo, branco e neve. */
    CRIPTA("#04101a", "#1d4258", new String[]{"#1d3240", "#6f9bb3", "#5a8399", "#182a36"},
            "#1a2c38", "#5a8399", "#b3e5fc", "#d0f0ff", "#e1f5fe", "#2a4d63", "#dceef5", "#ffffff",
            "#e0f7ff", true),
    /** Tons carmesim profundos com reflexos dourados do tesouro do dragão. */
    COVIL("#160406", "#4a0f12", new String[]{"#2a0f12", "#6e2a26", "#5a2020", "#220b0d"},
            "#240a0c", "#5a2020", "#e0a040", "#f4c56a", "#ffd98a", "#2a080a", "#2a1408", "#5a3a10",
            "#ff8a65", true);

    // Cores do cenário, da estrutura da torre, dos elementos gráficos e visibilidade das estrelas.
    private final String ceuTopo;
    private final String ceuBase;
    private final String[] corpo;
    private final String sombra;
    private final String pedra;
    private final String luz;
    private final String moldura;
    private final String numero;
    private final String montanhas;
    private final String chao;
    private final String erva;
    private final String lua;
    private final boolean estrelas;

    /**
     * Inicializa todos os atributos cromáticos e atmosféricos do tema da zona.
     *
     * @param ceuTopo   cor superior do gradiente do céu
     * @param ceuBase   cor inferior do gradiente do céu junto ao horizonte
     * @param corpo     array de 4 cores que compõem o gradiente horizontal do corpo da torre
     * @param sombra    cor aplicada a sombras e varandas
     * @param pedra     cor da pedra no parapeito e alicerce
     * @param luz       cor de realce nos rebordos
     * @param moldura   cor das molduras de janelas e portas
     * @param numero    cor dos rótulos numéricos dos andares
     * @param montanhas cor das montanhas de fundo
     * @param chao      cor base do terreno ou chão
     * @param erva      cor da vegetação, neve ou brasas conforme a zona
     * @param lua       cor da lua ou {@code null} quando não existe lua visível
     * @param estrelas  {@code true} se o céu da zona apresenta estrelas
     */
    TemaZona(String ceuTopo, String ceuBase, String[] corpo, String sombra, String pedra, String luz,
             String moldura, String numero, String montanhas, String chao, String erva, String lua,
             boolean estrelas) {
        this.ceuTopo = ceuTopo;
        this.ceuBase = ceuBase;
        this.corpo = corpo;
        this.sombra = sombra;
        this.pedra = pedra;
        this.luz = luz;
        this.moldura = moldura;
        this.numero = numero;
        this.montanhas = montanhas;
        this.chao = chao;
        this.erva = erva;
        this.lua = lua;
        this.estrelas = estrelas;
    }

    /**
     * Obtém o {@link TemaZona} correspondente à {@link ZonaTorre} indicada,
     * utilizando o nome partilhado entre ambas as enumerações.
     *
     * @param zona zona da torre do modelo
     * @return tema visual correspondente à zona
     */
    public static TemaZona de(ZonaTorre zona) {
        return valueOf(zona.name());
    }

    /**
     * Devolve a cor superior do gradiente do céu.
     *
     * @return cor hexadecimal/CSS do topo do céu
     */
    public String getCeuTopo() {
        return ceuTopo;
    }

    /**
     * Devolve a cor inferior do gradiente do céu junto ao horizonte.
     *
     * @return cor hexadecimal/CSS da base do céu
     */
    public String getCeuBase() {
        return ceuBase;
    }

    /**
     * Devolve uma cópia defensiva das 4 cores do gradiente horizontal do corpo
     * da torre.
     *
     * @return novo array com as cores do corpo da torre
     */
    public String[] getCorpo() {
        return corpo.clone();
    }

    /**
     * Devolve a cor utilizada em sombras e varandas.
     *
     * @return cor hexadecimal/CSS de sombra
     */
    public String getSombra() {
        return sombra;
    }

    /**
     * Devolve a cor da pedra utilizada no parapeito e no alicerce.
     *
     * @return cor hexadecimal/CSS da pedra
     */
    public String getPedra() {
        return pedra;
    }

    /**
     * Devolve a cor de realce luminoso utilizada nos rebordos.
     *
     * @return cor hexadecimal/CSS de luz
     */
    public String getLuz() {
        return luz;
    }

    /**
     * Devolve a cor das molduras de janelas e portas.
     *
     * @return cor hexadecimal/CSS das molduras
     */
    public String getMoldura() {
        return moldura;
    }

    /**
     * Devolve a cor dos rótulos numéricos dos andares.
     *
     * @return cor hexadecimal/CSS da numeração dos andares
     */
    public String getNumero() {
        return numero;
    }

    /**
     * Devolve a cor das montanhas ao fundo.
     *
     * @return cor hexadecimal/CSS das montanhas
     */
    public String getMontanhas() {
        return montanhas;
    }

    /**
     * Devolve a cor base do terreno ou chão.
     *
     * @return cor hexadecimal/CSS do chão
     */
    public String getChao() {
        return chao;
    }

    /**
     * Devolve a cor da vegetação, neve ou brasas associada à zona.
     *
     * @return cor hexadecimal/CSS da vegetação/cobertura do solo
     */
    public String getErva() {
        return erva;
    }

    /**
     * Devolve a cor da lua ou {@code null} quando não existe lua visível no
     * tema.
     *
     * @return cor hexadecimal/CSS da lua, ou {@code null}
     */
    public String getLua() {
        return lua;
    }

    /**
     * Indica se o céu da zona apresenta estrelas.
     *
     * @return {@code true} se houver estrelas visíveis, {@code false} caso contrário
     */
    public boolean temEstrelas() {
        return estrelas;
    }
}