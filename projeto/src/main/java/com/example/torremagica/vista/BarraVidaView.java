package com.example.torremagica.vista;

// Animações, painel JavaFX, cores, formas geométricas e duração
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

// Fábrica auxiliar de retângulos estilizados
import static com.example.torremagica.vista.Formas.retangulo;

// Componente visual animado para a barra de vida do jogador.
public final class BarraVidaView extends Pane {

    // Dimensões fixas, limiar de vida baixa e cores da barra.
    private static final double LARGURA = 160;
    private static final double ALTURA = 12;
    private static final double LIMITE_VIDA_BAIXA = 0.3;
    private static final Color VERDE = Color.web("#4caf50");
    private static final Color VERMELHO = Color.web("#e53935");

    // Camadas visuais que acompanham a percentagem atual de vida.
    private final Rectangle cheia;
    private final Rectangle brilho;

    // Monta a barra com calha de fundo, preenchimento e destaque superior.
    public BarraVidaView() {
        setPrefSize(LARGURA, ALTURA);
        setMinSize(LARGURA, ALTURA);
        setMaxSize(LARGURA, ALTURA);

        Rectangle calha = retangulo(0, 0, LARGURA, ALTURA, 8, "#ffffff26");
        cheia = retangulo(0, 0, LARGURA, ALTURA, 8, "#4caf50");
        brilho = retangulo(2, 2, LARGURA - 4, 3, 3, "#ffffff40");
        getChildren().addAll(calha, cheia, brilho);
    }

    // Limita a percentagem entre 0 e 1, anima a largura e altera a cor se estiver baixa.
    public void setPercentagem(double percentagem) {
        double p = Math.max(0, Math.min(1, percentagem));
        double largura = LARGURA * p;
        Timeline animar = new Timeline(new KeyFrame(Duration.millis(400),
                new KeyValue(cheia.widthProperty(), largura),
                new KeyValue(brilho.widthProperty(), Math.max(0, largura - 4))));
        animar.play();
        cheia.setFill(p <= LIMITE_VIDA_BAIXA ? VERMELHO : VERDE);
    }
}
