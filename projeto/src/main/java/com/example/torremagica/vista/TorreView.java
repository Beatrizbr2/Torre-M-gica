package com.example.torremagica.vista;

// Classes do modelo para cartas, efeitos, estado da partida, jogadas, zonas, heróis e jogo
import com.example.torremagica.modelo.Baralho;
import com.example.torremagica.modelo.EfeitoEspecial;
import com.example.torremagica.modelo.EstadoPartida;
import com.example.torremagica.modelo.PartidaJogo;
import com.example.torremagica.modelo.ResultadoJogada;
import com.example.torremagica.modelo.ZonaTorre;
import com.example.torremagica.modelo.cartas.Carta;
import com.example.torremagica.modelo.cartas.TipoCarta;
import com.example.torremagica.modelo.herois.TipoHeroi;
// Animações, nós gráficos, layout, cores, formas, texto e duração JavaFX
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Funções auxiliares de formas geométricas
import static com.example.torremagica.vista.Formas.caminho;
import static com.example.torremagica.vista.Formas.circulo;
import static com.example.torremagica.vista.Formas.elipse;
import static com.example.torremagica.vista.Formas.linha;
import static com.example.torremagica.vista.Formas.retangulo;

/**
 * Componente visual JavaFX em {@link Pane} com dimensões fixas de
 * {@value #LARGURA}x{@value #ALTURA} que desenha e anima a torre da partida,
 * adaptando paletas e cenários por {@link ZonaTorre}, atualizando o estado
 * das janelas e gerindo os movimentos do herói, revelação de cartas, animações
 * de resolução e efeitos visuais flutuantes.
 */
public final class TorreView extends Pane {

    /** Largura fixa do painel da torre em píxeis. */
    public static final double LARGURA = 230;
    /** Altura fixa do painel da torre em píxeis. */
    public static final double ALTURA = 520;

    // Coordenadas estruturais da torre, andares, base, chão e muralha.
    private static final double X_TORRE = 40;
    private static final double LARGURA_TORRE = 150;
    private static final double Y_TOPO_ANDARES = 140;
    private static final double Y_BASE = ALTURA - 50;
    private static final double Y_CHAO = ALTURA - 20;
    private static final double Y_MURALHA = Y_TOPO_ANDARES - 16;

    // Cores das janelas conforme o estado de progresso nos andares.
    private static final String COR_JANELA_APAGADA = "#140d26";
    private static final String COR_JANELA_ACESA = "#f4d35e";
    private static final String COR_JANELA_ATUAL = "#ff9f43";

    // Cada zona exibe um bloco de 10 andares com a numeração real da torre.
    private static final int ANDARES_VISIVEIS = ZonaTorre.ANDARES_POR_ZONA;

    // Medidas derivadas, rótulos e elementos sujeitos a mudança de tema por zona.
    private final int totalAndares = ANDARES_VISIVEIS;
    private final double alturaAndar;
    private final Text[] numeros = new Text[ANDARES_VISIVEIS + 1];
    private final Rectangle ceu = new Rectangle(0, 0, LARGURA, ALTURA);
    private final Group estrelas = new Group();
    private final Group lua = new Group();
    private Rectangle chao;
    private SVGPath erva;
    private Rectangle corpo;
    private final List<Shape> sombras = new ArrayList<>();
    private final List<Shape> pedras = new ArrayList<>();
    private final List<Shape> luzes = new ArrayList<>();
    private final List<Shape> molduras = new ArrayList<>();
    private final List<Shape> moldurasTraco = new ArrayList<>();
    // Camadas dedicadas ao cenário da zona, eventos ativos e efeitos visuais temporários.
    private final Group camadaFundo = new Group();
    private final Group camadaParede = new Group();
    private final Group camadaFrente = new Group();
    private CenarioZona cenario;
    private final Text nomeZona;
    private final Group acampamento;
    private final Rectangle cortina;
    private ZonaTorre zona = ZonaTorre.MASMORRAS;
    private final double tamanhoHeroi;
    private final SVGPath[] janelas;
    private final Rectangle destaque;
    private final Group heroi;
    private final Group dragao;
    private final Group princesa;
    private final Group bandeira;
    private final Group camadaEvento = new Group();
    private final Group camadaEfeitos = new Group();
    // Animações contínuas de ambiente no topo da torre e gerador aleatório de partículas.
    private final TranslateTransition dragaoARespirar;
    private final RotateTransition princesaABalancar;
    private final Random random = new Random();

    // Índice local do andar atual (1 a 10), nó do evento em curso e animação em repouso.
    private int andarHeroi = 1;
    private Node evento;
    private Animation eventoParado;

    /**
     * Constrói a estrutura da torre, os cenários por zona, a princesa, o dragão
     * e o herói inicial, inicia as animações contínuas, posiciona o herói no
     * andar 1 e agenda o anúncio inicial da zona.
     *
     * @param tipoHeroi tipo inicial de herói a ilustrar na torre
     */
    public TorreView(TipoHeroi tipoHeroi) {
        this.alturaAndar = (Y_BASE - Y_TOPO_ANDARES) / totalAndares;
        this.tamanhoHeroi = Math.min(48, alturaAndar * 1.2);
        this.janelas = new SVGPath[totalAndares + 1];

        setPrefSize(LARGURA, ALTURA);
        setMinSize(LARGURA, ALTURA);
        setMaxSize(LARGURA, ALTURA);
        setClip(new Rectangle(LARGURA, ALTURA));

        desenharPaisagem();
        desenharBase();
        desenharCorpo();
        desenharAndares();
        getChildren().add(camadaParede);
        desenharParapeito();

        // Posiciona princesa e dragão sobre o parapeito, atrás das ameias.
        princesa = Ilustracoes.princesa(50);
        princesa.setLayoutX(X_TORRE + 4);
        princesa.setLayoutY(Y_MURALHA - 50 * 0.95);
        dragao = Ilustracoes.dragao(96);
        dragao.setLayoutX(X_TORRE + LARGURA_TORRE - 92);
        dragao.setLayoutY(Y_MURALHA - 96 * 0.93);
        getChildren().addAll(princesa, dragao);
        desenharAmeias();

        bandeira = criarBandeira();
        bandeira.setOpacity(0);
        getChildren().add(bandeira);

        // Coloca o acampamento no último andar visível de cada zona.
        acampamento = Ilustracoes.acampamento(alturaAndar * 1.05);
        acampamento.setLayoutX(X_TORRE + 58);
        acampamento.setLayoutY(yAndar(ANDARES_VISIVEIS) + alturaAndar * 0.02);
        getChildren().add(acampamento);

        // Coloca o título da zona no topo para manter visibilidade acima do dragão.
        nomeZona = new Text(X_TORRE - 8, 20, "");
        nomeZona.setFill(Color.web("#f4d35e"));
        nomeZona.setStroke(Color.web("#00000088"));
        nomeZona.setStrokeWidth(0.6);
        nomeZona.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 13));
        getChildren().add(nomeZona);

        destaque = retangulo(X_TORRE, 0, LARGURA_TORRE, alturaAndar, 0, "#f4d35e14");
        destaque.setStroke(Color.web("#f4d35e99"));
        destaque.setStrokeWidth(1.5);
        destaque.setMouseTransparent(true);

        heroi = Ilustracoes.heroi(tipoHeroi, tamanhoHeroi);
        heroi.setLayoutX(X_TORRE + 10);
        heroi.setLayoutY(Y_BASE - tamanhoHeroi * 0.94);

        cortina = retangulo(0, 0, LARGURA, ALTURA, 0, "#0b0716");
        cortina.setOpacity(0);
        cortina.setMouseTransparent(true);
        getChildren().addAll(camadaFrente, destaque, camadaEvento, heroi, camadaEfeitos, cortina);

        // Inicia movimentos contínuos de respiração do dragão e balanço da princesa.
        dragaoARespirar = new TranslateTransition(Duration.millis(1300), dragao);
        dragaoARespirar.setByY(-4);
        dragaoARespirar.setAutoReverse(true);
        dragaoARespirar.setCycleCount(Animation.INDEFINITE);
        dragaoARespirar.play();
        princesaABalancar = new RotateTransition(Duration.millis(1100), princesa);
        princesaABalancar.setFromAngle(-4);
        princesaABalancar.setToAngle(4);
        princesaABalancar.setAutoReverse(true);
        princesaABalancar.setCycleCount(Animation.INDEFINITE);
        princesaABalancar.play();

        aplicarZona(ZonaTorre.MASMORRAS);
        posicionar(1);
        PauseTransition espera = new PauseTransition(Duration.millis(900));
        espera.setOnFinished(e -> textoGrande("Zona " + zona.getNumero() + "!", "#f4d35e", 0));
        espera.play();
    }

    // Desenho da torre

    /**
     * Desenha o céu, o campo estrelado fixo, a lua, o solo, a relva e insere
     * a camada de fundo do cenário da zona.
     */
    private void desenharPaisagem() {
        getChildren().add(ceu);
        Random r = new Random(7);
        for (int i = 0; i < 30; i++) {
            Node estrela = circulo(r.nextDouble() * LARGURA, r.nextDouble() * 300, 0.6 + r.nextDouble() * 1.2, "#ffffff");
            estrela.setOpacity(0.3 + r.nextDouble() * 0.6);
            estrelas.getChildren().add(estrela);
        }
        lua.getChildren().addAll(circulo(28, 40, 13, "#f5f0dc"), circulo(24, 36, 3, "#00000018"),
                circulo(33, 45, 2, "#00000018"));
        chao = retangulo(0, Y_CHAO, LARGURA, ALTURA - Y_CHAO, 0, "#1f3524");
        StringBuilder folhas = new StringBuilder();
        for (int x = 4; x < LARGURA; x += 9) {
            folhas.append("M").append(x).append(" ").append(Y_CHAO + 1).append(" l-2 -6 M").append(x).append(" ")
                    .append(Y_CHAO + 1).append(" l2 -7 ");
        }
        erva = linha(folhas.toString(), "#2e5a34", 1.5);
        getChildren().addAll(estrelas, lua, chao, erva, camadaFundo);
    }

    /**
     * Desenha o alicerce em pedra, a porta arqueada com tábuas e argola e as
     * duas tochas laterais.
     */
    private void desenharBase() {
        double cx = X_TORRE + LARGURA_TORRE / 2;
        getChildren().add(pintar(pedras, retangulo(X_TORRE - 12, Y_BASE, LARGURA_TORRE + 24, Y_CHAO - Y_BASE, 0,
                "#3a3158")));
        StringBuilder blocos = new StringBuilder("M" + (X_TORRE - 12) + " " + (Y_BASE + 15) + " L"
                + (X_TORRE + LARGURA_TORRE + 12) + " " + (Y_BASE + 15));
        for (double x = X_TORRE; x < X_TORRE + LARGURA_TORRE; x += 34) {
            blocos.append(" M").append(x).append(" ").append(Y_BASE).append(" L").append(x).append(" ").append(Y_BASE + 15);
            blocos.append(" M").append(x + 17).append(" ").append(Y_BASE + 15).append(" L").append(x + 17).append(" ").append(Y_CHAO);
        }
        getChildren().add(linha(blocos.toString(), "#00000055", 1.2));

        String arco = "M" + (cx - 15) + " " + Y_CHAO + " L" + (cx - 15) + " " + (Y_CHAO - 20)
                + " A15 15 0 0 1 " + (cx + 15) + " " + (Y_CHAO - 20) + " L" + (cx + 15) + " " + Y_CHAO + " Z";
        getChildren().add(caminho(arco, "#5d4037"));
        getChildren().add(linha("M" + (cx - 5) + " " + (Y_CHAO - 33) + " L" + (cx - 5) + " " + Y_CHAO
                + " M" + (cx + 5) + " " + (Y_CHAO - 33) + " L" + (cx + 5) + " " + Y_CHAO, "#3e2723", 1.5));
        getChildren().add(pintar(moldurasTraco, linha(arco, "#8d84ad", 2)));
        Circle argola = circulo(cx + 9, Y_CHAO - 14, 2.5, "#00000000");
        argola.setStroke(Color.web("#bdbdbd"));
        getChildren().add(argola);

        tocha(cx - 34, Y_BASE + 10);
        tocha(cx + 30, Y_BASE + 10);
    }

    /**
     * Cria uma tocha animada na posição indicada com chama a tremeluzir e halo
     * a pulsar.
     *
     * @param x coordenada X base do suporte da tocha
     * @param y coordenada Y base do suporte da tocha
     */
    private void tocha(double x, double y) {
        getChildren().add(retangulo(x, y, 4, 14, 2, "#5d4037"));
        Node brilho = circulo(x + 2, y - 3, 12, "#ff9f4333");
        Group chama = Ilustracoes.fogo(12);
        chama.setLayoutX(x - 4);
        chama.setLayoutY(y - 11);
        getChildren().addAll(brilho, chama);
        ScaleTransition tremer = new ScaleTransition(Duration.millis(180 + random.nextInt(120)), chama);
        tremer.setFromY(0.85);
        tremer.setToY(1.15);
        tremer.setAutoReverse(true);
        tremer.setCycleCount(Animation.INDEFINITE);
        tremer.play();
        FadeTransition pulsar = new FadeTransition(Duration.millis(400), brilho);
        pulsar.setFromValue(1);
        pulsar.setToValue(0.4);
        pulsar.setAutoReverse(true);
        pulsar.setCycleCount(Animation.INDEFINITE);
        pulsar.play();
    }

    /**
     * Cria o retângulo principal do corpo da torre, cujo gradiente horizontal é
     * aplicado em {@link #aplicarTema(ZonaTorre)}.
     */
    private void desenharCorpo() {
        corpo = new Rectangle(X_TORRE, Y_TOPO_ANDARES, LARGURA_TORRE, Y_BASE - Y_TOPO_ANDARES);
        getChildren().add(corpo);
    }

    /**
     * Desenha os tijolos desencontrados, varandas/divisórias, janelas em arco
     * e etiquetas numéricas para cada andar visível da zona.
     */
    private void desenharAndares() {
        Random r = new Random(3);
        for (int andar = 1; andar <= totalAndares; andar++) {
            double y = yAndar(andar);

            // Constrói linhas e juntas alternadas de tijolos por fiada dentro de cada andar.
            StringBuilder tijolos = new StringBuilder();
            int fiadas = alturaAndar >= 24 ? 2 : 1;
            double alturaFiada = alturaAndar / fiadas;
            for (int f = 0; f < fiadas; f++) {
                double yf = y + f * alturaFiada;
                if (f > 0) {
                    tijolos.append("M").append(X_TORRE).append(" ").append(yf).append(" L")
                            .append(X_TORRE + LARGURA_TORRE).append(" ").append(yf).append(" ");
                }
                double desvio = (andar + f) % 2 == 0 ? 0 : 13;
                for (double x = X_TORRE + 13 + desvio; x < X_TORRE + LARGURA_TORRE - 4; x += 26) {
                    tijolos.append("M").append(x).append(" ").append(yf).append(" L").append(x).append(" ")
                            .append(yf + alturaFiada).append(" ");
                    if (r.nextInt(5) == 0) {
                        getChildren().add(retangulo(x + 1, yf + 1, 24, alturaFiada - 2, 2, "#ffffff0c"));
                    }
                }
            }
            getChildren().add(linha(tijolos.toString(), "#00000040", 1));

            getChildren().add(pintar(sombras, retangulo(X_TORRE - 4, y - 2, LARGURA_TORRE + 8, 4, 2, "#2a2142")));
            getChildren().add(pintar(luzes, retangulo(X_TORRE - 4, y - 2, LARGURA_TORRE + 8, 1.2, 0, "#7d72a8")));

            double l = 16;
            double a = alturaAndar * 0.62;
            double xj = X_TORRE + LARGURA_TORRE - 38;
            double yj = y + alturaAndar * 0.22;
            String forma = "M" + xj + " " + (yj + a) + " L" + xj + " " + (yj + l / 2) + " A" + (l / 2) + " " + (l / 2)
                    + " 0 0 1 " + (xj + l) + " " + (yj + l / 2) + " L" + (xj + l) + " " + (yj + a) + " Z";
            SVGPath janela = caminho(forma, COR_JANELA_APAGADA);
            janelas[andar] = janela;
            getChildren().addAll(janela, pintar(moldurasTraco, linha(forma, "#8d84ad", 1.6)),
                    pintar(molduras, retangulo(xj - 2, yj + a - 1, l + 4, 3, 1, "#8d84ad")));

            Text numero = new Text(X_TORRE + LARGURA_TORRE + 6, y + alturaAndar / 2 + 4, String.valueOf(andar));
            numero.setFill(Color.web("#a99fcc"));
            numero.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 11));
            numeros[andar] = numero;
            getChildren().add(numero);
        }
    }

    /**
     * Desenha as mísulas inferiores e o parapeito superior da torre.
     */
    private void desenharParapeito() {
        for (double x = X_TORRE - 2; x < X_TORRE + LARGURA_TORRE; x += 19) {
            getChildren().add(pintar(sombras, caminho("M" + x + " " + Y_TOPO_ANDARES + " L" + (x + 12) + " " + Y_TOPO_ANDARES
                            + " L" + (x + 9) + " " + (Y_TOPO_ANDARES + 8) + " L" + (x + 3) + " " + (Y_TOPO_ANDARES + 8) + " Z",
                    "#2a2142")));
        }
        getChildren().add(pintar(pedras, retangulo(X_TORRE - 10, Y_MURALHA, LARGURA_TORRE + 20, 16, 0, "#4a3f70")));
        getChildren().add(pintar(luzes, retangulo(X_TORRE - 10, Y_MURALHA, LARGURA_TORRE + 20, 2, 0, "#7d72a8")));
    }

    /**
     * Desenha os merlões das ameias ao longo do topo da muralha.
     */
    private void desenharAmeias() {
        double largura = 16;
        int quantidade = 6;
        double espaco = (LARGURA_TORRE + 20 - largura) / (quantidade - 1);
        for (int i = 0; i < quantidade; i++) {
            double x = X_TORRE - 10 + i * espaco;
            getChildren().addAll(pintar(pedras, retangulo(x, Y_MURALHA - 14, largura, 15, 0, "#4a3f70")),
                    pintar(luzes, retangulo(x, Y_MURALHA - 14, largura, 2, 0, "#7d72a8")));
        }
    }

    /**
     * Cria o mastro e a flâmula dourada para o topo da torre.
     *
     * @return grupo JavaFX com a bandeira
     */
    private Group criarBandeira() {
        double x = X_TORRE + 6;
        return new Group(
                retangulo(x, Y_MURALHA - 75, 2.5, 62, 0, "#d7ccc8"),
                caminho("M" + (x + 2.5) + " " + (Y_MURALHA - 75) + " l26 8 l-26 8 Z", "#f4d35e"));
    }

    /**
     * Regista uma forma geométrica numa lista temática e devolve-a para
     * encadeamento na construção visual.
     *
     * @param lista lista de destino para a forma
     * @param forma forma geométrica a registar
     * @param <T>   tipo concreto da {@link Shape}
     * @return a própria {@code forma} recebida
     */
    private static <T extends Shape> T pintar(List<Shape> lista, T forma) {
        lista.add(forma);
        return forma;
    }

    /**
     * Aplica as cores e definições de {@link TemaZona} às peças da torre e
     * recria o {@link CenarioZona} ativo nas camadas de fundo, parede e frente.
     *
     * @param nova zona da torre cujo tema visual será aplicado
     */
    private void aplicarTema(ZonaTorre nova) {
        TemaZona tema = TemaZona.de(nova);
        ceu.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(tema.getCeuTopo())), new Stop(0.85, Color.web(tema.getCeuBase()))));
        estrelas.setVisible(tema.temEstrelas());
        lua.setVisible(tema.getLua() != null);
        if (tema.getLua() != null) {
            ((Shape) lua.getChildren().get(0)).setFill(Color.web(tema.getLua()));
        }
        chao.setFill(Color.web(tema.getChao()));
        erva.setStroke(Color.web(tema.getErva()));
        String[] c = tema.getCorpo();
        corpo.setFill(new LinearGradient(0, 0, 1, 0, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(c[0])), new Stop(0.35, Color.web(c[1])),
                new Stop(0.65, Color.web(c[2])), new Stop(1, Color.web(c[3]))));
        sombras.forEach(f -> f.setFill(Color.web(tema.getSombra())));
        pedras.forEach(f -> f.setFill(Color.web(tema.getPedra())));
        luzes.forEach(f -> f.setFill(Color.web(tema.getLuz())));
        molduras.forEach(f -> f.setFill(Color.web(tema.getMoldura())));
        moldurasTraco.forEach(f -> f.setStroke(Color.web(tema.getMoldura())));
        for (int i = 1; i <= ANDARES_VISIVEIS; i++) {
            numeros[i].setFill(Color.web(tema.getNumero()));
        }
        nomeZona.setFill(Color.web(tema.getNumero()));

        if (cenario != null) {
            cenario.parar();
        }
        cenario = new CenarioZona(tema, LARGURA, ALTURA, X_TORRE, LARGURA_TORRE, Y_TOPO_ANDARES, Y_BASE, Y_CHAO,
                alturaAndar, ANDARES_VISIVEIS);
        camadaFundo.getChildren().setAll(cenario.getFundo());
        camadaParede.getChildren().setAll(cenario.getParede());
        camadaFrente.getChildren().setAll(cenario.getFrente());
        cenario.iniciar();
    }

    /**
     * Calcula a coordenada Y do topo de um andar local da zona atual.
     *
     * @param andar índice local do andar ({@code 1} = andar inferior da zona)
     * @return coordenada Y em píxeis
     */
    private double yAndar(int andar) {
        return Y_BASE - andar * alturaAndar;
    }

    /**
     * Calcula o deslocamento vertical relativo necessário para colocar o herói
     * no andar local indicado.
     *
     * @param andar índice local do andar ({@code 1} = andar inferior da zona)
     * @return deslocamento vertical em píxeis
     */
    private double deslocamentoHeroi(int andar) {
        return -(andar - 1) * alturaAndar;
    }

    /**
     * Devolve a coordenada X atual do herói incluindo o seu {@code translateX}.
     *
     * @return coordenada X efetiva em píxeis
     */
    private double heroiX() {
        return heroi.getLayoutX() + heroi.getTranslateX();
    }

    /**
     * Devolve a coordenada Y atual do herói incluindo o seu {@code translateY}.
     *
     * @return coordenada Y efetiva em píxeis
     */
    private double heroiY() {
        return heroi.getLayoutY() + heroi.getTranslateY();
    }

    // Posição e movimento do cavaleiro

    // Zonas: só se desenham os 10 andares da zona atual

    /**
     * Atualiza a numeração dos andares, o tema visual, o título da zona e a
     * visibilidade/animação do acampamento, da princesa e do dragão para a
     * {@link ZonaTorre} indicada.
     *
     * @param nova zona da torre a ativar
     */
    private void aplicarZona(ZonaTorre nova) {
        zona = nova;
        boolean ultima = nova.ordinal() == ZonaTorre.values().length - 1;
        for (int i = 1; i <= ANDARES_VISIVEIS; i++) {
            numeros[i].setText(String.valueOf(nova.getPrimeiroAndar() + i - 1));
        }
        aplicarTema(nova);
        nomeZona.setText("Zona " + nova.getNumero() + " · " + nova.getNome());
        acampamento.setVisible(!ultima);
        princesa.setVisible(ultima);
        dragao.setVisible(ultima);
        if (ultima) {
            dragaoARespirar.play();
            princesaABalancar.play();
        } else {
            dragaoARespirar.pause();
            princesaABalancar.pause();
        }
    }

    /**
     * Converte um número de andar global da torre para o índice local da zona
     * atualmente visível.
     *
     * @param andar número global do andar na torre
     * @return índice local correspondente na zona ativa
     */
    private int local(int andar) {
        return andar - zona.getPrimeiroAndar() + 1;
    }

    /**
     * Posiciona imediatamente o herói e o retângulo de destaque no andar global
     * indicado, alterando a zona visual caso necessário e atualizando as
     * janelas.
     *
     * @param andarTorre número global do andar de destino na torre
     */
    public void posicionar(int andarTorre) {
        if (ZonaTorre.doAndar(andarTorre) != zona) {
            aplicarZona(ZonaTorre.doAndar(andarTorre));
        }
        int andar = local(andarTorre);
        andarHeroi = andar;
        heroi.setTranslateY(deslocamentoHeroi(andar));
        destaque.setTranslateY(0);
        destaque.setLayoutY(yAndar(andar));
        atualizarJanelas(andar);
    }

    /**
     * Move o herói para {@code andarTorre} executando transição de zona, subida,
     * descida ou conclusão imediata quando já se encontra no mesmo andar.
     *
     * @param andarTorre número global do andar de destino na torre
     * @param aoTerminar callback opcional executado ao concluir o movimento
     *                   (pode ser {@code null})
     */
    public void irPara(int andarTorre, Runnable aoTerminar) {
        if (ZonaTorre.doAndar(andarTorre) != zona) {
            mudarDeZona(andarTorre, aoTerminar);
        } else if (local(andarTorre) > andarHeroi) {
            subirPara(local(andarTorre), aoTerminar);
        } else if (local(andarTorre) < andarHeroi) {
            descerPara(local(andarTorre), aoTerminar);
        } else {
            executar(aoTerminar);
        }
    }

    /**
     * Escurece a torre com uma cortina, atualiza a zona e o andar para
     * {@code andarTorre}, anuncia a nova zona e revela o herói.
     *
     * @param andarTorre número global do andar de destino na nova zona
     * @param aoTerminar callback opcional executado após revelar o herói
     */
    private void mudarDeZona(int andarTorre, Runnable aoTerminar) {
        boolean sobe = ZonaTorre.doAndar(andarTorre).ordinal() > zona.ordinal();
        TranslateTransition sair = new TranslateTransition(Duration.millis(350), heroi);
        sair.setByY(sobe ? -alturaAndar : alturaAndar);
        FadeTransition escurecer = new FadeTransition(Duration.millis(350), cortina);
        escurecer.setToValue(1);
        ParallelTransition parte1 = new ParallelTransition(sair, escurecer);
        parte1.setOnFinished(e -> {
            posicionar(andarTorre);
            textoGrande("Zona " + zona.getNumero() + "!", "#f4d35e", 0);
            FadeTransition clarear = new FadeTransition(Duration.millis(450), cortina);
            clarear.setToValue(0);
            ParallelTransition parte2 = new ParallelTransition(clarear, saltinho(heroi));
            parte2.setOnFinished(ev -> executar(aoTerminar));
            parte2.play();
        });
        parte1.play();
    }

    /**
     * Anima a queda e desaparecimento do herói, seguida do renascimento em
     * {@code andarTorre} com efeito de brilho e mensagem.
     *
     * @param andarTorre número global do andar onde o herói renasce
     * @param aoTerminar callback opcional executado após o renascimento
     */
    public void renascer(int andarTorre, Runnable aoTerminar) {
        RotateTransition tombar = new RotateTransition(Duration.millis(350), heroi);
        tombar.setToAngle(90);
        FadeTransition sumir = new FadeTransition(Duration.millis(600), heroi);
        sumir.setToValue(0);
        SequentialTransition morrer = new SequentialTransition(tombar, sumir);
        brilhos("#ffffff", 10);
        morrer.setOnFinished(e -> {
            heroi.setRotate(0);
            posicionar(andarTorre);
            textoGrande("Renasceste!", "#86c79a", 0);
            FadeTransition aparecer = new FadeTransition(Duration.millis(700), heroi);
            aparecer.setToValue(1);
            aparecer.setOnFinished(ev -> {
                brilhos("#f4d35e", 10);
                executar(aoTerminar);
            });
            aparecer.play();
        });
        morrer.play();
    }

    /**
     * Substitui a ilustração do herói pelo {@link TipoHeroi} indicado e aplica
     * partículas douradas e um pequeno salto.
     *
     * @param tipo novo tipo de herói a exibir
     */
    public void trocarHeroi(TipoHeroi tipo) {
        Group novo = Ilustracoes.heroi(tipo, tamanhoHeroi);
        heroi.getChildren().setAll(new ArrayList<>(novo.getChildren()));
        brilhos("#f4d35e", 12);
        saltinho(heroi).play();
    }

    /**
     * Anima a subida do herói e do destaque para o andar local indicado e
     * atualiza o estado das janelas.
     *
     * @param andar      índice local do andar de destino
     * @param aoTerminar callback opcional executado ao concluir a subida
     */
    private void subirPara(int andar, Runnable aoTerminar) {
        TranslateTransition subir = new TranslateTransition(Duration.millis(550), heroi);
        subir.setToY(deslocamentoHeroi(andar));
        subir.setInterpolator(Interpolator.EASE_BOTH);
        ParallelTransition animacao = new ParallelTransition(subir, moverDestaque(andar), saltinho(heroi));
        animacao.setOnFinished(e -> {
            andarHeroi = andar;
            atualizarJanelas(andar);
            executar(aoTerminar);
        });
        animacao.play();
    }

    /**
     * Anima um pequeno recuo, queda com rodopio e partículas de poeira ao
     * descer para o andar local indicado.
     *
     * @param andar      índice local do andar de destino
     * @param aoTerminar callback opcional executado ao concluir a descida
     */
    private void descerPara(int andar, Runnable aoTerminar) {
        TranslateTransition empurrao = new TranslateTransition(Duration.millis(150), heroi);
        empurrao.setByY(-8);
        TranslateTransition cair = new TranslateTransition(Duration.millis(450), heroi);
        cair.setToY(deslocamentoHeroi(andar));
        cair.setInterpolator(Interpolator.EASE_IN);
        RotateTransition rodopio = new RotateTransition(Duration.millis(450), heroi);
        rodopio.setFromAngle(0);
        rodopio.setToAngle(360);
        SequentialTransition queda = new SequentialTransition(empurrao,
                new ParallelTransition(cair, rodopio, moverDestaque(andar)));
        queda.setOnFinished(e -> {
            heroi.setRotate(0);
            andarHeroi = andar;
            atualizarJanelas(andar);
            poeira(heroiX() + tamanhoHeroi / 2, heroiY() + tamanhoHeroi * 0.9);
            executar(aoTerminar);
        });
        queda.play();
    }

    /**
     * Cria a transição vertical do retângulo de destaque para o andar local
     * indicado.
     *
     * @param andar índice local do andar de destino
     * @return transição configurada para {@code destaque}
     */
    private TranslateTransition moverDestaque(int andar) {
        TranslateTransition t = new TranslateTransition(Duration.millis(500), destaque);
        t.setToY(yAndar(andar) - destaque.getLayoutY());
        t.setInterpolator(Interpolator.EASE_BOTH);
        return t;
    }

    // Cartas: aparecer (ao tirar) e resolver (depois do dado)

    /**
     * Apresenta no andar atual do herói o elemento visual correspondente à
     * {@link Carta} revelada (ou desencadeia o rugido do dragão e o pedido de
     * socorro da princesa no encontro final).
     *
     * @param carta carta tirada no andar atual
     */
    public void revelarCarta(Carta carta) {
        limparEvento();
        if (ehDragao(carta)) {
            dragaoRuge();
            balao("Salva-me!");
            return;
        }
        double t = tamanhoHeroi;
        double x = X_TORRE + LARGURA_TORRE - t - 42;
        double y = yAndar(andarHeroi) + alturaAndar - t * 0.94;

        switch (carta.getTipo()) {
            case ARMADILHA -> {
                if (carta.getNome().startsWith("Dardos")) {
                    evento = fendasNaParede();
                } else {
                    evento = rachasNoChao();
                }
                FadeTransition piscar = new FadeTransition(Duration.millis(350), evento);
                piscar.setFromValue(1);
                piscar.setToValue(0.3);
                piscar.setAutoReverse(true);
                piscar.setCycleCount(Animation.INDEFINITE);
                eventoParado = piscar;
            }
            default -> {
                Group desenho = Ilustracoes.paraCarta(carta, t);
                desenho.setLayoutX(x);
                desenho.setLayoutY(y);
                evento = desenho;
                TranslateTransition flutuar = new TranslateTransition(Duration.millis(500), desenho);
                flutuar.setByY(-3);
                flutuar.setAutoReverse(true);
                flutuar.setCycleCount(Animation.INDEFINITE);
                eventoParado = flutuar;
            }
        }
        camadaEvento.getChildren().add(evento);
        ScaleTransition aparecer = new ScaleTransition(Duration.millis(260), evento);
        aparecer.setFromX(0);
        aparecer.setFromY(0);
        aparecer.setToX(1);
        aparecer.setToY(1);
        aparecer.setOnFinished(e -> eventoParado.play());
        aparecer.play();
    }

    /**
     * Executa a animação correspondente à resolução de {@code jogada}, exibe
     * valores flutuantes de pontuação/vida e avança o herói conforme o
     * {@code estado} da partida.
     *
     * @param jogada     resultado da jogada efetuada
     * @param estado     estado atual da partida após a jogada
     * @param aoTerminar callback opcional executado quando a sequência termina
     */
    public void resolverJogada(ResultadoJogada jogada, EstadoPartida estado, Runnable aoTerminar) {
        if (eventoParado != null) {
            eventoParado.stop();
        }
        Carta carta = jogada.getCarta();
        boolean sucesso = jogada.getResultadoCarta().isSucesso();

        EfeitoEspecial efeito = jogada.getResultadoCarta().getEfeito();
        Animation acao;
        if (ehDragao(carta)) {
            if (sucesso) {
                acao = golpeNoDragao();
            } else {
                acao = fogoNoCavaleiro();
            }
        } else if (efeito == EfeitoEspecial.FUGA) {
            acao = fuga(jogada.getVariacaoVida() < 0);
        } else {
            TipoCarta tipo = carta.getTipo();
            if (tipo == TipoCarta.MONSTRO) {
                acao = combate(sucesso);
            } else if (tipo == TipoCarta.ARMADILHA && carta.getNome().startsWith("Dardos")) {
                acao = flechas(sucesso);
            } else if (tipo == TipoCarta.ARMADILHA) {
                acao = chaoFalso(sucesso);
            } else if (tipo == TipoCarta.TESOURO) {
                acao = moedas();
            } else if (tipo == TipoCarta.POCAO) {
                acao = beberPocao();
            } else if (tipo == TipoCarta.MAGIA && efeito == EfeitoEspecial.PORTAL) {
                acao = portal();
            } else if (tipo == TipoCarta.MAGIA) {
                acao = fada();
            } else if (tipo == TipoCarta.ENIGMA) {
                acao = esfinge(sucesso);
            } else {
                acao = fogueira(jogada.getVariacaoVida() > 0);
            }
        }
        acao.setOnFinished(e -> {
            textoFlutuante(jogada);
            limparEvento();
            mover(jogada, estado, aoTerminar);
        });
        acao.play();
    }

    /**
     * Encaminha a movimentação ou transição do herói após a resolução da
     * jogada (fim de partida, renascimento, mudança de zona, subida, descida
     * ou tremor no mesmo andar).
     *
     * @param jogada     resultado da jogada resolvida
     * @param estado     estado atual da partida
     * @param aoTerminar callback opcional executado no fim da etapa
     */
    private void mover(ResultadoJogada jogada, EstadoPartida estado, Runnable aoTerminar) {
        if (estado.isTerminada()) {
            executar(aoTerminar);
        } else if (jogada.isRenasceu()) {
            renascer(jogada.getAndarDepois(), aoTerminar);
        } else if (ZonaTorre.doAndar(jogada.getAndarDepois()) != zona) {
            mudarDeZona(jogada.getAndarDepois(), aoTerminar);
        } else if (jogada.subiu()) {
            subirPara(local(jogada.getAndarDepois()), aoTerminar);
        } else if (jogada.desceu()) {
            descerPara(local(jogada.getAndarDepois()), aoTerminar);
        } else {
            tremer(heroi, 4);
            PauseTransition p = new PauseTransition(Duration.millis(400));
            p.setOnFinished(e -> executar(aoTerminar));
            p.play();
        }
    }

    /**
     * Verifica se a carta corresponde ao encontro final contra o Dragão
     * Ancião.
     *
     * @param carta carta a avaliar
     * @return {@code true} se for a carta do Dragão, {@code false} caso
     *         contrário
     */
    private boolean ehDragao(Carta carta) {
        return Baralho.NOME_DRAGAO.equals(carta.getNome());
    }

    /**
     * Interrompe a animação contínua do evento ativo e remove os nós da camada
     * de evento.
     */
    private void limparEvento() {
        if (eventoParado != null) {
            eventoParado.stop();
            eventoParado = null;
        }
        camadaEvento.getChildren().clear();
        evento = null;
    }

    // Animações de cada tipo de carta

    /**
     * Cria a animação de combate contra um monstro, incluindo avanço, golpe e
     * queda em caso de vitória ou contra-ataque e impacto no herói em caso de
     * derrota.
     *
     * @param sucesso {@code true} se o herói venceu o combate, {@code false} se
     *                perdeu
     * @return animação composta do combate
     */
    private Animation combate(boolean sucesso) {
        Node monstro = evento;
        double distancia = monstro.getLayoutX() - heroiX() - tamanhoHeroi * 0.6;

        TranslateTransition avancar = new TranslateTransition(Duration.millis(200), monstro);
        avancar.setByX(-distancia * 0.5);
        avancar.setAutoReverse(true);
        avancar.setCycleCount(2);

        if (sucesso) {
            TranslateTransition investida = new TranslateTransition(Duration.millis(160), heroi);
            investida.setByX(distancia * 0.45);
            investida.setAutoReverse(true);
            investida.setCycleCount(2);
            RotateTransition espadada = new RotateTransition(Duration.millis(160), heroi);
            espadada.setFromAngle(0);
            espadada.setToAngle(20);
            espadada.setAutoReverse(true);
            espadada.setCycleCount(2);
            Animation corte = corte(monstro.getLayoutX(), monstro.getLayoutY() + tamanhoHeroi * 0.3);

            RotateTransition tombar = new RotateTransition(Duration.millis(350), monstro);
            tombar.setToAngle(90);
            FadeTransition desaparecer = new FadeTransition(Duration.millis(400), monstro);
            desaparecer.setToValue(0);
            ParallelTransition morre = new ParallelTransition(tombar, desaparecer);
            morre.setOnFinished(e -> estrelas(monstro.getLayoutX() + tamanhoHeroi / 2,
                    monstro.getLayoutY() + tamanhoHeroi / 2, "#f4d35e"));

            return new SequentialTransition(avancar, new ParallelTransition(investida, espadada, corte),
                    piscar(monstro), morre);
        }
        TranslateTransition ataque = new TranslateTransition(Duration.millis(140), monstro);
        ataque.setByX(-distancia * 0.8);
        ataque.setAutoReverse(true);
        ataque.setCycleCount(2);
        return new SequentialTransition(avancar, ataque,
                new ParallelTransition(piscar(heroi), tremerAnim(heroi, 5)), new PauseTransition(Duration.millis(150)));
    }

    /**
     * Dispara três flechas da parede direita e anima o salto de evasão do herói
     * em caso de sucesso ou o impacto no herói em caso de falha.
     *
     * @param sucesso {@code true} se o herói escapou aos dardos, {@code false}
     *                se foi atingido
     * @return animação paralela das flechas e reação do herói
     */
    private Animation flechas(boolean sucesso) {
        ParallelTransition todas = new ParallelTransition();
        double inicioX = X_TORRE + LARGURA_TORRE - 10;
        double alvoX = sucesso ? X_TORRE - 20 : heroiX() + tamanhoHeroi * 0.55;
        for (int i = 0; i < 3; i++) {
            Group flecha = Ilustracoes.flecha(22);
            flecha.setRotate(180);
            flecha.setLayoutX(inicioX - 22);
            flecha.setLayoutY(heroiY() + tamanhoHeroi * (0.35 + 0.18 * i) - 11);
            camadaEfeitos.getChildren().add(flecha);
            TranslateTransition voar = new TranslateTransition(Duration.millis(sucesso ? 520 : 380), flecha);
            voar.setToX(alvoX - inicioX + 10);
            voar.setInterpolator(Interpolator.LINEAR);
            voar.setDelay(Duration.millis(i * 120));
            FadeTransition apagar = new FadeTransition(Duration.millis(250), flecha);
            apagar.setToValue(0);
            SequentialTransition s = new SequentialTransition(voar,
                    new PauseTransition(Duration.millis(sucesso ? 0 : 250)), apagar);
            s.setOnFinished(e -> camadaEfeitos.getChildren().remove(flecha));
            todas.getChildren().add(s);
        }
        if (sucesso) {
            TranslateTransition saltar = new TranslateTransition(Duration.millis(260), heroi);
            saltar.setByY(-alturaAndar * 0.7);
            saltar.setAutoReverse(true);
            saltar.setCycleCount(2);
            saltar.setDelay(Duration.millis(120));
            todas.getChildren().add(saltar);
        } else {
            SequentialTransition atingido = new SequentialTransition(new PauseTransition(Duration.millis(380)),
                    new ParallelTransition(piscar(heroi), tremerAnim(heroi, 4)));
            todas.getChildren().add(atingido);
        }
        return todas;
    }

    /**
     * Anima o salto sobre o chão falso em caso de sucesso ou a abertura de uma
     * fenda escura com queda de pedras e tremor em caso de falha.
     *
     * @param sucesso {@code true} se o herói evitou a armadilha, {@code false}
     *                se cedeu
     * @return animação da armadilha de chão falso
     */
    private Animation chaoFalso(boolean sucesso) {
        if (sucesso) {
            TranslateTransition saltar = new TranslateTransition(Duration.millis(260), heroi);
            saltar.setByY(-alturaAndar * 0.6);
            saltar.setAutoReverse(true);
            saltar.setCycleCount(2);
            return saltar;
        }
        double yChao = heroiY() + tamanhoHeroi * 0.94;
        Node buraco = elipse(heroiX() + tamanhoHeroi / 2, yChao, tamanhoHeroi * 0.6, 4, "#0a0614");
        camadaEvento.getChildren().add(buraco);
        ScaleTransition abrir = new ScaleTransition(Duration.millis(300), buraco);
        abrir.setFromX(0.1);
        abrir.setToX(1);
        for (int i = 0; i < 4; i++) {
            Node pedra = retangulo(heroiX() + random.nextDouble() * tamanhoHeroi, yChao - 2, 4, 4, 1, "#8a7a6a");
            camadaEfeitos.getChildren().add(pedra);
            TranslateTransition cair = new TranslateTransition(Duration.millis(500), pedra);
            cair.setByY(alturaAndar);
            FadeTransition apagar = new FadeTransition(Duration.millis(500), pedra);
            apagar.setToValue(0);
            ParallelTransition p = new ParallelTransition(cair, apagar);
            p.setOnFinished(e -> camadaEfeitos.getChildren().remove(pedra));
            p.play();
        }
        return new SequentialTransition(abrir, tremerAnim(heroi, 3));
    }

    /**
     * Envia moedas douradas do tesouro até ao herói enquanto esbate a carta de
     * tesouro.
     *
     * @return animação de recolha do tesouro
     */
    private Animation moedas() {
        Node tesouro = evento;
        ParallelTransition todas = new ParallelTransition();
        double origemX = tesouro.getLayoutX() + tamanhoHeroi / 2;
        double origemY = tesouro.getLayoutY() + tamanhoHeroi / 2;
        for (int i = 0; i < 6; i++) {
            Circle moeda = circulo(origemX, origemY, 2.8, "#f4d35e");
            moeda.setStroke(Color.web("#b8860b"));
            camadaEfeitos.getChildren().add(moeda);
            TranslateTransition voar = new TranslateTransition(Duration.millis(420), moeda);
            voar.setToX(heroiX() + tamanhoHeroi / 2 - origemX);
            voar.setToY(heroiY() + tamanhoHeroi * 0.4 - origemY - 6);
            voar.setInterpolator(Interpolator.EASE_IN);
            voar.setDelay(Duration.millis(i * 70));
            voar.setOnFinished(e -> camadaEfeitos.getChildren().remove(moeda));
            todas.getChildren().add(voar);
        }
        FadeTransition apagar = new FadeTransition(Duration.millis(500), tesouro);
        apagar.setToValue(0);
        todas.getChildren().add(apagar);
        return todas;
    }

    /**
     * Aproxima a poção do herói, consome-a e liberta partículas verdes
     * ascendentes de recuperação de vida.
     *
     * @return animação de consumo de poção
     */
    private Animation beberPocao() {
        Node pocao = evento;
        TranslateTransition ir = new TranslateTransition(Duration.millis(400), pocao);
        ir.setToX(heroiX() + tamanhoHeroi * 0.4 - pocao.getLayoutX());
        ir.setToY(-tamanhoHeroi * 0.2);
        ScaleTransition encolher = new ScaleTransition(Duration.millis(300), pocao);
        encolher.setToX(0.2);
        encolher.setToY(0.2);
        FadeTransition apagar = new FadeTransition(Duration.millis(300), pocao);
        apagar.setToValue(0);
        ParallelTransition beber = new ParallelTransition(encolher, apagar);
        beber.setOnFinished(e -> {
            for (int i = 0; i < 8; i++) {
                Node brilho = circulo(heroiX() + random.nextDouble() * tamanhoHeroi,
                        heroiY() + tamanhoHeroi * (0.5 + random.nextDouble() * 0.4), 1.8, "#9cff6b");
                camadaEfeitos.getChildren().add(brilho);
                TranslateTransition subir = new TranslateTransition(Duration.millis(700), brilho);
                subir.setByY(-tamanhoHeroi * 0.8);
                subir.setDelay(Duration.millis(i * 50));
                FadeTransition sumir = new FadeTransition(Duration.millis(700), brilho);
                sumir.setToValue(0);
                sumir.setDelay(Duration.millis(i * 50));
                ParallelTransition p = new ParallelTransition(subir, sumir);
                p.setOnFinished(ev -> camadaEfeitos.getChildren().remove(brilho));
                p.play();
            }
        });
        return new SequentialTransition(ir, beber, new PauseTransition(Duration.millis(450)));
    }

    /**
     * Anima o salto ofensivo do herói e o golpe contra o Dragão.
     *
     * @return animação de ataque bem-sucedido ao dragão
     */
    private Animation golpeNoDragao() {
        TranslateTransition saltar = new TranslateTransition(Duration.millis(220), heroi);
        saltar.setByY(-alturaAndar * 0.9);
        saltar.setAutoReverse(true);
        saltar.setCycleCount(2);
        Animation corte = corte(dragao.getLayoutX() + 15, dragao.getLayoutY() + 40);
        return new SequentialTransition(new ParallelTransition(saltar, corte), piscar(dragao));
    }

    /**
     * Lança uma chama do Dragão em direção ao herói e anima o impacto
     * quando o ataque final falha.
     *
     * @return animação de labareda do dragão sobre o herói
     */
    private Animation fogoNoCavaleiro() {
        Group bola = Ilustracoes.fogo(32);
        bola.setRotate(180);
        double inicioX = dragao.getLayoutX() + 40 - 16;
        double inicioY = dragao.getLayoutY() + 50;
        bola.setLayoutX(inicioX);
        bola.setLayoutY(inicioY);
        bola.setOpacity(0);
        camadaEfeitos.getChildren().add(bola);

        FadeTransition aparecer = new FadeTransition(Duration.millis(120), bola);
        aparecer.setToValue(1);
        TranslateTransition voar = new TranslateTransition(Duration.millis(500), bola);
        voar.setToX(heroiX() + tamanhoHeroi / 2 - 16 - inicioX);
        voar.setToY(heroiY() - inicioY);
        voar.setInterpolator(Interpolator.EASE_IN);
        FadeTransition apagar = new FadeTransition(Duration.millis(150), bola);
        apagar.setToValue(0);
        apagar.setOnFinished(e -> camadaEfeitos.getChildren().remove(bola));
        return new SequentialTransition(aparecer, voar, apagar,
                new ParallelTransition(piscar(heroi), tremerAnim(heroi, 5)));
    }

    /**
     * Anima a corrida de fuga do herói. Desde que fugir deixou de tirar vida,
     * o herói foge sempre sem ser apanhado.
     *
     * @param apanhado {@code true} se o herói perdeu vida ao fugir; com as regras
     *                 atuais é sempre {@code false}
     * @return animação da fuga
     */
    private Animation fuga(boolean apanhado) {
        Node monstro = evento;
        ScaleTransition virar = new ScaleTransition(Duration.millis(120), heroi);
        virar.setToX(-1);
        TranslateTransition correr = new TranslateTransition(Duration.millis(380), heroi);
        correr.setByX(-14);
        TranslateTransition passos = new TranslateTransition(Duration.millis(95), heroi);
        passos.setByY(-4);
        passos.setAutoReverse(true);
        passos.setCycleCount(4);
        SequentialTransition s = new SequentialTransition(virar, new ParallelTransition(correr, passos));
        if (apanhado && monstro != null) {
            TranslateTransition ataque = new TranslateTransition(Duration.millis(160), monstro);
            ataque.setByX(-(monstro.getLayoutX() - heroiX()) * 0.7);
            ataque.setAutoReverse(true);
            ataque.setCycleCount(2);
            s.getChildren().add(new ParallelTransition(ataque, piscar(heroi)));
        }
        ScaleTransition desvirar = new ScaleTransition(Duration.millis(120), heroi);
        desvirar.setToX(1);
        TranslateTransition voltar = new TranslateTransition(Duration.millis(120), heroi);
        voltar.setByX(14);
        s.getChildren().add(new ParallelTransition(desvirar, voltar));
        return s;
    }

    /**
     * Anima a passagem da fada junto ao herói, libertando brilhos mágicos e
     * esbatendo a carta.
     *
     * @return animação da bênção da fada
     */
    private Animation fada() {
        Node fada = evento;
        TranslateTransition ir = new TranslateTransition(Duration.millis(400), fada);
        ir.setToX(heroiX() - fada.getLayoutX());
        ir.setToY(-alturaAndar * 0.6);
        TranslateTransition voltar = new TranslateTransition(Duration.millis(400), fada);
        voltar.setToX(heroiX() + tamanhoHeroi - fada.getLayoutX());
        voltar.setToY(-alturaAndar * 0.2);
        voltar.setOnFinished(e -> brilhos("#fff59d", 12));
        FadeTransition sumir = new FadeTransition(Duration.millis(350), fada);
        sumir.setToValue(0);
        return new SequentialTransition(ir, voltar, sumir, new PauseTransition(Duration.millis(300)));
    }

    /**
     * Faz girar o portal mágico enquanto encolhe, roda e restaura a escala do
     * herói.
     *
     * @return animação do portal mágico
     */
    private Animation portal() {
        Node portal = evento;
        RotateTransition girar = new RotateTransition(Duration.millis(900), portal);
        girar.setByAngle(720);
        ScaleTransition encolher = new ScaleTransition(Duration.millis(450), heroi);
        encolher.setToX(0.1);
        encolher.setToY(0.1);
        RotateTransition rodar = new RotateTransition(Duration.millis(450), heroi);
        rodar.setByAngle(360);
        ScaleTransition crescer = new ScaleTransition(Duration.millis(300), heroi);
        crescer.setToX(1);
        crescer.setToY(1);
        SequentialTransition heroiNoPortal = new SequentialTransition(new ParallelTransition(encolher, rodar), crescer);
        heroiNoPortal.setOnFinished(e -> heroi.setRotate(0));
        return new ParallelTransition(girar, heroiNoPortal);
    }

    /**
     * Celebra o acerto na aposta da esfinge com estrelas ou anima o ataque da
     * esfinge em caso de erro.
     *
     * @param sucesso {@code true} se o jogador acertou a aposta, {@code false}
     *                se falhou
     * @return animação da carta de enigma da esfinge
     */
    private Animation esfinge(boolean sucesso) {
        Node esfinge = evento;
        if (sucesso) {
            ScaleTransition brilhar = new ScaleTransition(Duration.millis(220), esfinge);
            brilhar.setToX(1.2);
            brilhar.setToY(1.2);
            brilhar.setAutoReverse(true);
            brilhar.setCycleCount(2);
            brilhar.setOnFinished(e -> estrelas(esfinge.getLayoutX() + tamanhoHeroi / 2,
                    esfinge.getLayoutY() + tamanhoHeroi / 3, "#64ffda"));
            return new SequentialTransition(brilhar, new PauseTransition(Duration.millis(300)));
        }
        TranslateTransition ataque = new TranslateTransition(Duration.millis(150), esfinge);
        ataque.setByX(-(esfinge.getLayoutX() - heroiX()) * 0.6);
        ataque.setAutoReverse(true);
        ataque.setCycleCount(2);
        return new SequentialTransition(ataque, new ParallelTransition(piscar(heroi), tremerAnim(heroi, 4)));
    }

    /**
     * Amplia as chamas da fogueira e anima a recuperação de vida (descansar)
     * ou o treino do herói.
     *
     * @param descansou {@code true} se o jogador escolheu descansar e recuperar
     *                  vida, {@code false} se escolheu treinar
     * @return animação da fogueira
     */
    private Animation fogueira(boolean descansou) {
        Node fogo = evento;
        ScaleTransition chamas = new ScaleTransition(Duration.millis(250), fogo);
        chamas.setToX(1.15);
        chamas.setToY(1.25);
        chamas.setAutoReverse(true);
        chamas.setCycleCount(4);
        if (descansou) {
            chamas.setOnFinished(e -> brilhos("#9cff6b", 10));
            return new SequentialTransition(chamas, new PauseTransition(Duration.millis(400)));
        }
        RotateTransition treino = new RotateTransition(Duration.millis(150), heroi);
        treino.setFromAngle(-15);
        treino.setToAngle(20);
        treino.setAutoReverse(true);
        treino.setCycleCount(6);
        treino.setOnFinished(e -> heroi.setRotate(0));
        return new ParallelTransition(chamas, treino);
    }

    // Fim da partida na torre

    /**
     * Agita o dragão e liberta uma labareda ascendente junto ao topo da torre.
     */
    private void dragaoRuge() {
        RotateTransition abanar = new RotateTransition(Duration.millis(80), dragao);
        abanar.setFromAngle(-6);
        abanar.setToAngle(6);
        abanar.setAutoReverse(true);
        abanar.setCycleCount(8);
        abanar.setOnFinished(e -> dragao.setRotate(0));
        abanar.play();

        Group chama = Ilustracoes.fogo(22);
        chama.setLayoutX(dragao.getLayoutX() + 40 - 11);
        chama.setLayoutY(dragao.getLayoutY() - 6);
        camadaEfeitos.getChildren().add(chama);
        TranslateTransition subir = new TranslateTransition(Duration.millis(700), chama);
        subir.setByY(-30);
        FadeTransition sumir = new FadeTransition(Duration.millis(700), chama);
        sumir.setToValue(0);
        ParallelTransition p = new ParallelTransition(subir, sumir);
        p.setOnFinished(e -> camadaEfeitos.getChildren().remove(chama));
        p.play();
    }

    // Pequenos efeitos

    /**
     * Exibe um texto flutuante junto ao herói com os pontos ganhos, a
     * variação de vida e um aviso caso o herói tenha ativado escudo mágico.
     *
     * @param jogada resultado da jogada cujos valores e efeitos são apresentados
     */
    private void textoFlutuante(ResultadoJogada jogada) {
        if (jogada.isProtegidoPeloHeroi()) {
            textoGrande("Escudo mágico!", "#7df9ff", 0);
        }
        StringBuilder s = new StringBuilder();
        String cor = "#f4d35e";
        int vida = jogada.getVariacaoVida();
        if (jogada.getPontosGanhos() > 0) {
            s.append("+").append(jogada.getPontosGanhos());
        }
        if (vida != 0 && s.length() > 0) {
            s.append("  ");
        }
        if (vida < 0) {
            s.append(vida).append(" ♥");
            cor = "#ff6b6b";
        } else if (vida > 0) {
            s.append("+").append(vida).append(" ♥");
            cor = "#9cff6b";
        }
        if (s.length() == 0) {
            return;
        }
        Text texto = new Text(s.toString());
        texto.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 13));
        texto.setFill(Color.web(cor));
        texto.setStroke(Color.web("#1d1633"));
        texto.setStrokeWidth(0.6);
        texto.setX(heroiX() + tamanhoHeroi / 2 - 14);
        texto.setY(heroiY());
        camadaEfeitos.getChildren().add(texto);
        TranslateTransition subir = new TranslateTransition(Duration.millis(1100), texto);
        subir.setByY(-28);
        FadeTransition sumir = new FadeTransition(Duration.millis(1100), texto);
        sumir.setFromValue(1);
        sumir.setToValue(0);
        ParallelTransition p = new ParallelTransition(subir, sumir);
        p.setOnFinished(e -> camadaEfeitos.getChildren().remove(texto));
        p.play();
    }

    /**
     * Apresenta uma mensagem destacada que cresce, sobe e se esbate sobre a
     * torre.
     *
     * @param frase        texto a apresentar
     * @param cor          cor do preenchimento em formato hexadecimal/CSS
     * @param deslocamento deslocamento vertical adicional acima da posição do herói
     */
    private void textoGrande(String frase, String cor, double deslocamento) {
        Text texto = new Text(frase);
        texto.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 18));
        texto.setFill(Color.web(cor));
        texto.setStroke(Color.web("#1d1633"));
        texto.setStrokeWidth(1);
        texto.setX(X_TORRE + LARGURA_TORRE / 2 - texto.getLayoutBounds().getWidth() / 2);
        texto.setY(heroiY() - 8 - deslocamento);
        camadaEfeitos.getChildren().add(texto);
        ScaleTransition crescer = new ScaleTransition(Duration.millis(250), texto);
        crescer.setFromX(0.3);
        crescer.setFromY(0.3);
        crescer.setToX(1);
        crescer.setToY(1);
        TranslateTransition subir = new TranslateTransition(Duration.millis(1300), texto);
        subir.setByY(-30);
        FadeTransition sumir = new FadeTransition(Duration.millis(500), texto);
        sumir.setToValue(0);
        sumir.setDelay(Duration.millis(800));
        ParallelTransition p = new ParallelTransition(crescer, subir, sumir);
        p.setOnFinished(e -> camadaEfeitos.getChildren().remove(texto));
        p.play();
    }

    /**
     * Gera partículas circulares coloridas que sobem em torno do herói.
     *
     * @param cor        cor das partículas em formato hexadecimal/CSS
     * @param quantidade número de partículas a criar
     */
    private void brilhos(String cor, int quantidade) {
        for (int i = 0; i < quantidade; i++) {
            Node brilho = circulo(heroiX() + random.nextDouble() * tamanhoHeroi,
                    heroiY() + tamanhoHeroi * (0.4 + random.nextDouble() * 0.5), 1.8, cor);
            camadaEfeitos.getChildren().add(brilho);
            TranslateTransition subir = new TranslateTransition(Duration.millis(700), brilho);
            subir.setByY(-tamanhoHeroi * 0.8);
            subir.setDelay(Duration.millis(i * 45));
            FadeTransition sumir = new FadeTransition(Duration.millis(700), brilho);
            sumir.setToValue(0);
            sumir.setDelay(Duration.millis(i * 45));
            ParallelTransition p = new ParallelTransition(subir, sumir);
            p.setOnFinished(e -> camadaEfeitos.getChildren().remove(brilho));
            p.play();
        }
    }

    /**
     * Mostra temporariamente um balão de fala junto à princesa no topo da torre.
     *
     * @param frase mensagem exibida dentro do balão
     */
    private void balao(String frase) {
        Text texto = new Text(frase);
        texto.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.BOLD, 11));
        texto.setFill(Color.web("#1d1633"));
        double largura = texto.getLayoutBounds().getWidth() + 14;
        Rectangle fundo = retangulo(0, 0, largura, 20, 12, "#ffffff");
        Node ponta = caminho("M10 19 L16 19 L8 27 Z", "#ffffff");
        texto.setX(7);
        texto.setY(14);
        Group balao = new Group(fundo, ponta, texto);
        balao.setLayoutX(X_TORRE + 18);
        balao.setLayoutY(princesa.getLayoutY() - 30);
        balao.setOpacity(0);
        camadaEfeitos.getChildren().add(balao);
        FadeTransition aparecer = new FadeTransition(Duration.millis(250), balao);
        aparecer.setToValue(1);
        FadeTransition sumir = new FadeTransition(Duration.millis(400), balao);
        sumir.setToValue(0);
        SequentialTransition s = new SequentialTransition(aparecer, new PauseTransition(Duration.millis(1600)), sumir);
        s.setOnFinished(e -> camadaEfeitos.getChildren().remove(balao));
        s.play();
    }

    /**
     * Lança um pequeno coração animado a partir da posição indicada após um
     * atraso configurável.
     *
     * @param x       coordenada X inicial do coração
     * @param y       coordenada Y inicial do coração
     * @param atraso  atraso inicial em milissegundos antes de iniciar a animação
     */
    private void coracao(double x, double y, double atraso) {
        Group c = Ilustracoes.coracao(12);
        c.setLayoutX(x);
        c.setLayoutY(y);
        c.setOpacity(0);
        camadaEfeitos.getChildren().add(c);
        TranslateTransition subir = new TranslateTransition(Duration.millis(1400), c);
        subir.setByY(-50);
        subir.setByX(random.nextDouble() * 20 - 10);
        FadeTransition aparecer = new FadeTransition(Duration.millis(300), c);
        aparecer.setToValue(1);
        FadeTransition sumir = new FadeTransition(Duration.millis(600), c);
        sumir.setToValue(0);
        sumir.setDelay(Duration.millis(800));
        ParallelTransition p = new ParallelTransition(subir, new SequentialTransition(aparecer, sumir));
        p.setDelay(Duration.millis(atraso));
        p.setOnFinished(e -> camadaEfeitos.getChildren().remove(c));
        p.play();
    }

    /**
     * Cria os indicadores visuais de fendas na parede direita para armadilhas
     * de dardos.
     *
     * @return grupo JavaFX com as fendas
     */
    private Group fendasNaParede() {
        Group fendas = new Group();
        double x = X_TORRE + LARGURA_TORRE - 7;
        for (int i = 0; i < 3; i++) {
            double y = heroiY() + tamanhoHeroi * (0.35 + 0.18 * i) - 1.5;
            fendas.getChildren().addAll(retangulo(x, y, 6, 3, 1, "#0a0614"), retangulo(x + 1, y + 0.5, 4, 2, 1, "#ff3b3b"));
        }
        return fendas;
    }

    /**
     * Cria uma linha quebrada junto aos pés do herói para representar uma
     * armadilha de chão falso.
     *
     * @return nó gráfico da fenda no chão
     */
    private Node rachasNoChao() {
        double y = heroiY() + tamanhoHeroi * 0.94 - 1;
        double x = heroiX() + 2;
        double l = tamanhoHeroi - 4;
        return linha("M" + x + " " + y + " l" + l * 0.2 + " -2 l" + l * 0.15 + " 3 l" + l * 0.2 + " -3 l"
                + l * 0.2 + " 3 l" + l * 0.25 + " -2", "#0a0614", 2);
    }

    /**
     * Cria uma animação breve de golpe de espada na posição indicada, removendo
     * o traço ao terminar.
     *
     * @param x coordenada X do golpe
     * @param y coordenada Y do golpe
     * @return animação do traço de corte
     */
    private Animation corte(double x, double y) {
        Node corte = linha("M0 16 Q14 -4 30 8", "#ffffff", 3);
        corte.setLayoutX(x);
        corte.setLayoutY(y);
        corte.setOpacity(0);
        camadaEfeitos.getChildren().add(corte);
        FadeTransition f = new FadeTransition(Duration.millis(140), corte);
        f.setFromValue(0);
        f.setToValue(1);
        f.setAutoReverse(true);
        f.setCycleCount(2);
        f.setOnFinished(e -> camadaEfeitos.getChildren().remove(corte));
        return f;
    }

    /**
     * Espalha oito pontos luminosos radialmente a partir de {@code (x, y)}.
     *
     * @param x   coordenada X central da explosão de estrelas
     * @param y   coordenada Y central da explosão de estrelas
     * @param cor cor dos pontos em formato hexadecimal/CSS
     */
    private void estrelas(double x, double y, String cor) {
        for (int i = 0; i < 8; i++) {
            double angulo = 2 * Math.PI * i / 8;
            Node e = circulo(x, y, 1.8, cor);
            camadaEfeitos.getChildren().add(e);
            TranslateTransition voar = new TranslateTransition(Duration.millis(450), e);
            voar.setByX(Math.cos(angulo) * 16);
            voar.setByY(Math.sin(angulo) * 16);
            FadeTransition sumir = new FadeTransition(Duration.millis(450), e);
            sumir.setToValue(0);
            ParallelTransition p = new ParallelTransition(voar, sumir);
            p.setOnFinished(ev -> camadaEfeitos.getChildren().remove(e));
            p.play();
        }
    }

    /**
     * Cria partículas cinzentas que se dispersam ao redor de {@code (x, y)}
     * quando o herói desce de andar.
     *
     * @param x coordenada X de origem da poeira
     * @param y coordenada Y de origem da poeira
     */
    private void poeira(double x, double y) {
        for (int i = 0; i < 5; i++) {
            Node p = circulo(x + random.nextDouble() * 20 - 10, y, 3 + random.nextDouble() * 3, "#bdb6cf");
            p.setOpacity(0.6);
            camadaEfeitos.getChildren().add(p);
            TranslateTransition subir = new TranslateTransition(Duration.millis(500), p);
            subir.setByY(-8);
            subir.setByX(random.nextDouble() * 16 - 8);
            FadeTransition sumir = new FadeTransition(Duration.millis(500), p);
            sumir.setToValue(0);
            ParallelTransition a = new ParallelTransition(subir, sumir);
            a.setOnFinished(e -> camadaEfeitos.getChildren().remove(p));
            a.play();
        }
    }

    /**
     * Atualiza a cor de preenchimento das janelas da zona conforme estejam já
     * concluídas, no andar atual ou ainda por alcançar.
     *
     * @param andarAtual índice local do andar atual ({@code 1}..{@code 10})
     */
    private void atualizarJanelas(int andarAtual) {
        for (int andar = 1; andar <= totalAndares; andar++) {
            String cor = COR_JANELA_APAGADA;
            if (andar < andarAtual) {
                cor = COR_JANELA_ACESA;
            } else if (andar == andarAtual) {
                cor = COR_JANELA_ATUAL;
            }
            janelas[andar].setFill(Color.web(cor));
        }
    }

    /**
     * Cria uma transição repetida de opacidade para sinalizar impacto ou
     * vitória num nó.
     *
     * @param no nó gráfico a piscar
     * @return transição de opacidade configurada
     */
    private static FadeTransition piscar(Node no) {
        FadeTransition f = new FadeTransition(Duration.millis(80), no);
        f.setFromValue(1);
        f.setToValue(0.3);
        f.setAutoReverse(true);
        f.setCycleCount(4);
        return f;
    }

    /**
     * Cria uma pulsação breve de escala para destacar deslocamentos ou
     * alterações no nó.
     *
     * @param no nó gráfico a animar
     * @return transição de escala configurada
     */
    private static ScaleTransition saltinho(Node no) {
        ScaleTransition s = new ScaleTransition(Duration.millis(180), no);
        s.setFromX(1);
        s.setFromY(1);
        s.setToX(1.15);
        s.setToY(1.15);
        s.setAutoReverse(true);
        s.setCycleCount(2);
        return s;
    }

    /**
     * Cria uma animação horizontal rápida de vibração/tremor para um nó.
     *
     * @param no           nó gráfico a tremer
     * @param intensidade amplitude horizontal do tremor em píxeis
     * @return transição de translação configurada
     */
    private static TranslateTransition tremerAnim(Node no, double intensidade) {
        TranslateTransition t = new TranslateTransition(Duration.millis(50), no);
        t.setByX(intensidade);
        t.setAutoReverse(true);
        t.setCycleCount(6);
        return t;
    }

    /**
     * Executa imediatamente a animação de tremor no nó indicado.
     *
     * @param no           nó gráfico a tremer
     * @param intensidade amplitude horizontal do tremor em píxeis
     */
    private static void tremer(Node no, double intensidade) {
        tremerAnim(no, intensidade).play();
    }

    /**
     * Executa {@code acao} caso não seja {@code null}.
     *
     * @param acao callback a executar
     */
    private static void executar(Runnable acao) {
        if (acao != null) {
            acao.run();
        }
    }
}
