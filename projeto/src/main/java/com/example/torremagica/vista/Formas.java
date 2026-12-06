package com.example.torremagica.vista;

// Cores e formas geométricas JavaFX para desenho vetorial sem recursos externos
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

// Utilitário estático que simplifica a criação de formas JavaFX com cor ou traço configurados.
public final class Formas {

    private Formas() {
        // Classe utilitária: não deve ser instanciada.
    }

    // Cria um círculo preenchido na posição e raio indicados.
    public static Circle circulo(double cx, double cy, double r, String cor) {
        return new Circle(cx, cy, r, Color.web(cor));
    }

    // Cria uma elipse preenchida com raios horizontal e vertical.
    public static Ellipse elipse(double cx, double cy, double rx, double ry, String cor) {
        Ellipse e = new Ellipse(cx, cy, rx, ry);
        e.setFill(Color.web(cor));
        return e;
    }

    // Cria um retângulo preenchido com cantos opcionalmente arredondados.
    public static Rectangle retangulo(double x, double y, double l, double a, double arco, String cor) {
        Rectangle r = new Rectangle(x, y, l, a);
        r.setArcWidth(arco);
        r.setArcHeight(arco);
        r.setFill(Color.web(cor));
        return r;
    }

    // Cria uma forma vetorial preenchida a partir de um path SVG.
    public static SVGPath caminho(String d, String cor) {
        SVGPath p = new SVGPath();
        p.setContent(d);
        p.setFill(Color.web(cor));
        return p;
    }

    // Cria um traço aberto (sem preenchimento) com extremidades e junções arredondadas.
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