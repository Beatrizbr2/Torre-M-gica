package com.example.torremagica.vista;

// Classes do modelo usadas para refletir regras, valores e constantes reais do jogo
import com.example.torremagica.modelo.Baralho;
import com.example.torremagica.modelo.Dificuldade;
import com.example.torremagica.modelo.PartidaJogo;
import com.example.torremagica.modelo.ZonaTorre;
import com.example.torremagica.modelo.herois.Heroi;
import com.example.torremagica.modelo.herois.TipoHeroi;
import com.example.torremagica.modelo.cartas.CartaArmadilha;
import com.example.torremagica.modelo.cartas.CartaTesouro;
import com.example.torremagica.modelo.cartas.TipoCarta;
// Animações, layout, controlos, teclado, desenho, cores e duração do JavaFX
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.util.Duration;

// Constantes e helpers de estilo e formas geométricas
import static com.example.torremagica.vista.Estilos.OURO;
import static com.example.torremagica.vista.Estilos.TEXTO_SECUNDARIO;
import static com.example.torremagica.vista.Formas.circulo;
import static com.example.torremagica.vista.Formas.retangulo;

/**
 * Modal paginado em {@link StackPane} que apresenta o livro de regras da Torre
 * Mágica sincronizado com constantes e entidades do modelo, com navegação por
 * botões, indicadores de página clicáveis, setas do teclado, tecla
 * {@link KeyCode#ESCAPE} e clique no fundo escurecido.
 */
public final class RegrasView extends StackPane {

    // Títulos das páginas exibidos no subtítulo do cabeçalho.
    private static final String[] TITULOS = {"O objetivo", "A torre e os acampamentos", "Os heróis",
            "As cartas", "Cartas especiais", "Estratégia", "Dificuldade e pontuação"};

    // Contentor raiz do ecrã, painel principal do livro e área dinâmica de cada página.
    private final StackPane raiz;
    private final VBox livro;
    private final StackPane areaPagina = new StackPane();
    private final Label lblTituloPagina = new Label();
    private final HBox pontos = new HBox(8);
    private final Button btnAnterior = new Button("◀  Anterior");
    private final Button btnSeguinte = new Button();
    private final Node[] paginas;
    private int paginaAtual = 0;

    /**
     * Constrói o livro de regras, inicializa as páginas, configura o painel
     * modal e regista os atalhos de teclado e fecho.
     *
     * @param raiz contentor {@link StackPane} onde a sobreposição é apresentada
     */
    private RegrasView(StackPane raiz) {
        this.raiz = raiz;
        setBackground(Estilos.fundo("#080514b8", 0));
        // Permite captar setas esquerda/direita e ESC diretamente neste overlay.
        setFocusTraversable(true);

        paginas = new Node[]{paginaObjetivo(), paginaTorre(), paginaPersonagens(), paginaCartas(), paginaEspeciais(),
                paginaEstrategia(), paginaDificuldade()};

        livro = new VBox(14, criarCabecalho(), areaPagina, criarRodape());
        livro.setMaxSize(780, 540);
        livro.setPadding(new Insets(18, 24, 18, 24));
        livro.setBackground(Estilos.fundo(Estilos.gradiente("#241a45", "#1a1233"), 16));
        livro.setBorder(Estilos.borda(OURO, 2, 16));
        livro.setEffect(Estilos.sombra("#000000cc", 30, 0.3, 8));
        VBox.setVgrow(areaPagina, Priority.ALWAYS);
        // Evita que cliques dentro do painel acionem o fecho do fundo escurecido.
        livro.setOnMouseClicked(e -> e.consume());

        getChildren().add(livro);
        setOnMouseClicked(e -> fechar());
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fechar();
            } else if (e.getCode() == KeyCode.RIGHT) {
                irPara(paginaAtual + 1);
            } else if (e.getCode() == KeyCode.LEFT) {
                irPara(paginaAtual - 1);
            }
        });

        mostrarPagina(0, 0);
    }

    /**
     * Abre o livro de regras sobre {@code raiz} caso não exista já uma
     * instância de {@link RegrasView} ativa.
     *
     * @param raiz contentor {@link StackPane} onde a janela será inserida
     */
    public static void mostrar(StackPane raiz) {
        for (Node n : raiz.getChildren()) {
            if (n instanceof RegrasView) {
                return;
            }
        }
        RegrasView regras = new RegrasView(raiz);
        raiz.getChildren().add(regras);
        regras.requestFocus();
        regras.animarEntrada();
    }

    // Abrir, fechar e mudar de página

    /**
     * Esbate a sobreposição e remove-a de {@code raiz} quando a transição
     * termina.
     */
    private void fechar() {
        FadeTransition sair = new FadeTransition(Duration.millis(180), this);
        sair.setToValue(0);
        sair.setOnFinished(e -> raiz.getChildren().remove(this));
        sair.play();
    }

    /**
     * Anima a entrada do livro combinando o esbatimento do fundo e a escala do
     * painel central.
     */
    private void animarEntrada() {
        FadeTransition aparecer = new FadeTransition(Duration.millis(200), this);
        aparecer.setFromValue(0);
        aparecer.setToValue(1);
        ScaleTransition crescer = new ScaleTransition(Duration.millis(220), livro);
        crescer.setFromX(0.9);
        crescer.setFromY(0.9);
        crescer.setToX(1);
        crescer.setToY(1);
        new ParallelTransition(aparecer, crescer).play();
    }

    /**
     * Valida o índice de página pretendido e navega nessa direção, ignorando
     * índices fora dos limites ou a página já ativa.
     *
     * @param pagina índice da página de destino (baseado em 0)
     */
    private void irPara(int pagina) {
        if (pagina < 0 || pagina >= paginas.length || pagina == paginaAtual) {
            return;
        }
        int direcao = 1;
        if (pagina < paginaAtual) {
            direcao = -1;
        }
        paginaAtual = pagina;
        mostrarPagina(pagina, direcao);
    }

    /**
     * Atualiza a página exibida, o subtítulo, os indicadores de paginação, os
     * botões de navegação e a animação horizontal de transição.
     *
     * @param pagina  índice da página a apresentar
     * @param direcao sentido do deslize ({@code 1} para a direita, {@code -1}
     *                para a esquerda ou {@code 0} sem animação)
     */
    private void mostrarPagina(int pagina, int direcao) {
        Node conteudo = paginas[pagina];
        areaPagina.getChildren().setAll(conteudo);
        lblTituloPagina.setText(TITULOS[pagina]);

        if (direcao != 0) {
            conteudo.setOpacity(0);
            conteudo.setTranslateX(40 * direcao);
            FadeTransition fade = new FadeTransition(Duration.millis(220), conteudo);
            fade.setToValue(1);
            TranslateTransition deslizar = new TranslateTransition(Duration.millis(220), conteudo);
            deslizar.setToX(0);
            new ParallelTransition(fade, deslizar).play();
        }

        // Reconstrói os pontos clicáveis de paginação destacando a página ativa.
        pontos.getChildren().clear();
        for (int i = 0; i < paginas.length; i++) {
            Circle ponto = new Circle(4);
            ponto.setFill(Color.web("#ffffff40"));
            if (i == pagina) {
                ponto.setRadius(6);
                ponto.setFill(Color.web(OURO));
            }
            int destino = i;
            ponto.setOnMouseClicked(e -> irPara(destino));
            pontos.getChildren().add(ponto);
        }

        btnAnterior.setDisable(pagina == 0);
        boolean ultima = pagina == paginas.length - 1;
        if (ultima) {
            btnSeguinte.setText("Entendi, vamos jogar!");
            Estilos.botaoPrincipal(btnSeguinte);
        } else {
            btnSeguinte.setText("Seguinte  ▶");
            Estilos.botaoAcao(btnSeguinte);
            Estilos.destacar(btnSeguinte, true);
        }
    }

    // Cabeçalho e rodapé

    /**
     * Cria o cabeçalho do livro com ilustração do dragão, título, título da
     * página atual e botão de fechar.
     *
     * @return nó gráfico {@link Node} correspondente ao cabeçalho
     */
    private Node criarCabecalho() {
        Label titulo = new Label("Livro de Regras");
        Estilos.texto(titulo, OURO, 26, true);
        Estilos.texto(lblTituloPagina, TEXTO_SECUNDARIO, 13, false);
        VBox textos = new VBox(2, titulo, lblTituloPagina);
        textos.setAlignment(Pos.CENTER_LEFT);

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        Button fechar = new Button("✕");
        Estilos.botaoFechar(fechar);
        fechar.setOnAction(e -> fechar());

        HBox cabecalho = new HBox(14, Ilustracoes.dragao(58), textos, espaco, fechar);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        cabecalho.setPadding(new Insets(0, 0, 8, 0));
        cabecalho.setBorder(new Border(new BorderStroke(
                Color.web("#f4d35e59"), BorderStrokeStyle.SOLID,
                null, new BorderWidths(0, 0, 1, 0))));
        return cabecalho;
    }

    /**
     * Cria o rodapé do livro com os botões de navegação anterior/seguinte e os
     * indicadores de posição das páginas.
     *
     * @return nó gráfico {@link Node} correspondente ao rodapé
     */
    private Node criarRodape() {
        Estilos.botaoSecundario(btnAnterior);
        btnAnterior.setOnAction(e -> irPara(paginaAtual - 1));
        btnSeguinte.setOnAction(e -> {
            if (paginaAtual == paginas.length - 1) {
                fechar();
            } else {
                irPara(paginaAtual + 1);
            }
        });
        pontos.setAlignment(Pos.CENTER);

        Region e1 = new Region();
        Region e2 = new Region();
        HBox.setHgrow(e1, Priority.ALWAYS);
        HBox.setHgrow(e2, Priority.ALWAYS);
        HBox rodape = new HBox(btnAnterior, e1, pontos, e2, btnSeguinte);
        rodape.setAlignment(Pos.CENTER);
        return rodape;
    }

    // Páginas

    /**
     * Constrói a primeira página com o objetivo final do jogo e o fluxo de
     * resolução em cada andar.
     *
     * @return nó gráfico {@link Node} da página do objetivo
     */
    private Node paginaObjetivo() {
        Label texto = texto("A princesa está presa no andar " + PartidaJogo.TOTAL_ANDARES + ", guardada pelo "
                + "Dragão Ancião. Começas como Aprendiz: sobe a torre, junta pontos, compra heróis nos "
                + "acampamentos, vence o Troll da Ponte no andar " + Baralho.ANDAR_TROLL
                + ", derrota o dragão e salva a princesa!", 15);
        HBox objetivo = new HBox(14, Ilustracoes.heroi(TipoHeroi.APRENDIZ, 76), texto, Ilustracoes.princesa(70), Ilustracoes.dragao(76));
        objetivo.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(texto, Priority.ALWAYS);
        caixa(objetivo, "#ffffff0f", null);

        HBox passos = new HBox(12,
                passo("1", versoCarta(), "Tirar carta", "Revela o que te espera neste andar."),
                passo("2", dado(), "Escolher e lançar", "Algumas cartas pedem uma escolha; depois o dado decide."),
                passo("3", Ilustracoes.heroi(44), "Subir ou descer", "Se venceres sobes um andar; se falhares desces um."));
        for (Node n : passos.getChildren()) {
            HBox.setHgrow(n, Priority.ALWAYS);
        }

        Label dica = texto("Dica: usa as setas ◀ ▶ do teclado para mudar de página e Esc para fechar.", 12);
        dica.setTextFill(Color.web(TEXTO_SECUNDARIO));

        return new VBox(14, seccao("Objetivo"), objetivo, seccao("Em cada andar"), passos, dica);
    }

    /**
     * Constrói a página com as regras base das quatro categorias principais de
     * cartas ({@link TipoCarta#MONSTRO}, {@link TipoCarta#ARMADILHA},
     * {@link TipoCarta#TESOURO} e {@link TipoCarta#POCAO}).
     *
     * @return nó gráfico {@link Node} da página das cartas
     */
    private Node paginaCartas() {
        GridPane grelha = new GridPane();
        grelha.setHgap(14);
        grelha.setVgap(14);
        grelha.getColumnConstraints().addAll(coluna(50), coluna(50));
        grelha.add(carta(TipoCarta.MONSTRO, "Escolhe: LUTAR (dado ≥ força do monstro para vencer, ganhar "
                + "pontos e subir; senão perdes vida e desces) ou FUGIR (desces um andar, mas só te magoas se "
                + "tirares 1)."), 0, 0);
        grelha.add(carta(TipoCarta.ARMADILHA, "Tira um valor igual ou maior que o valor de fuga para escapar "
                + "e subir (+" + CartaArmadilha.PONTOS_FUGA + " pontos). Se falhares, perdes vida e desces um andar."), 1, 0);
        grelha.add(carta(TipoCarta.TESOURO, "Ganhas sempre pontos: o valor do tesouro mais "
                + CartaTesouro.PONTOS_POR_PONTO_DADO + " pontos por cada ponto do dado, e sobes um andar."), 0, 1);
        grelha.add(carta(TipoCarta.POCAO, "Recuperas vida: o valor do dado multiplicado pela cura da poção "
                + "(nunca acima da vida máxima), e sobes um andar."), 1, 1);
        return new VBox(14, seccao("As cartas"), grelha);
    }

    /**
     * Constrói a página que lista os {@link TipoHeroi} disponíveis, respetivos
     * preços base, habilidades e regras de aquisição na loja.
     *
     * @return nó gráfico {@link Node} da página dos heróis
     */
    private Node paginaPersonagens() {
        VBox lista = new VBox(8);
        for (TipoHeroi tipo : TipoHeroi.values()) {
            Heroi heroi = tipo.criar();
            String preco = "  ·  " + tipo.getPrecoBase() + " pontos (no Médio)";
            if (tipo == TipoHeroi.APRENDIZ) {
                preco = "  ·  começas com ele";
            }
            Label nome = new Label(heroi.getNome().toUpperCase() + preco);
            Estilos.texto(nome, OURO, 14, true);
            VBox textos = new VBox(2, nome, texto(heroi.getHabilidade(), 13));
            textos.setAlignment(Pos.CENTER_LEFT);
            HBox linha = new HBox(12, Ilustracoes.heroi(tipo, 56), textos);
            linha.setAlignment(Pos.CENTER_LEFT);
            HBox.setHgrow(textos, Priority.ALWAYS);
            caixa(linha, "#ffffff0f", "#ffffff22");
            lista.getChildren().add(linha);
        }
        Label dica = texto("Os heróis compram-se na loja dos acampamentos. Um herói comprado é teu até ao fim "
                + "da partida: podes voltar a usá-lo de graça em qualquer acampamento.", 12);
        dica.setTextFill(Color.web(TEXTO_SECUNDARIO));
        return new VBox(10, seccao("Os heróis"), lista, dica);
    }

    /**
     * Constrói a página com as {@link ZonaTorre}, o funcionamento dos
     * acampamentos de checkpoint/loja e a mecânica de perda de vidas.
     *
     * @return nó gráfico {@link Node} da página da torre e acampamentos
     */
    private Node paginaTorre() {
        GridPane zonas = new GridPane();
        zonas.setHgap(10);
        zonas.setVgap(6);
        zonas.getColumnConstraints().addAll(coluna(50), coluna(50));
        ZonaTorre[] todas = ZonaTorre.values();
        for (int i = 0; i < todas.length; i++) {
            ZonaTorre z = todas[i];
            String linha = z.getPrimeiroAndar() + "–" + z.getUltimoAndar() + "  " + z.getNome();
            if (z.getBonusForca() > 0) {
                linha = linha + "  (monstros +" + z.getBonusForca() + ")";
            }
            Label l = texto(linha, 12);
            l.setPadding(new Insets(3, 8, 3, 8));
            l.setMaxWidth(Double.MAX_VALUE);
            caixa(l, "#ffffff0d", null);
            zonas.add(l, i % 2, i / 2);
        }
        VBox acampamento = bloco("⛺ Acampamentos (andares 10, 20, 30 e 40)", "São checkpoints: depois de passares um, "
                + "nunca desces abaixo dele e, se morreres, renasces logo a seguir. Curam " + PartidaJogo.CURA_ACAMPAMENTO + "% da vida na primeira visita e têm uma loja: heróis, "
                + "Poção Grande (metade da vida) e Vida Extra.", "#ff704326", "#ffb74d66");
        VBox vidas = bloco("♥ Vidas", "Se a vida chegar a zero, perdes uma vida e metade dos pontos para gastar "
                + "e renasces no início da zona, a seguir ao último acampamento. Sem vidas, perdes o jogo.", "#e5393526", "#ff6b6b66");
        GridPane grelha = new GridPane();
        grelha.setHgap(14);
        grelha.getColumnConstraints().addAll(coluna(50), coluna(50));
        grelha.add(acampamento, 0, 0);
        grelha.add(vidas, 1, 0);
        return new VBox(12, seccao(ZonaTorre.values().length + " zonas, cada uma mais perigosa e mais valiosa"), zonas, grelha);
    }

    /**
     * Constrói a página dedicada às cartas especiais e chefes da torre.
     *
     * @return nó gráfico {@link Node} da página de cartas especiais
     */
    private Node paginaEspeciais() {
        GridPane grelha = new GridPane();
        grelha.setHgap(12);
        grelha.setVgap(10);
        grelha.getColumnConstraints().addAll(coluna(50), coluna(50));
        String[][] cartas = {
                {Baralho.NOME_TROLL, "MONSTRO", "Chefe do andar " + Baralho.ANDAR_TROLL + ". Não se pode fugir e só aparece até ser vencido."},
                {"Fada Madrinha", "MAGIA", "Bênção: +1 no dado nas próximas 3 cartas, e sobes."},
                {"Portal Mágico", "MAGIA", "5-6 sobes dois andares, 3-4 sobes um, 1-2 desces dois!"},
                {"Esfinge", "ENIGMA", "Aposta se o dado vai sair ALTO ou BAIXO. Acertar vale muitos pontos."},
                {"Fogueira", "DESCANSO", "Descansar (recuperas vida) ou treinar (ganhas pontos)."},
        };
        for (int i = 0; i < cartas.length; i++) {
            TipoCarta tipo = TipoCarta.valueOf(cartas[i][1]);
            Label nome = new Label(cartas[i][0]);
            Estilos.texto(nome, Estilos.BRANCO, 13, true);
            Label descricao = texto(cartas[i][2], 12);
            VBox textos = new VBox(2, nome, descricao);
            HBox.setHgrow(textos, Priority.ALWAYS);
            HBox caixa = new HBox(10, Ilustracoes.porNome(cartas[i][0], tipo, 46), textos);
            caixa.setAlignment(Pos.CENTER_LEFT);
            caixa.setPadding(new Insets(6, 10, 6, 8));
            caixa.setMaxWidth(Double.MAX_VALUE);
            Estilos.carta(caixa, tipo, 10, 1.5);
            grelha.add(caixa, i % 2, i / 2);
        }
        return new VBox(12, seccao("Cartas especiais"), grelha);
    }

    /**
     * Constrói a página com recomendações estratégicas sobre combate, dado,
     * bênção e ranking.
     *
     * @return nó gráfico {@link Node} da página de estratégia
     */
    private Node paginaEstrategia() {
        GridPane grelha = new GridPane();
        grelha.setHgap(14);
        grelha.setVgap(12);
        grelha.getColumnConstraints().addAll(coluna(50), coluna(50));
        grelha.add(bloco("⚔ Lutar ou fugir?", "Com pouca vida, fugir de um monstro forte pode salvar a partida. "
                + "Mas quem foge não ganha pontos nem sobe.", "#ffffff0f", "#ffffff26"), 0, 0);
        grelha.add(bloco("🎲 Dado justo", "Em cada 6 lançamentos sai cada número uma vez, por isso não há "
                        + "azar seguido. Se já saíram números baixos, os altos estão a chegar!",
                "#ff9f431f", "#ff9f4366"), 1, 0);
        grelha.add(bloco("✨ Bênção da fada", "A fada dá +1 no dado durante 3 cartas. "
                        + "O valor final do dado fica sempre entre 1 e 6.",
                "#7c4dff1f", "#b388ff66"), 0, 1);
        grelha.add(bloco("🏆 Ranking", "As 5 melhores pontuações ficam no ranking: vê-o no menu inicial.",
                "#f4d35e1f", "#f4d35e66"), 1, 1);
        return new VBox(12, seccao("Estratégia"), grelha);
    }

    /**
     * Constrói a página com a tabela de {@link Dificuldade}, regras de
     * pontuação e condições de vitória ou derrota.
     *
     * @return nó gráfico {@link Node} da página de dificuldade e pontuação
     */
    private Node paginaDificuldade() {
        GridPane tabela = new GridPane();
        tabela.setBackground(Estilos.fundo("#ffffff0d", 10));
        String[] cabecalho = {"Nível", "Vidas", "Pontos", "Dano", "Loja"};
        for (int c = 0; c < cabecalho.length; c++) {
            Label l = celula(cabecalho[c], TEXTO_SECUNDARIO, 12, true);
            tabela.add(l, c, 0);
            tabela.getColumnConstraints().add(coluna(c == 0 ? 22 : 19.5));
        }
        int linha = 1;
        for (Dificuldade d : Dificuldade.values()) {
            String[] valores = {
                    d.getNome(),
                    String.valueOf(d.getVidas()),
                    "×" + d.getMultiplicadorPontos(),
                    "×" + d.getMultiplicadorDano(),
                    "×" + d.getMultiplicadorPrecos()
            };
            for (int c = 0; c < valores.length; c++) {
                Label l = celula(valores[c], c == 0 ? OURO : Estilos.BRANCO, 14, c == 0);
                l.setBorder(new Border(new BorderStroke(
                        Color.web("#ffffff14"), BorderStrokeStyle.SOLID,
                        null, new BorderWidths(1, 0, 0, 0))));
                tabela.add(l, c, linha);
            }
            linha++;
        }

        VBox pontuacao = bloco("★ Pontuação", "Os pontos são multiplicados pela dificuldade e pela zona. "
                + "Gastar na loja não baixa a pontuação. No topo ganhas 10 pontos por cada ponto de vida. "
                + "A pontuação máxima e o Top 5 ficam guardados.", "#f4d35e1f", "#f4d35e66");
        VBox vitoria = bloco("✔ Vitória", "Derrotas o Dragão Ancião no último andar e salvas a princesa.",
                "#4caf5026", "#6ee7a866");
        VBox derrota = bloco("✘ Derrota", "Ficas sem vida e já não tens vidas para renascer.", "#e5393526", "#ff6b6b66");
        pontuacao.setMaxHeight(Double.MAX_VALUE);

        GridPane grelha = new GridPane();
        grelha.setHgap(14);
        grelha.getColumnConstraints().addAll(coluna(50), coluna(50));
        grelha.add(pontuacao, 0, 0);
        grelha.add(new VBox(10, vitoria, derrota), 1, 0);

        return new VBox(14, seccao("Níveis de dificuldade"), tabela, seccao("Pontuação e fim do jogo"), grelha);
    }

    // Peças reutilizadas nas páginas

    /**
     * Cria um título de secção formatado em maiúsculas e cor dourada.
     *
     * @param titulo texto da secção
     * @return etiqueta {@link Label} estilizada
     */
    private Label seccao(String titulo) {
        Label l = new Label(titulo.toUpperCase());
        Estilos.texto(l, OURO, 13, true);
        return l;
    }

    /**
     * Cria um cartão horizontal numerado para representar uma etapa do fluxo de
     * cada andar.
     *
     * @param numero    indicador numérico do passo
     * @param icone     nó ilustrativo associado ao passo
     * @param titulo    título curto da etapa
     * @param descricao explicação sucinta da etapa
     * @return nó gráfico {@link Node} do cartão de passo
     */
    private Node passo(String numero, Node icone, String titulo, String descricao) {
        Label n = new Label(numero);
        Estilos.texto(n, Estilos.ROXO_ESCURO, 14, true);
        n.setBackground(Estilos.fundo(OURO, 14));
        n.setMinSize(28, 28);
        n.setAlignment(Pos.CENTER);

        Label t = new Label(titulo);
        Estilos.texto(t, Estilos.BRANCO, 14, true);
        VBox textos = new VBox(2, t, texto(descricao, 13));
        HBox.setHgrow(textos, Priority.ALWAYS);

        HBox caixa = new HBox(10, n, icone, textos);
        caixa.setAlignment(Pos.CENTER_LEFT);
        caixa(caixa, "#ffffff0f", null);
        caixa.setMaxWidth(Double.MAX_VALUE);
        return caixa;
    }

    /**
     * Cria um cartão informativo para um {@link TipoCarta} com ilustração, nome
     * e resumo das regras correspondentes.
     *
     * @param tipo      tipo de carta a ilustrar
     * @param descricao resumo das regras de resolução do tipo de carta
     * @return nó gráfico {@link Node} do cartão de tipo de carta
     */
    private Node carta(TipoCarta tipo, String descricao) {
        Label nome = new Label(tipo.getNome().toUpperCase());
        Estilos.texto(nome, Estilos.BRANCO, 15, true);
        VBox textos = new VBox(6, nome, texto(descricao, 13));
        HBox.setHgrow(textos, Priority.ALWAYS);

        HBox caixa = new HBox(12, Ilustracoes.porTipo(tipo, 80), textos);
        caixa.setAlignment(Pos.CENTER_LEFT);
        caixa.setPadding(new Insets(12, 14, 12, 12));
        caixa.setMaxWidth(Double.MAX_VALUE);
        caixa.setMinHeight(150);
        Estilos.carta(caixa, tipo, 12, 2);
        return caixa;
    }

    /**
     * Cria um bloco informativo com título, descrição e cores de fundo e borda
     * configuráveis.
     *
     * @param titulo    título do bloco
     * @param descricao texto explicativo do bloco
     * @param cor       cor de fundo em formato hexadecimal/CSS
     * @param corBorda  cor da borda em formato hexadecimal/CSS (ou {@code null})
     * @return contentor {@link VBox} estilizado
     */
    private VBox bloco(String titulo, String descricao, String cor, String corBorda) {
        Label t = new Label(titulo);
        Estilos.texto(t, Estilos.BRANCO, 14, true);
        VBox b = new VBox(4, t, texto(descricao, 13));
        caixa(b, cor, corBorda);
        return b;
    }

    /**
     * Aplica preenchimento interno padrão, fundo e borda arredondada a um
     * {@link Region}.
     *
     * @param r        região a estilizar
     * @param cor      cor de fundo em formato hexadecimal/CSS
     * @param corBorda cor da borda em formato hexadecimal/CSS (ou {@code null})
     */
    private static void caixa(Region r, String cor, String corBorda) {
        Estilos.caixa(r, cor, corBorda, 10);
        r.setPadding(new Insets(10, 12, 10, 12));
    }

    /**
     * Cria uma célula estilizada para a tabela de níveis de dificuldade.
     *
     * @param s       texto a apresentar na célula
     * @param cor     cor do texto em formato hexadecimal/CSS
     * @param tamanho tamanho da fonte
     * @param negrito {@code true} para aplicar negrito, {@code false} caso contrário
     * @return etiqueta {@link Label} configurada como célula
     */
    private static Label celula(String s, String cor, double tamanho, boolean negrito) {
        Label l = new Label(s);
        Estilos.texto(l, cor, tamanho, negrito);
        l.setPadding(new Insets(8, 12, 8, 12));
        l.setMaxWidth(Double.MAX_VALUE);
        return l;
    }

    /**
     * Desenha uma miniatura de carta virada para baixo com ponto de
     * interrogação.
     *
     * @return nó gráfico {@link Node} da carta virada para baixo
     */
    private Node versoCarta() {
        Label interrogacao = new Label("?");
        Estilos.texto(interrogacao, OURO, 18, true);
        StackPane carta = new StackPane(interrogacao);
        Estilos.carta(carta, null, 5, 2);
        carta.setMinSize(30, 42);
        carta.setMaxSize(30, 42);
        return carta;
    }

    /**
     * Desenha uma face de dado em miniatura com cinco pontos (valor 5).
     *
     * @return nó gráfico {@link Node} da face do dado
     */
    private Node dado() {
        return new Group(
                retangulo(0, 0, 40, 40, 12, "#fdfdfd"),
                circulo(11, 11, 4, "#1d1633"), circulo(29, 11, 4, "#1d1633"),
                circulo(20, 20, 4, "#1d1633"),
                circulo(11, 29, 4, "#1d1633"), circulo(29, 29, 4, "#1d1633"));
    }

    /**
     * Cria um {@link Label} com quebra de linha automática e altura mínima igual
     * à altura preferida.
     *
     * @param s       texto da etiqueta
     * @param tamanho tamanho da fonte
     * @return etiqueta {@link Label} configurada
     */
    private static Label texto(String s, double tamanho) {
        Label l = new Label(s);
        l.setWrapText(true);
        l.setMinHeight(Region.USE_PREF_SIZE);
        Estilos.texto(l, "#e6dcff", tamanho, false);
        return l;
    }

    /**
     * Cria uma restrição de largura percentual para colunas de um
     * {@link GridPane}.
     *
     * @param percentagem percentagem de largura da coluna
     * @return instância configurada de {@link ColumnConstraints}
     */
    private static ColumnConstraints coluna(double percentagem) {
        ColumnConstraints c = new ColumnConstraints();
        c.setPercentWidth(percentagem);
        return c;
    }
}