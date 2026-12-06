package com.example.torremagica.vista;

// Animações, interpoladores, nós gráficos, efeitos, painel, tintas, formas, escala e duração JavaFX
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.RotateTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.effect.GaussianBlur;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Scale;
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
 * Painel JavaFX que desenha e anima o cenário noturno do menu inicial da Torre
 * Mágica numa grelha base de {@value #LARGURA}x{@value #ALTURA}, escalando-o em
 * modo de cobertura total ({@code cover}) para preencher a área disponível sem
 * forçar o redimensionamento da janela hospedeira.
 */
public final class MenuFundoView extends Pane {

    /** Largura de referência da grelha de desenho antes da aplicação da escala. */
    public static final double LARGURA = 960;
    /** Altura de referência da grelha de desenho antes da aplicação da escala. */
    public static final double ALTURA = 600;

    // Coordenadas base da torre e do chão na cena.
    private static final double X_TORRE = 70;
    private static final double LARGURA_TORRE = 150;
    private static final double Y_TOPO_TORRE = 215;
    private static final double Y_CHAO = 560;

    // Contentor escalado da cena, transformações, animações e gerador com semente fixa.
    private final Group cena = new Group();
    private final Scale escala = new Scale(1, 1, 0, 0);
    private final List<Animation> animacoes = new ArrayList<>();
    private final Random random = new Random(11);

    /**
     * Constrói todas as camadas visuais do cenário noturno, configura o recorte à
     * área do painel, regista os ouvintes de redimensionamento e inicia as
     * animações contínuas.
     */
    public MenuFundoView() {
        cena.getTransforms().add(escala);
        getChildren().add(cena);
        // Evita que o tamanho da grelha force o redimensionamento da janela hospedeira.
        setPrefSize(LARGURA, ALTURA);
        setMinSize(0, 0);

        Rectangle recorte = new Rectangle();
        recorte.widthProperty().bind(widthProperty());
        recorte.heightProperty().bind(heightProperty());
        setClip(recorte);

        desenharCeu();
        desenharLua();
        desenharEstrelas();
        desenharMontanhas();
        desenharDragaoAVoar();
        desenharNevoeiro(330, 0.06);
        desenharTorre();
        desenharChao();
        desenharHeroi();
        desenharNevoeiro(520, 0.08);
        desenharPirilampos();

        // Reajusta a escala e o centramento sempre que a área disponível muda.
        widthProperty().addListener((obs, antigo, novo) -> ajustarEscala());
        heightProperty().addListener((obs, antigo, novo) -> ajustarEscala());

        for (Animation animacao : animacoes) {
            animacao.play();
        }
    }

    /**
     * Interrompe todas as animações registadas neste cenário, normalmente ao
     * abandonar o menu inicial.
     */
    public void parar() {
        for (Animation animacao : animacoes) {
            animacao.stop();
        }
    }

    /**
     * Calcula o fator de escala de cobertura total ({@code cover}) para as
     * dimensões atuais do painel e centra a cena escalada.
     */
    private void ajustarEscala() {
        double s = Math.max(getWidth() / LARGURA, getHeight() / ALTURA);
        escala.setX(s);
        escala.setY(s);
        cena.setLayoutX((getWidth() - LARGURA * s) / 2);
        cena.setLayoutY((getHeight() - ALTURA * s) / 2);
    }

    /**
     * Adiciona um ou mais nós gráficos à cena principal.
     *
     * @param nos nós a acrescentar ao grupo da cena
     */
    private void adicionar(Node... nos) {
        cena.getChildren().addAll(nos);
    }

    // Céu, lua e estrelas

    /**
     * Desenha o céu noturno com um gradiente vertical roxo-escuro.
     */
    private void desenharCeu() {
        Rectangle ceu = new Rectangle(LARGURA, ALTURA);
        ceu.setFill(new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web("#0b0820")),
                new Stop(0.55, Color.web("#2a1a55")),
                new Stop(1, Color.web("#5a2d6e"))));
        adicionar(ceu);
    }

    /**
     * Desenha a lua com halo de luminosidade radial e crateras na superfície.
     */
    private void desenharLua() {
        Circle brilho = new Circle(760, 130, 150);
        brilho.setFill(new RadialGradient(0, 0, 0.5, 0.5, 0.5, true, CycleMethod.NO_CYCLE,
                new Stop(0.3, Color.web("#f5f0dc55")),
                new Stop(1, Color.web("#f5f0dc00"))));
        adicionar(brilho,
                circulo(760, 130, 56, "#f5f0dc"),
                circulo(742, 112, 10, "#e3dcc4"),
                circulo(778, 146, 14, "#e3dcc4"),
                circulo(784, 108, 6, "#e3dcc4"),
                circulo(748, 158, 5, "#e3dcc4"));
    }

    /**
     * Distribui estrelas pontuais e estrelas maiores em cruz pelo céu, aplicando
     * cintilação a parte delas.
     */
    private void desenharEstrelas() {
        for (int i = 0; i < 110; i++) {
            double x = random.nextDouble() * LARGURA;
            double y = random.nextDouble() * 360;
            double raio = 0.5 + random.nextDouble() * 1.4;
            Node estrela = circulo(x, y, raio, "#ffffff");
            estrela.setOpacity(0.3 + random.nextDouble() * 0.7);
            adicionar(estrela);
            if (i % 6 == 0) {
                piscar(estrela, 900 + random.nextInt(1800), 0.15);
            }
        }
        double[][] brilhantes = {{430, 60}, {600, 210}, {300, 120}, {880, 260}};
        for (double[] p : brilhantes) {
            Node estrela = caminho("M" + p[0] + " " + (p[1] - 7) + " L" + (p[0] + 1.6) + " " + (p[1] - 1.6)
                    + " L" + (p[0] + 7) + " " + p[1] + " L" + (p[0] + 1.6) + " " + (p[1] + 1.6)
                    + " L" + p[0] + " " + (p[1] + 7) + " L" + (p[0] - 1.6) + " " + (p[1] + 1.6)
                    + " L" + (p[0] - 7) + " " + p[1] + " L" + (p[0] - 1.6) + " " + (p[1] - 1.6) + " Z", "#fff9e0");
            adicionar(estrela);
            piscar(estrela, 1400 + random.nextInt(1000), 0.3);
        }
    }

    /**
     * Desenha duas camadas de montanhas e manchas de neve nos picos mais altos.
     */
    private void desenharMontanhas() {
        adicionar(caminho("M0 420 L90 330 L150 370 L250 280 L340 360 L420 310 L520 380 L610 300 "
                + "L700 350 L790 290 L880 340 L960 310 L960 600 L0 600 Z", "#2a1f52"));
        adicionar(caminho("M0 470 L120 400 L210 440 L330 380 L450 450 L560 400 L680 460 L800 410 "
                + "L900 450 L960 430 L960 600 L0 600 Z", "#21183f"));
        adicionar(caminho("M250 280 L232 298 L244 296 L252 304 L262 294 L270 300 Z", "#4a3f7a"));
        adicionar(caminho("M610 300 L594 316 L606 314 L614 320 L622 312 L628 316 Z", "#4a3f7a"));
        adicionar(caminho("M790 290 L774 306 L786 304 L794 310 L802 302 L808 306 Z", "#4a3f7a"));
    }

    /**
     * Cria faixas de nevoeiro com desfoque gaussiano e movimento horizontal
     * contínuo na altura indicada.
     *
     * @param y         coordenada Y base da faixa de nevoeiro
     * @param opacidade opacidade base aplicada a cada nuvem de nevoeiro
     */
    private void desenharNevoeiro(double y, double opacidade) {
        for (int i = 0; i < 4; i++) {
            Node nuvem = elipse(120 + i * 260, y + (i % 2) * 18, 200, 30, "#ffffff");
            nuvem.setOpacity(opacidade);
            nuvem.setEffect(new GaussianBlur(40));
            adicionar(nuvem);
            TranslateTransition t = new TranslateTransition(Duration.seconds(9 + i * 2), nuvem);
            t.setByX(i % 2 == 0 ? 60 : -60);
            t.setAutoReverse(true);
            t.setCycleCount(Animation.INDEFINITE);
            t.setInterpolator(Interpolator.EASE_BOTH);
            animacoes.add(t);
        }
    }

    // Dragão a voar em frente à lua

    /**
     * Desenha uma silhueta de dragão a atravessar o céu com bater de asas,
     * travessia horizontal cíclica e ondulação vertical.
     */
    private void desenharDragaoAVoar() {
        String cor = "#140d2b";
        Node asaLonge = caminho("M58 56 L46 26 L54 32 L58 20 L64 34 L72 28 L70 56 Z", cor);
        asaLonge.setOpacity(0.7);
        Node corpo = caminho("M8 66 C20 62 34 60 46 58 C60 54 76 54 92 50 L102 44 L112 46 L104 52 "
                + "C94 60 78 64 62 64 C46 66 30 70 14 72 L4 78 L6 70 Z", cor);
        Node asa = caminho("M50 58 L28 10 L40 20 L46 4 L56 22 L68 12 L72 56 Z", cor);
        Node chifres = caminho("M100 44 L98 36 L104 43 Z M106 45 L108 37 L110 46 Z", cor);
        Group dragao = new Group(asaLonge, corpo, asa, chifres);
        dragao.setScaleX(-1);

        Group voo = new Group(dragao);
        voo.setLayoutX(LARGURA + 40);
        voo.setLayoutY(70);
        adicionar(voo);

        // Pivota as escalas das asas junto à inserção no corpo para simular o bater.
        Scale dobraAsa = new Scale(1, 1, 60, 57);
        Scale dobraAsaLonge = new Scale(1, 1, 64, 56);
        asa.getTransforms().add(dobraAsa);
        asaLonge.getTransforms().add(dobraAsaLonge);
        Timeline bater = new Timeline(new KeyFrame(Duration.millis(380),
                new KeyValue(dobraAsa.yProperty(), -0.5, Interpolator.EASE_BOTH),
                new KeyValue(dobraAsaLonge.yProperty(), -0.5, Interpolator.EASE_BOTH)));
        bater.setAutoReverse(true);
        bater.setCycleCount(Animation.INDEFINITE);
        animacoes.add(bater);

        // Desloca o conjunto da direita para a esquerda em ciclo contínuo.
        TranslateTransition atravessar = new TranslateTransition(Duration.seconds(16), voo);
        atravessar.setFromX(0);
        atravessar.setToX(-(LARGURA + 200));
        atravessar.setCycleCount(Animation.INDEFINITE);
        atravessar.setInterpolator(Interpolator.LINEAR);
        animacoes.add(atravessar);

        TranslateTransition ondular = new TranslateTransition(Duration.seconds(2), dragao);
        ondular.setByY(18);
        ondular.setAutoReverse(true);
        ondular.setCycleCount(Animation.INDEFINITE);
        ondular.setInterpolator(Interpolator.EASE_BOTH);
        animacoes.add(ondular);
    }

    // Torre com o Dragão Ancião

    /**
     * Desenha a torre com tijolos, ameias, janelas cintilantes, a princesa no
     * topo e o Dragão Ancião animado.
     */
    private void desenharTorre() {
        double xd = X_TORRE + LARGURA_TORRE;
        adicionar(caminho("M" + X_TORRE + " " + Y_TOPO_TORRE + " L" + xd + " " + Y_TOPO_TORRE
                + " L" + (xd + 14) + " " + Y_CHAO + " L" + (X_TORRE - 14) + " " + Y_CHAO + " Z", "#3d3160"));
        adicionar(caminho("M" + (xd - 40) + " " + Y_TOPO_TORRE + " L" + xd + " " + Y_TOPO_TORRE
                + " L" + (xd + 14) + " " + Y_CHAO + " L" + (xd - 34) + " " + Y_CHAO + " Z", "#30264e"));

        // Gera grelha alternada de linhas horizontais e juntas verticais de tijolo.
        StringBuilder tijolos = new StringBuilder();
        for (double y = Y_TOPO_TORRE + 24; y < Y_CHAO; y += 24) {
            tijolos.append("M").append(X_TORRE - 4).append(" ").append(y).append(" L").append(xd + 4).append(" ").append(y).append(" ");
            double desvio = ((int) ((y - Y_TOPO_TORRE) / 24) % 2) * 22;
            for (double x = X_TORRE + 10 + desvio; x < xd - 6; x += 44) {
                tijolos.append("M").append(x).append(" ").append(y).append(" L").append(x).append(" ").append(y - 24).append(" ");
            }
        }
        adicionar(linha(tijolos.toString(), "#2a2045", 1.5));

        adicionar(retangulo(X_TORRE - 12, Y_TOPO_TORRE - 22, LARGURA_TORRE + 24, 24, 0, "#463a6c"));
        for (int i = 0; i < 6; i++) {
            adicionar(retangulo(X_TORRE - 12 + i * 30.8, Y_TOPO_TORRE - 42, 20, 22, 0, "#463a6c"));
        }

        double[][] janelas = {{110, 265}, {165, 325}, {105, 390}, {160, 450}};
        for (int i = 0; i < janelas.length; i++) {
            double x = janelas[i][0];
            double y = janelas[i][1];
            Node brilho = circulo(x + 9, y + 16, 24, "#ffb34766");
            brilho.setEffect(new GaussianBlur(18));
            Node janela = caminho("M" + x + " " + (y + 30) + " L" + x + " " + (y + 9) + " A9 9 0 0 1 " + (x + 18)
                    + " " + (y + 9) + " L" + (x + 18) + " " + (y + 30) + " Z", i % 2 == 0 ? "#ffcc5c" : "#ff9f43");
            adicionar(brilho, janela, retangulo(x + 8, y + 2, 2, 28, 0, "#3d3160"));
            piscar(brilho, 700 + i * 230, 0.4);
            piscar(janela, 900 + i * 170, 0.75);
        }

        double cx = X_TORRE + LARGURA_TORRE / 2;
        adicionar(caminho("M" + (cx - 24) + " " + Y_CHAO + " L" + (cx - 24) + " " + (Y_CHAO - 40) + " A24 24 0 0 1 "
                + (cx + 24) + " " + (Y_CHAO - 40) + " L" + (cx + 24) + " " + Y_CHAO + " Z", "#1a1230"));
        adicionar(linha("M" + cx + " " + (Y_CHAO - 64) + " L" + cx + " " + Y_CHAO, "#2a2045", 2));

        Group princesa = Ilustracoes.princesa(66);
        princesa.setLayoutX(X_TORRE - 14);
        princesa.setLayoutY(Y_TOPO_TORRE - 42 - 66 * 0.95 + 4);
        adicionar(princesa);
        RotateTransition balancar = new RotateTransition(Duration.millis(1100), princesa);
        balancar.setFromAngle(-4);
        balancar.setToAngle(4);
        balancar.setAutoReverse(true);
        balancar.setCycleCount(Animation.INDEFINITE);
        animacoes.add(balancar);

        Group dragao = Ilustracoes.dragao(140);
        dragao.setLayoutX(cx - 40);
        dragao.setLayoutY(Y_TOPO_TORRE - 42 - 140 + 14);
        adicionar(dragao);
        TranslateTransition respirar = new TranslateTransition(Duration.millis(1500), dragao);
        respirar.setByY(-6);
        respirar.setAutoReverse(true);
        respirar.setCycleCount(Animation.INDEFINITE);
        respirar.setInterpolator(Interpolator.EASE_BOTH);
        animacoes.add(respirar);
    }

    // Chão, herói e pirilampos

    /**
     * Desenha as camadas de relva, o caminho de terra e os tufos de erva na
     * base da cena.
     */
    private void desenharChao() {
        adicionar(caminho("M0 548 C160 530 300 560 480 548 C640 536 800 520 960 540 L960 600 L0 600 Z", "#1b2a22"));
        adicionar(caminho("M0 572 C200 560 380 584 560 570 C720 560 860 562 960 570 L960 600 L0 600 Z", "#142019"));
        adicionar(caminho("M190 560 C320 556 520 572 700 560 C760 556 800 548 830 540 "
                + "L840 552 C800 562 760 570 700 574 C520 586 320 572 190 568 Z", "#3a2f4f"));
        StringBuilder erva = new StringBuilder();
        for (int x = 8; x < LARGURA; x += 26) {
            double y = 560 + (x % 3) * 6;
            erva.append("M").append(x).append(" ").append(y).append(" l-3 -10 M").append(x).append(" ").append(y)
                    .append(" l3 -12 M").append(x + 4).append(" ").append(y).append(" l4 -8 ");
        }
        adicionar(linha(erva.toString(), "#2e4a36", 2));
    }

    /**
     * Desenha o promontório rochoso e o herói posicionado frente à torre.
     */
    private void desenharHeroi() {
        adicionar(caminho("M770 600 L790 520 L820 496 L880 492 L920 510 L950 560 L960 600 Z", "#2b2440"));
        adicionar(caminho("M820 496 L880 492 L920 510 L890 506 L850 510 Z", "#3c3358"));
        Group heroi = Ilustracoes.heroi(110);
        heroi.setScaleX(-1);
        heroi.setLayoutX(810);
        heroi.setLayoutY(392);
        adicionar(heroi);
    }

    /**
     * Cria pirilampos luminosos com halo desfocado, cintilação e deslocamento
     * errante suave.
     */
    private void desenharPirilampos() {
        for (int i = 0; i < 14; i++) {
            double x = 260 + random.nextDouble() * 520;
            double y = 470 + random.nextDouble() * 90;
            Node pirilampo = circulo(x, y, 2.2, "#fff59d");
            Node halo = circulo(x, y, 8, "#fff59d55");
            halo.setEffect(new GaussianBlur(8));
            Group g = new Group(halo, pirilampo);
            adicionar(g);
            piscar(g, 800 + random.nextInt(1600), 0.1);
            TranslateTransition vaguear = new TranslateTransition(Duration.millis(2500 + random.nextInt(2500)), g);
            vaguear.setByX(random.nextDouble() * 40 - 20);
            vaguear.setByY(random.nextDouble() * 30 - 15);
            vaguear.setAutoReverse(true);
            vaguear.setCycleCount(Animation.INDEFINITE);
            vaguear.setInterpolator(Interpolator.EASE_BOTH);
            animacoes.add(vaguear);
        }
    }

    /**
     * Configura e regista uma animação contínua de vaivém na opacidade de um
     * nó gráfico.
     *
     * @param no               nó a animar
     * @param milissegundos    duração de cada transição de opacidade em milissegundos
     * @param opacidadeMinima limite inferior da opacidade durante a animação
     */
    private void piscar(Node no, double milissegundos, double opacidadeMinima) {
        FadeTransition f = new FadeTransition(Duration.millis(milissegundos), no);
        f.setFromValue(no.getOpacity());
        f.setToValue(opacidadeMinima);
        f.setAutoReverse(true);
        f.setCycleCount(Animation.INDEFINITE);
        f.setInterpolator(Interpolator.EASE_BOTH);
        animacoes.add(f);
    }
}