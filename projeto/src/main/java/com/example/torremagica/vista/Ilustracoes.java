package com.example.torremagica.vista;

// Classes do modelo para cartas, tipos e heróis
import com.example.torremagica.modelo.cartas.Carta;
import com.example.torremagica.modelo.cartas.TipoCarta;
import com.example.torremagica.modelo.herois.TipoHeroi;
// Grupos, nós e escala vetorial do JavaFX
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.transform.Scale;

import java.util.ArrayList;
import java.util.List;

// Funções auxiliares de formas geométricas da vista
import static com.example.torremagica.vista.Formas.caminho;
import static com.example.torremagica.vista.Formas.circulo;
import static com.example.torremagica.vista.Formas.elipse;
import static com.example.torremagica.vista.Formas.linha;
import static com.example.torremagica.vista.Formas.retangulo;

/**
 * Classe utilitária final que gera ilustrações vetoriais em grelha base de
 * {@value #GRELHA}x{@value #GRELHA} para cartas, heróis, personagens,
 * cenários de acampamento e ícones da Torre Mágica, escalando-os
 * proporcionalmente para as dimensões pretendidas dentro de um contentor
 * exterior animável.
 */
public final class Ilustracoes {

    /** Dimensão base (largura e altura em unidades da grelha) antes da escala. */
    public static final double GRELHA = 120;

    /**
     * Construtor privado para impedir a instanciação da classe utilitária.
     */
    private Ilustracoes() {
        // Classe utilitária: não deve ser instanciada.
    }

    /**
     * Cria a ilustração correspondente à {@link Carta} indicada, escalada para o
     * {@code tamanho} pedido.
     *
     * @param carta   carta a ilustrar
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração escalada
     */
    public static Group paraCarta(Carta carta, double tamanho) {
        return porNome(carta.getNome(), carta.getTipo(), tamanho);
    }

    /**
     * Seleciona o desenho vetorial pelo {@code nome} da carta, recorrendo ao
     * {@link TipoCarta} como alternativa quando não existe ilustração específica
     * para esse nome.
     *
     * @param nome    nome da carta ou entidade a desenhar
     * @param tipo    tipo da carta usado como fallback
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração escalada
     */
    public static Group porNome(String nome, TipoCarta tipo, double tamanho) {
        List<Node> f = new ArrayList<>();
        switch (nome) {
            case "Goblin da Torre" -> goblin(f);
            case "Esqueleto" -> esqueleto(f);
            case "Orc Guardião" -> orc(f);
            case "Feiticeiro Sombrio" -> feiticeiro(f);
            case "Dragão Ancião" -> dragao(f);
            case "Bolsa de Moedas" -> bolsa(f);
            case "Baú de Ouro" -> bau(f);
            case "Gema Preciosa" -> gema(f);
            case "Chão Falso" -> chaoFalso(f);
            case "Dardos Envenenados" -> dardos(f);
            case "Poção Pequena" -> pocaoPequena(f);
            case "Elixir Mágico" -> elixir(f);
            case "Troll da Ponte" -> troll(f);
            case "Fada Madrinha" -> fada(f);
            case "Portal Mágico" -> portal(f);
            case "Esfinge" -> esfinge(f);
            case "Fogueira" -> fogueira(f);
            default -> desenhoPorTipo(tipo, f);
        }
        return montar(f, tamanho);
    }

    /**
     * Cria a ilustração específica de cada {@link TipoHeroi}, escalada para o
     * {@code tamanho} pretendido.
     *
     * @param tipo    tipo de herói a ilustrar
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração do herói
     */
    public static Group heroi(TipoHeroi tipo, double tamanho) {
        List<Node> f = new ArrayList<>();
        switch (tipo) {
            case ARQUEIRA -> arqueira(f);
            case MAGO -> mago(f);
            case APRENDIZ -> aprendiz(f);
            default -> heroi(f);
        }
        return montar(f, tamanho);
    }

    /**
     * Cria uma ilustração genérica representativa do {@link TipoCarta} indicado.
     *
     * @param tipo    tipo de carta a ilustrar
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração genérica do tipo
     */
    public static Group porTipo(TipoCarta tipo, double tamanho) {
        List<Node> f = new ArrayList<>();
        desenhoPorTipo(tipo, f);
        return montar(f, tamanho);
    }

    /**
     * Cria a ilustração padrão do herói (Cavaleiro), escalada para o
     * {@code tamanho} indicado.
     *
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração do cavaleiro
     */
    public static Group heroi(double tamanho) {
        List<Node> f = new ArrayList<>();
        heroi(f);
        return montar(f, tamanho);
    }

    /**
     * Cria a ilustração da princesa no topo da torre, escalada para o
     * {@code tamanho} indicado.
     *
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração da princesa
     */
    public static Group princesa(double tamanho) {
        List<Node> f = new ArrayList<>();
        princesa(f);
        return montar(f, tamanho);
    }

    /**
     * Cria um coração decorativo com brilho, escalado para o {@code tamanho}
     * indicado.
     *
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração do coração
     */
    public static Group coracao(double tamanho) {
        List<Node> f = new ArrayList<>();
        f.add(caminho("M60 104 C30 82 10 64 10 42 C10 24 24 14 38 14 C48 14 56 20 60 28 "
                + "C64 20 72 14 82 14 C96 14 110 24 110 42 C110 64 90 82 60 104 Z", "#ff4d6d"));
        f.add(elipse(38, 38, 10, 7, "#ff8fa3"));
        return montar(f, tamanho);
    }

    /**
     * Cria uma flecha apontada para a direita, escalada para o {@code tamanho}
     * indicado.
     *
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração da flecha
     */
    public static Group flecha(double tamanho) {
        List<Node> f = new ArrayList<>();
        f.add(linha("M10 60 L96 60", "#d7ccc8", 6));
        f.add(caminho("M92 48 L116 60 L92 72 Z", "#9e9e9e"));
        f.add(caminho("M10 60 L0 46 L20 46 L30 60 L20 74 L0 74 Z", "#7cb342"));
        return montar(f, tamanho);
    }

    /**
     * Cria a ilustração do dragão, escalada para o {@code tamanho} indicado.
     *
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração do dragão
     */
    public static Group dragao(double tamanho) {
        List<Node> f = new ArrayList<>();
        dragao(f);
        return montar(f, tamanho);
    }

    /**
     * Cria a ilustração de chama/labareda, escalada para o {@code tamanho}
     * indicado.
     *
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração da chama
     */
    public static Group fogo(double tamanho) {
        List<Node> f = new ArrayList<>();
        fogo(f);
        return montar(f, tamanho);
    }

    /**
     * Agrupa as formas vetoriais, aplica a escala proporcional para o
     * {@code tamanho} pretendido e devolve-as num contentor exterior sem escala
     * para facilitar animações independentes.
     *
     * @param formas  lista de nós gráficos que compõem o desenho na grelha base
     * @param tamanho dimensão final desejada em píxeis
     * @return grupo exterior que envolve o desenho escalado
     */
    private static Group montar(List<Node> formas, double tamanho) {
        Group desenho = new Group(formas);
        double escala = tamanho / GRELHA;
        desenho.getTransforms().add(new Scale(escala, escala, 0, 0));
        return new Group(desenho);
    }

    /**
     * Preenche a lista de formas com um desenho base associado ao
     * {@link TipoCarta} indicado.
     *
     * @param tipo tipo da carta a representar
     * @param f    lista de nós onde as formas serão adicionadas
     */
    private static void desenhoPorTipo(TipoCarta tipo, List<Node> f) {
        switch (tipo) {
            case MONSTRO -> goblin(f);
            case TESOURO -> bau(f);
            case ARMADILHA -> chaoFalso(f);
            case POCAO -> pocaoPequena(f);
            case MAGIA -> portal(f);
            case ENIGMA -> esfinge(f);
            case DESCANSO -> fogueira(f);
        }
    }

    // Monstros

    /**
     * Adiciona as formas vetoriais do Goblin da Torre à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void goblin(List<Node> f) {
        f.add(caminho("M34 52 L2 30 L36 68 Z", "#4e8f2e"));
        f.add(caminho("M86 52 L118 30 L84 68 Z", "#4e8f2e"));
        f.add(elipse(60, 62, 32, 30, "#6bb33f"));
        f.add(elipse(47, 55, 8, 9, "#ffe066"));
        f.add(elipse(73, 55, 8, 9, "#ffe066"));
        f.add(circulo(48, 57, 3.5, "#1a1a1a"));
        f.add(circulo(72, 57, 3.5, "#1a1a1a"));
        f.add(linha("M36 43 L54 49 M84 43 L66 49", "#2d5a18", 4));
        f.add(elipse(60, 66, 4, 3, "#4e8f2e"));
        f.add(caminho("M42 74 Q60 92 78 74 Z", "#3a1a1a"));
        f.add(caminho("M48 75 L52 81 L55 76 Z M65 76 L68 81 L72 75 Z", "#ffffff"));
    }

    /**
     * Adiciona as formas vetoriais do Esqueleto à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void esqueleto(List<Node> f) {
        f.add(caminho("M60 16 C30 16 20 42 25 62 C27 72 35 77 40 79 L40 96 L80 96 L80 79 "
                + "C85 77 93 72 95 62 C100 42 90 16 60 16 Z", "#ece6d6"));
        f.add(elipse(46, 56, 10, 11, "#1d1633"));
        f.add(elipse(74, 56, 10, 11, "#1d1633"));
        f.add(circulo(46, 57, 3.5, "#ff4d4d"));
        f.add(circulo(74, 57, 3.5, "#ff4d4d"));
        f.add(caminho("M60 65 L54 77 L66 77 Z", "#1d1633"));
        f.add(linha("M40 86 L80 86 M48 82 L48 96 M56 82 L56 96 M64 82 L64 96 M72 82 L72 96", "#9a9384", 2));
        f.add(linha("M60 18 L55 30 L62 36", "#9a9384", 2));
    }

    /**
     * Adiciona as formas vetoriais do Orc Guardião à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void orc(List<Node> f) {
        f.add(caminho("M48 32 L52 12 L58 30 L62 8 L66 30 L72 14 L74 32 Z", "#1a1a1a"));
        f.add(caminho("M30 54 L12 46 L30 70 Z", "#355c2c"));
        f.add(caminho("M90 54 L108 46 L90 70 Z", "#355c2c"));
        f.add(retangulo(28, 28, 64, 70, 34, "#3f6b35"));
        f.add(retangulo(32, 44, 56, 9, 8, "#2b4a24"));
        f.add(circulo(46, 60, 5, "#ff3b3b"));
        f.add(circulo(74, 60, 5, "#ff3b3b"));
        f.add(elipse(60, 70, 6, 4, "#2b4a24"));
        f.add(retangulo(40, 78, 40, 11, 8, "#1a1a1a"));
        f.add(caminho("M43 84 L47 66 L52 84 Z M68 84 L73 66 L77 84 Z", "#f5f0dc"));
    }

    /**
     * Adiciona as formas vetoriais do Feiticeiro Sombrio com cajado mágico à
     * lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void feiticeiro(List<Node> f) {
        f.add(caminho("M60 8 C78 30 92 62 98 104 L22 104 C28 62 42 30 60 8 Z", "#4b2a7a"));
        f.add(caminho("M60 8 C70 30 76 60 78 104 L60 104 Z", "#3a1f60"));
        f.add(elipse(60, 62, 18, 20, "#120a1f"));
        f.add(elipse(53, 60, 4.5, 2.5, "#7df9ff"));
        f.add(elipse(67, 60, 4.5, 2.5, "#7df9ff"));
        f.add(caminho("M40 86 l2 4 l4 1 l-3 3 l1 4 l-4 -2 l-4 2 l1 -4 l-3 -3 l4 -1 Z", "#f4d35e"));
        f.add(caminho("M70 92 l1.5 3 l3 1 l-2 2 l1 3 l-3.5 -1.5 l-3.5 1.5 l1 -3 l-2 -2 l3 -1 Z", "#f4d35e"));
        f.add(retangulo(101, 30, 5, 82, 3, "#7a5230"));
        f.add(circulo(103.5, 25, 10, "#b26bff"));
        f.add(circulo(100.5, 22, 3.5, "#f0d9ff"));
    }

    /**
     * Adiciona as formas vetoriais do Dragão Ancião (asas, cauda, corpo e
     * cabeça) à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void dragao(List<Node> f) {
        f.add(caminho("M50 60 L6 18 L15 44 L2 50 L17 63 L8 76 L46 74 Z", "#8e1b1b"));
        f.add(caminho("M70 60 L114 18 L105 44 L118 50 L103 63 L112 76 L74 74 Z", "#8e1b1b"));
        f.add(linha("M50 60 L6 18 M48 66 L2 50 M46 72 L8 76 M70 60 L114 18 M72 66 L118 50 M74 72 L112 76",
                "#5e1010", 2));
        f.add(caminho("M72 100 C96 104 106 92 100 80 L110 74 L104 88 C106 100 94 112 68 110 Z", "#b22222"));
        f.add(elipse(60, 86, 22, 24, "#c0392b"));
        f.add(elipse(60, 92, 13, 16, "#f4b183"));
        f.add(linha("M50 86 L70 86 M49 94 L71 94 M51 102 L69 102", "#d98c5f", 2));
        f.add(elipse(48, 108, 9, 4, "#8e1b1b"));
        f.add(elipse(72, 108, 9, 4, "#8e1b1b"));
        f.add(caminho("M48 38 L38 14 L55 32 Z M72 38 L82 14 L65 32 Z", "#f5e6c8"));
        f.add(elipse(60, 47, 17, 15, "#c0392b"));
        f.add(elipse(60, 57, 11, 8, "#d24a3a"));
        f.add(elipse(52, 45, 4.5, 3.5, "#ffd400"));
        f.add(elipse(68, 45, 4.5, 3.5, "#ffd400"));
        f.add(retangulo(51.2, 42, 1.6, 6, 1, "#1a1a1a"));
        f.add(retangulo(67.2, 42, 1.6, 6, 1, "#1a1a1a"));
        f.add(linha("M45 39 L56 42 M75 39 L64 42", "#5e1010", 2.5));
        f.add(circulo(56, 58, 1.8, "#5e1010"));
        f.add(circulo(64, 58, 1.8, "#5e1010"));
    }

    /**
     * Adiciona as formas vetoriais de uma chama em camadas de laranja, amarelo e
     * branco à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void fogo(List<Node> f) {
        f.add(caminho("M60 4 C80 30 100 50 92 80 C86 104 70 116 60 116 C50 116 34 104 28 80 "
                + "C20 50 40 30 60 4 Z", "#ff6d00"));
        f.add(caminho("M60 34 C72 52 82 66 78 86 C74 102 66 110 60 110 C54 110 46 102 42 86 "
                + "C38 66 48 52 60 34 Z", "#ffab00"));
        f.add(caminho("M60 62 C66 74 70 82 68 94 C66 102 63 106 60 106 C57 106 54 102 52 94 "
                + "C50 82 54 74 60 62 Z", "#fff59d"));
    }

    // Herói

    /**
     * Adiciona as formas vetoriais do herói Cavaleiro (armadura, escudo, espada
     * e elmo) à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void heroi(List<Node> f) {
        f.add(caminho("M42 52 L28 110 L92 110 L78 52 Z", "#c0392b"));
        f.add(retangulo(46, 96, 11, 16, 4, "#78909c"));
        f.add(retangulo(63, 96, 11, 16, 4, "#78909c"));
        f.add(retangulo(42, 52, 36, 46, 12, "#b0bec5"));
        f.add(retangulo(42, 80, 36, 6, 0, "#6d4c41"));
        f.add(retangulo(85, 26, 6, 44, 3, "#e0e0e0"));
        f.add(retangulo(79, 68, 18, 5, 3, "#f4d35e"));
        f.add(retangulo(85, 73, 6, 11, 3, "#6d4c41"));
        f.add(caminho("M60 22 C64 8 80 6 86 13 C76 13 69 17 65 24 Z", "#f4d35e"));
        f.add(circulo(60, 38, 17, "#cfd8dc"));
        f.add(retangulo(47, 34, 26, 7, 5, "#37474f"));
        f.add(caminho("M26 58 L50 58 L50 78 C50 89 38 96 38 96 C38 96 26 89 26 78 Z", "#3f51b5"));
        f.add(circulo(38, 74, 5, "#f4d35e"));
    }

    // Outras personagens

    /**
     * Adiciona as formas vetoriais do Aprendiz à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void aprendiz(List<Node> f) {
        f.add(retangulo(47, 94, 11, 18, 4, "#4e342e"));
        f.add(retangulo(62, 94, 11, 18, 4, "#4e342e"));
        f.add(caminho("M42 52 L36 98 L84 98 L78 52 Z", "#8d6e63"));
        f.add(retangulo(42, 76, 36, 6, 0, "#5d4037"));
        f.add(circulo(60, 79, 3.5, "#c9a227"));
        f.add(retangulo(26, 58, 18, 7, 4, "#ffd7b5"));
        f.add(retangulo(76, 58, 16, 7, 4, "#ffd7b5"));
        f.add(retangulo(88, 34, 6, 40, 2, "#a1887f"));
        f.add(retangulo(82, 66, 18, 5, 2, "#6d4c41"));
        f.add(circulo(60, 38, 14, "#ffd7b5"));
        f.add(caminho("M45 34 C46 16 74 16 75 34 C68 28 52 28 45 34 Z", "#a1887f"));
        f.add(caminho("M74 30 C84 28 90 36 86 44 C84 38 80 34 74 34 Z", "#a1887f"));
        f.add(circulo(55, 40, 1.8, "#3b2a1a"));
        f.add(circulo(65, 40, 1.8, "#3b2a1a"));
        f.add(linha("M55 46 Q60 50 65 46", "#c0392b", 1.4));
        f.add(circulo(51, 45, 2.5, "#ffab91"));
        f.add(circulo(69, 45, 2.5, "#ffab91"));
    }

    /**
     * Cria a ilustração de um acampamento com tenda e fogueira, escalada para o
     * {@code tamanho} indicado.
     *
     * @param tamanho dimensão alvo (em píxeis) após aplicação da escala
     * @return grupo JavaFX contendo a ilustração do acampamento
     */
    public static Group acampamento(double tamanho) {
        List<Node> f = new ArrayList<>();
        f.add(caminho("M14 98 L48 30 L82 98 Z", "#c62828"));
        f.add(caminho("M48 30 L60 98 L82 98 Z", "#8e1b1b"));
        f.add(caminho("M40 98 L48 64 L56 98 Z", "#3e2723"));
        f.add(retangulo(46, 22, 4, 12, 1, "#6d4c41"));
        f.add(caminho("M50 22 L64 26 L50 30 Z", "#f4d35e"));
        f.add(retangulo(78, 96, 30, 6, 3, "#5d4037"));
        f.add(caminho("M82 96 C80 84 88 78 92 68 C96 78 106 84 104 96 Z", "#ff7043"));
        f.add(caminho("M87 96 C86 88 92 84 93 76 C96 84 100 88 99 96 Z", "#ffca28"));
        f.add(retangulo(4, 100, 112, 6, 3, "#33691e"));
        return montar(f, tamanho);
    }

    /**
     * Adiciona as formas vetoriais da Arqueira (aljava, arco e flecha) à lista
     * indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void arqueira(List<Node> f) {
        f.add(caminho("M42 52 L30 110 L90 110 L78 52 Z", "#2e7d32"));
        f.add(retangulo(70, 30, 10, 34, 4, "#8d6e63"));
        f.add(caminho("M71 30 L74 20 L77 30 Z M75 30 L78 18 L81 30 Z", "#e53935"));
        f.add(retangulo(47, 96, 10, 16, 4, "#5d4037"));
        f.add(retangulo(63, 96, 10, 16, 4, "#5d4037"));
        f.add(retangulo(43, 52, 34, 46, 12, "#689f38"));
        f.add(retangulo(43, 80, 34, 5, 0, "#5d4037"));
        f.add(caminho("M44 36 C44 18 76 18 76 36 L79 64 L70 58 L68 42 L52 42 L50 58 L41 64 Z", "#ff7043"));
        f.add(circulo(60, 38, 13, "#ffd7b5"));
        f.add(caminho("M43 37 C42 12 78 12 77 37 C71 26 49 26 43 37 Z", "#33691e"));
        f.add(circulo(55, 39, 1.8, "#3b2a1a"));
        f.add(circulo(65, 39, 1.8, "#3b2a1a"));
        f.add(linha("M56 44 Q60 47 64 44", "#c0392b", 1.4));
        f.add(retangulo(24, 63, 22, 7, 4, "#ffd7b5"));
        f.add(linha("M26 38 Q6 72 26 108", "#8d6e63", 4));
        f.add(linha("M26 38 L26 108", "#eeeeee", 1));
    }

    /**
     * Adiciona as formas vetoriais do Mago (chapéu pontiagudo, barba e cajado
     * cristalino) à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void mago(List<Node> f) {
        f.add(caminho("M60 44 L28 112 L92 112 Z", "#3949ab"));
        f.add(caminho("M60 58 L50 112 L70 112 Z", "#5c6bc0"));
        f.add(caminho("M40 92 l2 4 l4 1 l-3 3 l1 4 l-4 -2 l-4 2 l1 -4 l-3 -3 l4 -1 Z", "#f4d35e"));
        f.add(caminho("M76 82 l1.5 3 l3 1 l-2 2 l1 3 l-3.5 -1.5 l-3.5 1.5 l1 -3 l-2 -2 l3 -1 Z", "#f4d35e"));
        f.add(retangulo(87, 22, 5, 90, 3, "#6d4c41"));
        f.add(circulo(89.5, 18, 9, "#4fc3f7"));
        f.add(circulo(86.5, 15, 3, "#e1f5fe"));
        f.add(circulo(88, 64, 5, "#ffd7b5"));
        f.add(circulo(60, 40, 11, "#ffd7b5"));
        f.add(caminho("M49 42 C49 66 60 80 60 80 C60 80 71 66 71 42 C66 48 54 48 49 42 Z", "#eeeeee"));
        f.add(circulo(56, 38, 1.7, "#3b2a1a"));
        f.add(circulo(64, 38, 1.7, "#3b2a1a"));
        f.add(retangulo(34, 28, 52, 7, 6, "#283593"));
        f.add(caminho("M44 30 L58 0 L76 30 Z", "#303f9f"));
        f.add(caminho("M60 12 l1.5 3 l3 1 l-2 2 l1 3 l-3.5 -1.5 l-3.5 1.5 l1 -3 l-2 -2 l3 -1 Z", "#f4d35e"));
    }

    // Cartas novas

    /**
     * Adiciona as formas vetoriais do Troll da Ponte com clava à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void troll(List<Node> f) {
        f.add(caminho("M92 32 L104 26 L114 76 L102 80 Z", "#795548"));
        f.add(circulo(103, 30, 9, "#6d4c41"));
        f.add(elipse(60, 86, 36, 28, "#6b7d57"));
        f.add(elipse(60, 92, 20, 16, "#8a9c74"));
        f.add(elipse(24, 80, 9, 18, "#6b7d57"));
        f.add(elipse(96, 74, 9, 18, "#6b7d57"));
        f.add(caminho("M36 34 L22 24 L38 46 Z M84 34 L98 24 L82 46 Z", "#7d8f69"));
        f.add(circulo(60, 42, 24, "#7d8f69"));
        f.add(retangulo(42, 32, 36, 6, 4, "#55663f"));
        f.add(circulo(51, 42, 4, "#ffeb3b"));
        f.add(circulo(69, 42, 4, "#ffeb3b"));
        f.add(circulo(51, 42, 1.8, "#1a1a1a"));
        f.add(circulo(69, 42, 1.8, "#1a1a1a"));
        f.add(elipse(60, 52, 7, 5, "#6b7d57"));
        f.add(retangulo(46, 58, 28, 7, 5, "#2a1a1a"));
        f.add(caminho("M48 60 L50 52 L53 60 Z M67 60 L70 52 L72 60 Z", "#f5f0dc"));
        f.add(retangulo(40, 108, 14, 8, 4, "#55663f"));
        f.add(retangulo(66, 108, 14, 8, 4, "#55663f"));
    }

    /**
     * Adiciona as formas vetoriais da Fada Madrinha (asas, varinha e estrela) à
     * lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void fada(List<Node> f) {
        f.add(elipse(40, 48, 20, 28, "#b3e5fccc"));
        f.add(elipse(80, 48, 20, 28, "#b3e5fccc"));
        f.add(elipse(44, 80, 12, 16, "#e1f5fecc"));
        f.add(elipse(76, 80, 12, 16, "#e1f5fecc"));
        f.add(caminho("M60 52 L40 98 L80 98 Z", "#f48fb1"));
        f.add(caminho("M60 56 L52 98 L68 98 Z", "#f8bbd0"));
        f.add(retangulo(55, 98, 4, 10, 2, "#ffd7b5"));
        f.add(retangulo(61, 98, 4, 10, 2, "#ffd7b5"));
        f.add(caminho("M48 36 C46 20 74 20 72 36 C74 46 70 50 68 52 L52 52 C50 50 46 46 48 36 Z", "#ffe082"));
        f.add(circulo(60, 38, 10, "#ffd7b5"));
        f.add(circulo(56, 38, 1.6, "#3b2a1a"));
        f.add(circulo(64, 38, 1.6, "#3b2a1a"));
        f.add(linha("M57 42 Q60 44.5 63 42", "#c0392b", 1.3));
        f.add(linha("M72 64 L96 40", "#fff59d", 3));
        f.add(caminho("M98 30 l3 6 l7 1 l-5 5 l1 7 l-6 -3 l-6 3 l1 -7 l-5 -5 l7 -1 Z", "#f4d35e"));
        f.add(circulo(30, 22, 2.2, "#fff59d"));
        f.add(circulo(90, 66, 2, "#fff59d"));
        f.add(circulo(24, 76, 1.8, "#fff59d"));
    }

    /**
     * Adiciona as formas vetoriais do Portal Mágico (anéis concêntricos e
     * espiral) à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void portal(List<Node> f) {
        f.add(circulo(60, 60, 46, "#4527a0"));
        f.add(circulo(60, 60, 38, "#7c4dff"));
        f.add(circulo(60, 60, 30, "#311b92"));
        f.add(circulo(60, 60, 22, "#651fff"));
        f.add(circulo(60, 60, 13, "#b388ff"));
        f.add(circulo(60, 60, 6, "#ffffff"));
        f.add(linha("M60 60 C72 50 82 64 70 76 C56 90 34 72 42 54 C50 34 86 34 94 60", "#e1bee7", 2.5));
        f.add(circulo(16, 30, 2.5, "#e1bee7"));
        f.add(circulo(104, 92, 2.5, "#e1bee7"));
        f.add(circulo(98, 20, 1.8, "#e1bee7"));
    }

    /**
     * Adiciona as formas vetoriais da Esfinge à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void esfinge(List<Node> f) {
        f.add(elipse(72, 94, 36, 16, "#d4a35a"));
        f.add(linha("M104 90 C116 86 118 72 110 68", "#c49048", 4));
        f.add(retangulo(22, 100, 34, 12, 6, "#c49048"));
        f.add(retangulo(56, 100, 30, 12, 6, "#c49048"));
        f.add(caminho("M34 30 L76 30 L86 78 L24 78 Z", "#1e88e5"));
        f.add(linha("M30 46 L80 46 M27 58 L83 58 M25 70 L85 70", "#f4d35e", 3));
        f.add(retangulo(41, 32, 28, 40, 12, "#d4a35a"));
        f.add(elipse(49, 48, 4, 2.5, "#1d1633"));
        f.add(elipse(61, 48, 4, 2.5, "#1d1633"));
        f.add(linha("M43 46 L53 45 M57 45 L67 46", "#1d1633", 1.5));
        f.add(linha("M52 62 Q55 64 58 62", "#8d5a2b", 1.5));
        f.add(retangulo(50, 70, 10, 10, 3, "#1e88e5"));
        f.add(linha("M90 16 C90 6 104 6 104 16 C104 22 97 22 97 30", "#f4d35e", 3.5));
        f.add(circulo(97, 37, 2.4, "#f4d35e"));
    }

    /**
     * Adiciona as formas vetoriais da Fogueira (chamas, troncos e pedras) à
     * lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void fogueira(List<Node> f) {
        f.add(caminho("M60 18 C76 40 90 56 82 80 C78 94 68 98 60 98 C52 98 42 94 38 80 C30 56 44 40 60 18 Z", "#ff6d00"));
        f.add(caminho("M60 42 C70 56 78 66 74 82 C72 92 66 96 60 96 C54 96 48 92 46 82 C42 66 50 56 60 42 Z", "#ffab00"));
        f.add(caminho("M60 64 C65 72 68 78 66 88 C65 93 62 95 60 95 C58 95 55 93 54 88 C52 78 55 72 60 64 Z", "#fff59d"));
        f.add(caminho("M24 104 L92 88 L96 96 L28 112 Z", "#6d4c41"));
        f.add(caminho("M96 104 L28 88 L24 96 L92 112 Z", "#5d4037"));
        f.add(elipse(18, 108, 8, 5, "#9e9e9e"));
        f.add(elipse(102, 108, 8, 5, "#9e9e9e"));
        f.add(elipse(60, 112, 9, 4, "#8d8d8d"));
    }

    // Princesa

    /**
     * Adiciona as formas vetoriais da princesa (vestido, cabelo dourado e coroa)
     * à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void princesa(List<Node> f) {
        f.add(caminho("M42 32 C36 58 38 80 44 94 L76 94 C82 80 84 58 78 32 Z", "#f4c542"));
        f.add(caminho("M60 58 C48 70 34 96 26 114 L94 114 C86 96 72 70 60 58 Z", "#e84393"));
        f.add(caminho("M60 62 C56 78 52 98 50 114 L70 114 C68 98 64 78 60 62 Z", "#f78fb3"));
        f.add(retangulo(41, 52, 9, 26, 6, "#ffd7b5"));
        f.add(retangulo(70, 52, 9, 26, 6, "#ffd7b5"));
        f.add(retangulo(49, 49, 22, 20, 8, "#e84393"));
        f.add(retangulo(49, 63, 22, 4, 2, "#f4d35e"));
        f.add(retangulo(56, 42, 8, 9, 3, "#ffd7b5"));
        f.add(circulo(60, 34, 13, "#ffd7b5"));
        f.add(caminho("M46 34 C45 19 75 19 74 34 C69 27 51 27 46 34 Z", "#f4c542"));
        f.add(circulo(55, 36, 1.9, "#3b2a1a"));
        f.add(circulo(65, 36, 1.9, "#3b2a1a"));
        f.add(circulo(51.5, 40, 2.3, "#ff9aa2"));
        f.add(circulo(68.5, 40, 2.3, "#ff9aa2"));
        f.add(linha("M56 42 Q60 45 64 42", "#c0392b", 1.5));
        f.add(caminho("M48 24 L50 12 L55 19 L60 9 L65 19 L70 12 L72 24 Z", "#f4d35e"));
        f.add(circulo(60, 18, 2.2, "#e74c3c"));
    }

    // Tesouros

    /**
     * Adiciona as formas vetoriais de uma bolsa de moedas à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void bolsa(List<Node> f) {
        f.add(caminho("M48 44 L40 26 L60 36 L80 26 L72 44 Z", "#8d6e63"));
        f.add(caminho("M42 50 C18 70 22 106 60 106 C98 106 102 70 78 50 Z", "#8d6e63"));
        f.add(retangulo(44, 42, 32, 9, 6, "#5d4037"));
        f.add(linha("M52 64 C44 76 46 94 58 98", "#a1887f", 3));
        f.add(circulo(26, 98, 11, "#f4d35e"));
        f.add(circulo(26, 98, 7, "#e0b832"));
        f.add(circulo(94, 100, 9, "#f4d35e"));
        f.add(circulo(94, 100, 5.5, "#e0b832"));
        f.add(circulo(80, 108, 7, "#f4d35e"));
    }

    /**
     * Adiciona as formas vetoriais de um baú de ouro com fechadura e brilhos à
     * lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void bau(List<Node> f) {
        f.add(caminho("M28 52 l3 -6 l3 6 l6 3 l-6 3 l-3 6 l-3 -6 l-6 -3 Z", "#fff59d"));
        f.add(retangulo(20, 60, 80, 42, 8, "#8d5a2b"));
        f.add(caminho("M20 62 L20 46 C20 30 100 30 100 46 L100 62 Z", "#a0682f"));
        f.add(retangulo(34, 38, 9, 64, 0, "#f4d35e"));
        f.add(retangulo(77, 38, 9, 64, 0, "#f4d35e"));
        f.add(retangulo(20, 60, 80, 5, 0, "#6d4321"));
        f.add(retangulo(53, 55, 14, 16, 4, "#f4d35e"));
        f.add(circulo(60, 61, 2.5, "#3e2723"));
        f.add(retangulo(59, 61, 2, 6, 0, "#3e2723"));
        f.add(caminho("M96 24 l3 -6 l3 6 l6 3 l-6 3 l-3 6 l-3 -6 l-6 -3 Z", "#fff59d"));
    }

    /**
     * Adiciona as formas vetoriais de uma gema lapidada azul com reflexos à lista
     * indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void gema(List<Node> f) {
        f.add(caminho("M34 46 L50 28 L70 28 L86 46 L60 100 Z", "#4fc3f7"));
        f.add(caminho("M34 46 L86 46 L60 100 Z", "#29b6f6"));
        f.add(linha("M34 46 L86 46 M50 28 L56 46 L60 100 M70 28 L64 46 L60 100 M56 46 L60 28 L64 46",
                "#e1f5fe", 1.5));
        f.add(caminho("M42 42 L51 33 L53 37 L46 44 Z", "#ffffff"));
        f.add(caminho("M92 22 l2 -5 l2 5 l5 2 l-5 2 l-2 5 l-2 -5 l-5 -2 Z", "#ffffff"));
        f.add(caminho("M22 80 l2 -4 l2 4 l4 2 l-4 2 l-2 4 l-2 -4 l-4 -2 Z", "#ffffff"));
    }

    // Armadilhas

    /**
     * Adiciona as formas vetoriais da armadilha de chão falso à lista indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void chaoFalso(List<Node> f) {
        f.add(retangulo(6, 68, 108, 36, 6, "#6d5c4d"));
        f.add(linha("M6 86 L114 86 M30 68 L30 86 M66 68 L66 86 M96 68 L96 86 M18 86 L18 104 M84 86 L84 104",
                "#4e4237", 2));
        f.add(elipse(60, 86, 32, 13, "#120a1f"));
        f.add(caminho("M40 40 L50 36 L52 46 L42 48 Z", "#8a7a6a"));
        f.add(caminho("M64 22 L74 24 L72 34 L62 32 Z", "#8a7a6a"));
        f.add(caminho("M78 48 L86 46 L86 54 L78 54 Z", "#8a7a6a"));
        f.add(linha("M46 30 L46 24 M68 14 L68 8 M82 40 L82 34", "#c9bfe6", 2));
    }

    /**
     * Adiciona as formas vetoriais da armadilha de dardos envenenados à lista
     * indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void dardos(List<Node> f) {
        f.add(retangulo(4, 14, 24, 92, 6, "#6d5c4d"));
        f.add(circulo(22, 36, 3.5, "#1a1a1a"));
        f.add(circulo(22, 60, 3.5, "#1a1a1a"));
        f.add(circulo(22, 84, 3.5, "#1a1a1a"));
        f.add(linha("M40 36 L98 36 M52 60 L106 60 M36 84 L92 84", "#cfd8dc", 3));
        f.add(caminho("M98 31 L112 36 L98 41 Z M106 55 L118 60 L106 65 Z M92 79 L106 84 L92 89 Z", "#9e9e9e"));
        f.add(caminho("M40 36 L31 29 L35 36 L31 43 Z M52 60 L43 53 L47 60 L43 67 Z M36 84 L27 77 L31 84 L27 91 Z",
                "#7cb342"));
        f.add(caminho("M110 44 C112 48 113 50 110 52 C107 50 108 48 110 44 Z", "#9ccc65"));
        f.add(caminho("M104 92 C106 96 107 98 104 100 C101 98 102 96 104 92 Z", "#9ccc65"));
    }

    // Poções

    /**
     * Adiciona as formas vetoriais de um frasco de poção vermelha à lista
     * indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void pocaoPequena(List<Node> f) {
        f.add(retangulo(51, 14, 18, 11, 5, "#8d6e63"));
        f.add(retangulo(53, 24, 14, 22, 4, "#cfe8ef"));
        f.add(circulo(60, 74, 30, "#cfe8ef"));
        f.add(caminho("M31 78 A29 29 0 0 0 89 78 Z", "#e53935"));
        f.add(circulo(70, 88, 3, "#ff8a80"));
        f.add(circulo(54, 94, 2, "#ff8a80"));
        f.add(elipse(47, 64, 5, 10, "#ffffff"));
    }

    /**
     * Adiciona as formas vetoriais de um elixir dourado com brilhos à lista
     * indicada.
     *
     * @param f lista de nós gráficos de destino
     */
    private static void elixir(List<Node> f) {
        f.add(retangulo(51, 14, 18, 11, 5, "#5d4037"));
        f.add(retangulo(53, 24, 14, 22, 4, "#e3f2fd"));
        f.add(circulo(60, 74, 30, "#e3f2fd"));
        f.add(caminho("M31 70 A29 29 0 0 0 89 70 Z", "#f4d35e"));
        f.add(circulo(68, 84, 3, "#fff9c4"));
        f.add(circulo(52, 92, 2, "#fff9c4"));
        f.add(elipse(47, 64, 5, 10, "#ffffff"));
        f.add(caminho("M92 30 l2 -5 l2 5 l5 2 l-5 2 l-2 5 l-2 -5 l-5 -2 Z", "#fff59d"));
        f.add(caminho("M22 44 l2 -4 l2 4 l4 2 l-4 2 l-2 4 l-2 -4 l-4 -2 Z", "#fff59d"));
    }
}