package com.example.torremagica.vista;

// Animações, interpolação, alinhamento, nós gráficos, formas e tipografia do JavaFX
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.geometry.VPos;
import javafx.scene.Group;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;

// Geração aleatória para trocar faces durante a animação
import java.util.Random;

// Funções auxiliares de criação de formas geométricas
import static com.example.torremagica.vista.Formas.circulo;
import static com.example.torremagica.vista.Formas.elipse;
import static com.example.torremagica.vista.Formas.retangulo;

// Componente visual animado de um dado de 6 faces com salto, rotação e sombra.
public final class DadoView extends Pane {

    // Dimensões base do cubo e margem de segurança para rotação e salto.
    private static final double LADO = 100;
    private static final double MARGEM = 15;

    // Coordenadas de grelha (esquerda, meio, direita) e mapa de pintas para cada face de 1 a 6.
    private static final double E = 27;
    private static final double M = 50;
    private static final double D = 73;
    private static final double[][][] PINTAS = {
            {},
            {{M, M}},
            {{E, E}, {D, D}},
            {{E, E}, {M, M}, {D, D}},
            {{E, E}, {D, E}, {E, D}, {D, D}},
            {{E, E}, {D, E}, {M, M}, {E, D}, {D, D}},
            {{E, E}, {D, E}, {E, M}, {D, M}, {E, D}, {D, D}}
    };

    // Elementos gráficos da face, pintas, estado desconhecido e sombra no chão.
    private final Group face;
    private final Group pintas;
    private final Text interrogacao;
    private final Ellipse sombra;
    private final Random random = new Random();

    // Constrói a estrutura visual do dado e inicia no estado desconhecido ("?").
    public DadoView() {
        double largura = LADO + 2 * MARGEM;
        double altura = LADO + 2 * MARGEM + 20;
        setPrefSize(largura, altura);
        setMinSize(largura, altura);
        setMaxSize(largura, altura);

        sombra = elipse(largura / 2, LADO + MARGEM + 22, 42, 7, "#00000066");

        Rectangle fundo = retangulo(0, 0, LADO, LADO, 28, "#fdfdfd");
        fundo.setStroke(Color.web("#d6d0e8"));
        fundo.setStrokeWidth(3);
        Rectangle brilho = retangulo(8, 6, LADO - 16, 18, 14, "#ffffff");

        pintas = new Group();
        interrogacao = new Text("?");
        interrogacao.setFont(Font.font("System", FontWeight.BOLD, 56));
        interrogacao.setFill(Color.web("#4a3b7a"));
        interrogacao.setTextOrigin(VPos.CENTER);
        interrogacao.setX(LADO / 2 - interrogacao.getLayoutBounds().getWidth() / 2);
        interrogacao.setY(LADO / 2);

        face = new Group(fundo, brilho, pintas, interrogacao);
        face.setLayoutX(MARGEM);
        face.setLayoutY(MARGEM);

        getChildren().addAll(sombra, face);
        mostrarDesconhecido();
    }

    // Limpa as pintas e exibe o ponto de interrogação antes do lançamento.
    public void mostrarDesconhecido() {
        pintas.getChildren().clear();
        interrogacao.setVisible(true);
    }

    // Desenha as pintas correspondentes ao valor indicado (1 a 6), destacando o 1 a vermelho.
    public void mostrarValor(int valor) {
        interrogacao.setVisible(false);
        pintas.getChildren().clear();
        if (valor < 1 || valor > 6) {
            return;
        }
        String cor = valor == 1 ? "#d32f2f" : "#1d1633";
        double raio = valor == 1 ? 12 : 9;
        for (double[] p : PINTAS[valor]) {
            pintas.getChildren().add(circulo(p[0], p[1], raio, cor));
        }
    }

    // Executa a animação de lançamento em paralelo e fixa o valor final ao pousar.
    public void rolar(int valorFinal, Runnable aoTerminar) {
        // Alterna faces rapidamente durante o movimento.
        Timeline trocarFaces = new Timeline(new KeyFrame(Duration.millis(65),
                e -> mostrarValor(random.nextInt(6) + 1)));
        trocarFaces.setCycleCount(12);

        RotateTransition rodar = new RotateTransition(Duration.millis(780), face);
        rodar.setFromAngle(0);
        rodar.setToAngle(720);
        rodar.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition saltar = new TranslateTransition(Duration.millis(390), face);
        saltar.setFromY(0);
        saltar.setToY(-30);
        saltar.setAutoReverse(true);
        saltar.setCycleCount(2);
        saltar.setInterpolator(Interpolator.EASE_OUT);

        // Encolhe a sombra à medida que o dado sobe.
        ScaleTransition sombraEncolhe = new ScaleTransition(Duration.millis(390), sombra);
        sombraEncolhe.setFromX(1);
        sombraEncolhe.setToX(0.6);
        sombraEncolhe.setAutoReverse(true);
        sombraEncolhe.setCycleCount(2);

        ParallelTransition lancamento = new ParallelTransition(trocarFaces, rodar, saltar, sombraEncolhe);
        lancamento.setOnFinished(e -> {
            face.setRotate(0);
            mostrarValor(valorFinal);
            // Pequeno impacto visual ao assentar no valor definitivo.
            ScaleTransition pousar = new ScaleTransition(Duration.millis(160), face);
            pousar.setFromX(1.15);
            pousar.setFromY(1.15);
            pousar.setToX(1);
            pousar.setToY(1);
            pousar.setOnFinished(ev -> {
                if (aoTerminar != null) {
                    aoTerminar.run();
                }
            });
            pousar.play();
        });
        lancamento.play();
    }
}