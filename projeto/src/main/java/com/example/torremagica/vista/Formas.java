package com.example.torremagica.vista;

// Cores e formas geométricas JavaFX para desenho vetorial sem recursos externos
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/**
 * Classe utilitária final que simplifica a criação de formas geométricas e
 * caminhos vetoriais JavaFX ({@link Circle}, {@link Ellipse}, {@link Rectangle}
 * e {@link SVGPath}) com cores e estilos de traço pré-configurados.
 */
public final class Formas {

    /**
     * Construtor privado para impedir a instanciação da classe utilitária.
     */
    private Formas() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Cria um círculo preenchido na posição e com o raio indicados.
     *
     * @param cx  coordenada X do centro do círculo
     * @param cy  coordenada Y do centro do círculo
     * @param r   raio do círculo
     * @param cor cor de preenchimento aceite por {@link Color#web(String)}
     * @return instância configurada de {@link Circle}
     */
    public static Circle circulo(double cx, double cy, double r, String cor) {
        return new Circle(cx, cy, r, Color.web(cor));
    }

    /**
     * Cria uma elipse preenchida na posição indicada com raios horizontal e
     * vertical definidos.
     *
     * @param cx  coordenada X do centro da elipse
     * @param cy  coordenada Y do centro da elipse
     * @param rx  raio horizontal da elipse
     * @param ry  raio vertical da elipse
     * @param cor cor de preenchimento aceite por {@link Color#web(String)}
     * @return instância configurada de {@link Ellipse}
     */
    public static Ellipse elipse(double cx, double cy, double rx, double ry, String cor) {
        Ellipse e = new Ellipse(cx, cy, rx, ry);
        e.setFill(Color.web(cor));
        return e;
    }

    /**
     * Cria um retângulo preenchido na posição indicada, com cantos opcionalmente
     * arredondados.
     *
     * @param x    coordenada X superior esquerda do retângulo
     * @param y    coordenada Y superior esquerda do retângulo
     * @param l    largura do retângulo
     * @param a    altura do retângulo
     * @param arco diâmetro do arco aplicado aos cantos arredondados ({@code arcWidth} e {@code arcHeight})
     * @param cor  cor de preenchimento aceite por {@link Color#web(String)}
     * @return instância configurada de {@link Rectangle}
     */
    public static Rectangle retangulo(double x, double y, double l, double a, double arco, String cor) {
        Rectangle r = new Rectangle(x, y, l, a);
        r.setArcWidth(arco);
        r.setArcHeight(arco);
        r.setFill(Color.web(cor));
        return r;
    }

    /**
     * Cria uma forma vetorial preenchida a partir de uma definição de caminho
     * ({@code path}) no formato SVG.
     *
     * @param d   cadeia com os comandos SVG do caminho
     * @param cor cor de preenchimento aceite por {@link Color#web(String)}
     * @return instância configurada de {@link SVGPath}
     */
    public static SVGPath caminho(String d, String cor) {
        SVGPath p = new SVGPath();
        p.setContent(d);
        p.setFill(Color.web(cor));
        return p;
    }

    /**
     * Cria um traço vetorial aberto (sem preenchimento) a partir de um caminho
     * SVG, com extremidades e junções arredondadas.
     *
     * @param d       cadeia com os comandos SVG do traço
     * @param cor     cor do traço aceite por {@link Color#web(String)}
     * @param largura espessura do traço
     * @return instância configurada de {@link SVGPath}
     */
    public static SVGPath linha(String d, String cor, double largura) {
        SVGPath p = new SVGPath();
        p.setContent(d);
        p.setFill(null);
        p.setStroke(Color.web(cor));
        p.setStrokeWidth(largura);
        p.setStrokeLineCap(StrokeLineCap.ROUND);
        p.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return p;
    }
}