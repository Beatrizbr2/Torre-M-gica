package com.example.torremagica.vista;

// Transições e animações JavaFX para elementos visuais e efeitos climáticos
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
// Nós gráficos, cores e formas do JavaFX
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Ellipse;
import javafx.util.Duration;

// Estruturas de dados e aleatoriedade determinística por tema
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Funções auxiliares para construir formas vetoriais
import static com.example.torremagica.vista.Formas.caminho;
import static com.example.torremagica.vista.Formas.circulo;
import static com.example.torremagica.vista.Formas.elipse;
import static com.example.torremagica.vista.Formas.linha;
import static com.example.torremagica.vista.Formas.retangulo;

/**
 * Gera e gere as camadas visuais decorativas e animadas ({@code fundo},
 * {@code parede} e {@code frente}) associadas a cada {@link TemaZona} da torre,
 * mantendo uma composição determinística por tema através de uma semente fixa.
 */
final class CenarioZona {

    // Três camadas de profundidade e controlo de animações ativas/desfasadas.
    private final Group fundo = new Group();
    private final Group parede = new Group();
    private final Group frente = new Group();
    private final List<Animation> animacoes = new ArrayList<>();
    private final Map<Animation, Duration> inicios = new HashMap<>();
    private final Random r;

    // Dimensões e coordenadas de referência da torre e dos andares.
    private final double largura;
    private final double altura;
    private final double xTorre;
    private final double lTorre;
    private final double yTopo;
    private final double yBase;
    private final double yChao;
    private final double alturaAndar;
    private final int andares;

    /**
     * Inicializa as camadas gráficas com base nas coordenadas e dimensões da
     * torre e constrói os elementos visuais correspondentes ao {@link TemaZona}
     * indicado.
     *
     * @param tema        tema visual da zona a construir
     * @param largura     largura total da área de cenário
     * @param altura      altura total da área de cenário
     * @param xTorre      coordenada X esquerda da estrutura da torre
     * @param lTorre      largura da estrutura da torre
     * @param yTopo       coordenada Y do topo da torre
     * @param yBase       coordenada Y da base da torre
     * @param yChao       coordenada Y do solo/chão envolvente
     * @param alturaAndar altura vertical de cada andar
     * @param andares     quantidade de andares representados na zona
     */
    CenarioZona(TemaZona tema, double largura, double altura, double xTorre, double lTorre, double yTopo,
                double yBase, double yChao, double alturaAndar, int andares) {
        this.largura = largura;
        this.altura = altura;
        this.xTorre = xTorre;
        this.lTorre = lTorre;
        this.yTopo = yTopo;
        this.yBase = yBase;
        this.yChao = yChao;
        this.alturaAndar = alturaAndar;
        this.andares = andares;
        // Semente fixa por tema para manter o layout consistente em cada zona.
        this.r = new Random(17L + tema.ordinal() * 31L);
        fundo.setMouseTransparent(true);
        parede.setMouseTransparent(true);
        frente.setMouseTransparent(true);

        switch (tema) {
            case MASMORRAS -> masmorras(tema);
            case BIBLIOTECA -> biblioteca(tema);
            case PONTE -> ponte(tema);
            case CRIPTA -> cripta(tema);
            case COVIL -> covil(tema);
        }
    }

    /**
     * Devolve a camada gráfica desenhada atrás da torre.
     *
     * @return grupo da camada de fundo
     */
    Group getFundo() {
        return fundo;
    }

    /**
     * Devolve a camada gráfica desenhada sobre as paredes da torre.
     *
     * @return grupo da camada de parede
     */
    Group getParede() {
        return parede;
    }

    /**
     * Devolve a camada gráfica desenhada à frente da torre (para partículas e
     * efeitos climáticos).
     *
     * @return grupo da camada frontal
     */
    Group getFrente() {
        return frente;
    }

    /**
     * Inicia todas as animações registadas para a zona, retomando do tempo
     * inicial desfasado quando configurado.
     */
    void iniciar() {
        for (Animation a : animacoes) {
            Duration inicio = inicios.get(a);
            if (inicio != null) {
                a.playFrom(inicio);
            } else {
                a.play();
            }
        }
    }

    /**
     * Interrompe todas as animações ativas desta zona.
     */
    void parar() {
        for (Animation animacao : animacoes) {
            animacao.stop();
        }
    }

    // Zona 1 · Masmorras: hera, correntes e gotas de água

    /**
     * Constrói o cenário das masmorras com montanhas, hera, correntes, grades
     * nas janelas e gotas a pingar animadas.
     *
     * @param t tema visual associado à zona
     */
    private void masmorras(TemaZona t) {
        montanhas("M0 430 L30 380 L60 410 L95 360 L130 405 L170 370 L205 400 L230 385", t);
        hera(xTorre + 3, 130);
        for (int andar = 3; andar <= andares; andar += 3) {
            corrente(xTorre + lTorre - 10, yAndar(andar) + 2, 5);
        }
        // Grades nas janelas do fundo
        for (int andar = 2; andar <= andares; andar += 4) {
            double y = yAndar(andar) + alturaAndar * 0.3;
            parede.getChildren().add(linha("M" + (xTorre + lTorre - 34) + " " + y + " l0 " + alturaAndar * 0.5
                    + " M" + (xTorre + lTorre - 30) + " " + y + " l0 " + alturaAndar * 0.5, "#9e9e9e", 1.2));
        }
        // Gotas que pingam das varandas
        for (int i = 0; i < 4; i++) {
            double x = xTorre + 20 + r.nextDouble() * (lTorre - 40);
            double y = yAndar(2 + r.nextInt(andares - 2)) + 2;
            Node gota = elipse(x, y, 1.3, 2, "#90caf9");
            parede.getChildren().add(gota);
            TranslateTransition cai = new TranslateTransition(Duration.millis(900), gota);
            cai.setByY(alturaAndar - 4);
            FadeTransition some = new FadeTransition(Duration.millis(900), gota);
            some.setFromValue(0.9);
            some.setToValue(0);
            ParallelTransition pingar = new ParallelTransition(cai, some);
            SequentialTransition ciclo = new SequentialTransition(pingar, new PauseTransition(
                    Duration.millis(800 + r.nextInt(1800))));
            ciclo.setCycleCount(Animation.INDEFINITE);
            animacoes.add(ciclo);
        }
    }

    // Zona 2 · Catacumbas: caveiras, ossos, teias e nevoeiro

    // Zona 3 · Arsenal: escudos, espadas e estandartes

    // Zona 4 · Biblioteca: estantes, velas e livros a voar

    /**
     * Constrói o cenário da biblioteca com estantes e lombadas, velas cintilantes,
     * livros a flutuar e partículas brilhantes.
     *
     * @param t tema visual associado à zona
     */
    private void biblioteca(TemaZona t) {
        montanhas("M0 440 Q40 405 80 430 Q130 400 170 425 Q205 410 230 425", t);
        String[] lombadas = {"#8e24aa", "#c62828", "#1565c0", "#2e7d32", "#f9a825", "#6d4c41"};
        for (int andar = 1; andar <= andares; andar += 2) {
            double y = yAndar(andar) + 3;
            double x = xTorre + 58;
            parede.getChildren().add(retangulo(x - 2, y + 12, 52, 2.5, 0, "#4e342e"));
            while (x < xTorre + 106) {
                double l = 3 + r.nextInt(3);
                double a = 8 + r.nextInt(4);
                parede.getChildren().add(retangulo(x, y + 12 - a, l, a, 0.8, lombadas[r.nextInt(lombadas.length)]));
                x += l + 0.6;
            }
        }
        for (int andar = 2; andar <= andares; andar += 3) {
            vela(xTorre + lTorre - 11, yAndar(andar) + alturaAndar * 0.75);
        }
        // Livros a voar no céu e brilhos mágicos
        double[][] livros = {{14, 200, 0}, {221, 160, 1}, {20, 320, 1}, {221, 290, 0}};
        for (double[] l : livros) {
            Group livro = livroAberto(l[0], l[1], l[2] == 0 ? "#8e24aa" : "#1565c0");
            fundo.getChildren().add(livro);
            flutuar(livro, 1400 + r.nextInt(800), 0, -6);
        }
        brilhos(16, "#f4d35e", fundo);
    }

    // Zona 5 · Jardins: árvores, flores, trepadeiras e pirilampos

    // Zona 6 · Ponte do Troll: rio, ponte de pedra e musgo

    /**
     * Constrói o cenário da ponte com rio animado, pontes de pedra laterais,
     * musgo, lanternas cintilantes e manchas nas paredes.
     *
     * @param t tema visual associado à zona
     */
    private void ponte(TemaZona t) {
        montanhas("M0 430 L30 385 L60 412 L95 368 L130 408 L170 375 L205 402 L230 388", t);
        // Rio a correr à frente da torre
        fundo.getChildren().add(retangulo(0, yChao + 4, largura, altura - yChao - 4, 0, "#1e4d7a"));
        for (int i = 0; i < 10; i++) {
            Node onda = linha("M" + (r.nextDouble() * largura) + " " + (yChao + 8 + r.nextDouble() * 10) + " l8 0",
                    "#90caf9", 1);
            fundo.getChildren().add(onda);
            piscar(onda, 700 + r.nextInt(700), 0.8, 0.1);
            flutuar(onda, 1800 + r.nextInt(800), 6, 0);
        }
        // Ponte de pedra dos dois lados da torre
        ponteDePedra(0, xTorre - 12, yBase + 8, t);
        ponteDePedra(xTorre + lTorre + 12, largura, yBase + 8, t);
        for (int andar = 1; andar <= andares; andar++) {
            if (r.nextInt(3) == 0) {
                Node musgo = elipse(xTorre + 10 + r.nextDouble() * (lTorre - 20), yAndar(andar) + 3,
                        8 + r.nextDouble() * 8, 2.5, "#558b2f");
                musgo.setOpacity(0.7);
                parede.getChildren().add(musgo);
            }
        }
        for (int andar = 2; andar <= andares; andar += 3) {
            lanterna(xTorre + lTorre - 11, yAndar(andar) + 4);
        }
        for (int andar = 1; andar <= andares; andar += 4) {
            Node mancha = linha("M" + (xTorre + 24 + r.nextDouble() * 80) + " " + (yAndar(andar) + 2)
                    + " l0 " + (alturaAndar - 6), "#0000002a", 4);
            parede.getChildren().add(mancha);
        }
    }

    // Zona 7 · Cripta Gelada: montanhas com neve, pingentes de gelo e neve

    /**
     * Constrói o cenário da cripta gelada com picos nevados, pinheiros, pingentes
     * de gelo, geada nas janelas e queda contínua de neve.
     *
     * @param t tema visual associado à zona
     */
    private void cripta(TemaZona t) {
        montanhas("M0 430 L30 380 L60 410 L95 360 L130 405 L170 370 L205 400 L230 385", t);
        // Neve nos picos
        fundo.getChildren().addAll(
                caminho("M22 390 L30 380 L38 390 L33 388 L30 392 L26 388 Z", "#ffffff"),
                caminho("M84 374 L95 360 L106 374 L100 371 L95 376 L90 371 Z", "#ffffff"),
                caminho("M160 383 L170 370 L180 383 L175 380 L170 385 L165 380 Z", "#ffffff"),
                caminho("M222 391 L230 385 L230 393 Z", "#ffffff"));
        pinheiro(14, yChao, 40);
        pinheiro(214, yChao, 36);
        pinheiro(28, yChao, 26);
        // Pingentes de gelo por baixo das varandas
        for (int andar = 1; andar <= andares; andar++) {
            double y = yAndar(andar) + 2;
            StringBuilder d = new StringBuilder();
            for (double x = xTorre + 4 + r.nextDouble() * 8; x < xTorre + lTorre - 4; x += 9 + r.nextDouble() * 12) {
                double comp = 3 + r.nextDouble() * 6;
                d.append("M").append(x).append(" ").append(y).append(" l2 ").append(comp).append(" l2 ")
                        .append(-comp).append(" Z ");
            }
            parede.getChildren().add(caminho(d.toString(), "#e1f5fe"));
        }
        // Geada nas janelas
        for (int andar = 1; andar <= andares; andar++) {
            Node geada = circulo(xTorre + lTorre - 30 + r.nextDouble() * 4, yAndar(andar) + alturaAndar * 0.7, 4,
                    "#ffffff");
            geada.setOpacity(0.35);
            parede.getChildren().add(geada);
        }
        // Neve a cair
        for (int i = 0; i < 34; i++) {
            Node floco = circulo(r.nextDouble() * largura, -6, 0.8 + r.nextDouble() * 1.4, "#ffffff");
            floco.setOpacity(0.5 + r.nextDouble() * 0.5);
            frente.getChildren().add(floco);
            cairSempre(floco, 6000 + r.nextInt(5000), r.nextDouble() * 30 - 15, altura + 12);
        }
    }

    // Zona 8 · Forja de Lava: vulcão, poças de lava, fendas a brilhar e brasas

    // Zona 9 · Torre do Trovão: nuvens, chuva, relâmpagos e runas

    // Zona 10 · Covil do Dragão: rochas afiadas, ouro e marcas de garras

    /**
     * Constrói o cenário do covil do dragão com serra rochosa, montes de ouro,
     * marcas de garras, queimaduras, moedas e caveiras.
     *
     * @param t tema visual associado à zona
     */
    private void covil(TemaZona t) {
        montanhas("M0 420 L18 372 L32 405 L52 352 L70 400 L100 342 L125 395 L150 356 L175 400 L200 346 L215 390 "
                + "L230 362", t);
        // Montes de ouro dos dois lados
        monteDeOuro(16, yChao + 2, 22);
        monteDeOuro(214, yChao + 2, 24);
        for (int andar = 2; andar <= andares; andar += 3) {
            garras(xTorre + 24 + r.nextDouble() * 60, yAndar(andar) + 6);
        }
        for (int andar = 1; andar <= andares; andar++) {
            if (r.nextInt(2) == 0) {
                Node queimado = elipse(xTorre + 20 + r.nextDouble() * (lTorre - 40), yAndar(andar) + alturaAndar * 0.6,
                        10, 6, "#00000033");
                parede.getChildren().add(queimado);
            }
        }
        for (int andar = 1; andar <= andares; andar += 2) {
            double x = xTorre + lTorre - 16;
            double y = yAndar(andar) + alturaAndar - 3;
            parede.getChildren().addAll(circulo(x, y, 2.2, "#ffca28"), circulo(x + 4, y, 2.2, "#ffb300"),
                    circulo(x + 2, y - 2.5, 2.2, "#ffd54f"));
        }
        for (int andar = 3; andar <= andares; andar += 4) {
            caveira(xTorre + lTorre - 11, yAndar(andar) + alturaAndar * 0.45, 1);
        }
    }

    // Peças de desenho

    /**
     * Calcula a coordenada Y do topo de um andar a partir da base da torre.
     *
     * @param andar número do andar (a partir de {@code 1})
     * @return coordenada Y do topo do andar
     */
    private double yAndar(int andar) {
        return yBase - andar * alturaAndar;
    }

    /**
     * Fecha o perfil de montanhas até ao solo e adiciona-o à camada de fundo.
     *
     * @param cumes sequência de comandos SVG que define o contorno superior das montanhas
     * @param t     tema visual que fornece a cor das montanhas
     */
    private void montanhas(String cumes, TemaZona t) {
        fundo.getChildren().add(caminho(cumes + " L" + largura + " " + yChao + " L0 " + yChao + " Z", t.getMontanhas()));
    }

    /**
     * Desenha uma trepadeira de hera com folhas alternadas ao longo da parede.
     *
     * @param x           coordenada X base da trepadeira
     * @param comprimento altura total da trepadeira em píxeis
     */
    private void hera(double x, double comprimento) {
        parede.getChildren().add(linha("M" + x + " " + yBase + " C" + (x + 8) + " " + (yBase - comprimento * 0.3) + " "
                + (x - 4) + " " + (yBase - comprimento * 0.6) + " " + (x + 6) + " " + (yBase - comprimento), "#2e7d32", 2));
        for (double d = 10; d < comprimento; d += 17) {
            double dx = ((int) d / 17) % 2 == 0 ? 2 : 6;
            parede.getChildren().add(elipse(x + dx, yBase - d, 4.5, 3, d % 34 < 17 ? "#43a047" : "#388e3c"));
        }
    }

    /**
     * Desenha uma corrente pendente composta por vários elos e uma argola final.
     *
     * @param x    coordenada X central da corrente
     * @param y    coordenada Y inicial do topo da corrente
     * @param elos número de elos da corrente
     */
    private void corrente(double x, double y, int elos) {
        for (int i = 0; i < elos; i++) {
            Ellipse elo = new Ellipse(x, y + i * 4, i % 2 == 0 ? 1.6 : 1, 2.4);
            elo.setFill(null);
            elo.setStroke(Color.web("#9e9e9e"));
            elo.setStrokeWidth(1);
            parede.getChildren().add(elo);
        }
        Ellipse argola = new Ellipse(x, y + elos * 4 + 2, 3.2, 2.6);
        argola.setFill(null);
        argola.setStroke(Color.web("#bdbdbd"));
        argola.setStrokeWidth(1.4);
        parede.getChildren().add(argola);
    }

    /**
     * Desenha uma caveira estilizada na camada de parede com a escala indicada.
     *
     * @param x      coordenada X central da caveira
     * @param y      coordenada Y central da caveira
     * @param escala fator de escala aplicado às dimensões da caveira
     */
    private void caveira(double x, double y, double escala) {
        double s = escala;
        parede.getChildren().addAll(
                circulo(x, y, 4.5 * s, "#efe6d2"),
                retangulo(x - 2.6 * s, y + 2.5 * s, 5.2 * s, 3 * s, 1, "#efe6d2"),
                circulo(x - 1.7 * s, y - 0.3 * s, 1.3 * s, "#2b2117"),
                circulo(x + 1.7 * s, y - 0.3 * s, 1.3 * s, "#2b2117"));
    }

    /**
     * Desenha um escudo com contorno e rebite central.
     *
     * @param x   coordenada X central do escudo
     * @param y   coordenada Y central do escudo
     * @param cor cor de preenchimento principal do escudo
     */
    private void escudo(double x, double y, String cor) {
        parede.getChildren().addAll(
                caminho("M" + (x - 6) + " " + (y - 7) + " l12 0 l0 6 q0 6 -6 9 q-6 -3 -6 -9 Z", cor),
                linha("M" + (x - 6) + " " + (y - 7) + " l12 0 l0 6 q0 6 -6 9 q-6 -3 -6 -9 Z", "#cfd8dc", 1),
                circulo(x, y - 1.5, 1.6, "#cfd8dc"));
    }

    /**
     * Desenha uma vela com chama e halo luminoso em animação de cintilação.
     *
     * @param x coordenada X central da vela
     * @param y coordenada Y da base da vela
     */
    private void vela(double x, double y) {
        parede.getChildren().add(retangulo(x - 2, y - 7, 4, 8, 1, "#fff8e1"));
        Node chama = elipse(x, y - 9.5, 1.6, 2.8, "#ffb300");
        Node luz = circulo(x, y - 9, 7, "#ffb30033");
        parede.getChildren().addAll(luz, chama);
        piscar(chama, 220 + r.nextInt(150), 1, 0.6);
        piscar(luz, 500, 1, 0.5);
    }

    /**
     * Cria um grupo gráfico que representa um livro aberto com capa, páginas e
     * linhas de texto.
     *
     * @param x   coordenada X central do livro
     * @param y   coordenada Y central do livro
     * @param cor cor da capa do livro
     * @return grupo JavaFX com o desenho do livro aberto
     */
    private Group livroAberto(double x, double y, String cor) {
        return new Group(
                caminho("M" + x + " " + y + " l-8 -3 l0 8 l8 3 Z", cor),
                caminho("M" + x + " " + y + " l8 -3 l0 8 l-8 3 Z", cor),
                linha("M" + (x - 6) + " " + (y - 1) + " l5 2 M" + (x + 6) + " " + (y - 1) + " l-5 2", "#fff8e1", 0.8));
    }

    /**
     * Cria partículas cintilantes nas margens laterais da torre no grupo indicado.
     *
     * @param quantidade número de partículas a gerar
     * @param cor        cor das partículas
     * @param onde       grupo JavaFX onde as partículas serão adicionadas
     */
    private void brilhos(int quantidade, String cor, Group onde) {
        for (int i = 0; i < quantidade; i++) {
            double x = r.nextBoolean() ? r.nextDouble() * (xTorre - 6) : xTorre + lTorre + 26 + r.nextDouble() * 12;
            Node b = circulo(x, 100 + r.nextDouble() * 330, 1 + r.nextDouble(), cor);
            onde.getChildren().add(b);
            piscar(b, 500 + r.nextInt(900), 1, 0);
        }
    }

    /**
     * Espalha pequenas flores coloridas na camada de fundo dentro do intervalo
     * horizontal especificado.
     *
     * @param y   coordenada Y base das flores
     * @param de  limite horizontal esquerdo
     * @param ate limite horizontal direito
     */
    private void flores(double y, double de, double ate) {
        String[] cores = {"#f06292", "#fff176", "#ba68c8", "#ffffff", "#ff8a65"};
        for (double x = de + 3; x < ate; x += 7 + r.nextDouble() * 6) {
            fundo.getChildren().add(circulo(x, y + r.nextDouble() * 8, 1.5, cores[r.nextInt(cores.length)]));
        }
    }

    /**
     * Desenha um segmento de ponte em pedra com parapeito, realce superior e
     * pilar de suporte até ao solo.
     *
     * @param de  coordenada X inicial da ponte
     * @param ate coordenada X final da ponte
     * @param y   coordenada Y do tabuleiro da ponte
     * @param t   tema visual que fornece as cores da pedra, luz e sombra
     */
    private void ponteDePedra(double de, double ate, double y, TemaZona t) {
        double l = ate - de;
        fundo.getChildren().addAll(
                retangulo(de, y, l, 6, 0, t.getPedra()),
                retangulo(de, y, l, 1.2, 0, t.getLuz()),
                retangulo(de + l / 2 - 4, y + 6, 8, yChao + 6 - y - 6, 0, t.getSombra()));
        for (double x = de + 2; x < ate - 2; x += 7) {
            fundo.getChildren().add(retangulo(x, y - 6, 2, 6, 0, t.getPedra()));
        }
    }

    /**
     * Desenha uma lanterna suspensa com vidro iluminado e aura a cintilar na
     * camada de parede.
     *
     * @param x coordenada X central da lanterna
     * @param y coordenada Y do ponto de suspensão
     */
    private void lanterna(double x, double y) {
        parede.getChildren().addAll(linha("M" + x + " " + y + " l0 3", "#5d4037", 1),
                retangulo(x - 3, y + 3, 6, 7, 1.5, "#4e342e"));
        Node luz = retangulo(x - 2, y + 4.5, 4, 4, 1, "#ffcc80");
        Node aura = circulo(x, y + 6.5, 8, "#ffcc8033");
        parede.getChildren().addAll(aura, luz);
        piscar(aura, 700, 1, 0.5);
    }

    /**
     * Desenha um pinheiro com tronco, copa e neve no topo na camada de fundo.
     *
     * @param x coordenada X central do pinheiro
     * @param y coordenada Y da base do tronco no solo
     * @param a altura total do pinheiro
     */
    private void pinheiro(double x, double y, double a) {
        fundo.getChildren().addAll(
                retangulo(x - 1.5, y - a * 0.2, 3, a * 0.2, 0, "#3e2723"),
                caminho("M" + x + " " + (y - a) + " L" + (x + a * 0.3) + " " + (y - a * 0.2) + " L" + (x - a * 0.3)
                        + " " + (y - a * 0.2) + " Z", "#1b4332"),
                caminho("M" + x + " " + (y - a) + " L" + (x + a * 0.14) + " " + (y - a * 0.62) + " L" + (x - a * 0.14)
                        + " " + (y - a * 0.62) + " Z", "#ffffff"));
    }

    /**
     * Desenha um monte de ouro com moedas e pontos de brilho cintilantes na
     * camada de fundo.
     *
     * @param x coordenada X central do monte
     * @param y coordenada Y da base do monte
     * @param l raio horizontal base do monte
     */
    private void monteDeOuro(double x, double y, double l) {
        fundo.getChildren().add(caminho("M" + (x - l) + " " + y + " Q" + x + " " + (y - l * 0.9) + " " + (x + l) + " " + y
                + " Z", "#ffb300"));
        for (int i = 0; i < 9; i++) {
            double dx = (r.nextDouble() - 0.5) * l * 1.4;
            double dy = -r.nextDouble() * l * 0.35;
            fundo.getChildren().add(circulo(x + dx, y + dy - 2, 2, r.nextBoolean() ? "#ffd54f" : "#ffca28"));
        }
        for (int i = 0; i < 3; i++) {
            Node brilho = circulo(x + (r.nextDouble() - 0.5) * l, y - r.nextDouble() * l * 0.4 - 3, 1.2, "#ffffff");
            fundo.getChildren().add(brilho);
            piscar(brilho, 500 + r.nextInt(700), 1, 0);
        }
    }

    /**
     * Desenha três riscos diagonais paralelos simulando marcas de garras na parede.
     *
     * @param x coordenada X inicial do primeiro risco
     * @param y coordenada Y inicial do primeiro risco
     */
    private void garras(double x, double y) {
        parede.getChildren().add(linha("M" + x + " " + y + " l10 16 M" + (x + 5) + " " + (y - 1) + " l10 16 M"
                + (x + 10) + " " + (y - 2) + " l10 16", "#00000066", 1.8));
    }

    // Animações

    /**
     * Cria uma transição de opacidade configurada entre {@code de} e {@code ate}.
     *
     * @param n   nó gráfico alvo da transição
     * @param ms  duração da transição em milissegundos
     * @param de  opacidade inicial (entre {@code 0.0} e {@code 1.0})
     * @param ate opacidade final (entre {@code 0.0} e {@code 1.0})
     * @return instância configurada de {@link FadeTransition}
     */
    private FadeTransition fade(Node n, double ms, double de, double ate) {
        FadeTransition f = new FadeTransition(Duration.millis(ms), n);
        f.setFromValue(de);
        f.setToValue(ate);
        return f;
    }

    /**
     * Regista uma animação contínua e alternada de opacidade com ponto de
     * início desfasado aleatoriamente.
     *
     * @param n   nó gráfico a animar
     * @param ms  duração de cada ciclo em milissegundos
     * @param de  opacidade inicial
     * @param ate opacidade final
     */
    private void piscar(Node n, double ms, double de, double ate) {
        FadeTransition f = fade(n, ms, de, ate);
        f.setAutoReverse(true);
        f.setCycleCount(Animation.INDEFINITE);
        animacoes.add(f);
        inicios.put(f, Duration.millis(r.nextDouble() * ms));
    }

    /**
     * Regista um movimento contínuo de vaivém nos eixos X e Y para o nó indicado.
     *
     * @param n  nó gráfico a animar
     * @param ms duração de cada deslocamento em milissegundos
     * @param dx deslocamento relativo em X
     * @param dy deslocamento relativo em Y
     */
    private void flutuar(Node n, double ms, double dx, double dy) {
        TranslateTransition t = new TranslateTransition(Duration.millis(ms), n);
        t.setByX(dx);
        t.setByY(dy);
        t.setAutoReverse(true);
        t.setCycleCount(Animation.INDEFINITE);
        animacoes.add(t);
    }

    /**
     * Regista um movimento contínuo de queda/deslocamento com início desfasado.
     *
     * @param n  nó gráfico a animar
     * @param ms duração de um ciclo completo em milissegundos
     * @param dx deslocamento horizontal total do ciclo
     * @param dy deslocamento vertical total do ciclo
     */
    private void cairSempre(Node n, double ms, double dx, double dy) {
        TranslateTransition t = new TranslateTransition(Duration.millis(ms), n);
        t.setByX(dx);
        t.setByY(dy);
        t.setCycleCount(Animation.INDEFINITE);
        animacoes.add(t);
        inicios.put(t, Duration.millis(r.nextDouble() * ms));
    }
}