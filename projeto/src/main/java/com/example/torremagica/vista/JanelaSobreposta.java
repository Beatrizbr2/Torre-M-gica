package com.example.torremagica.vista;

// Animações, layout, controlos, teclado, nós gráficos e duração do JavaFX
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

// Constantes de cores da paleta visual
import static com.example.torremagica.vista.Estilos.OURO;
import static com.example.torremagica.vista.Estilos.TEXTO_SECUNDARIO;

/**
 * Classe base abstrata para janelas modais sobrepostas num {@link StackPane}
 * JavaFX, fornecendo fundo escurecido, painel central estilizado, cabeçalho
 * com ícone e botão de fechar, corpo configurável pelas subclasses, rodapé com
 * ação de voltar, animações de entrada/saída e fecho através de clique fora do
 * painel ou da tecla {@link KeyCode#ESCAPE}.
 */
public abstract class JanelaSobreposta extends StackPane {

    // Configurações dimensionais e textuais da janela modal.
    private final String titulo;
    private final String subtitulo;
    private final double largura;
    private final double altura;
    // Referências ao contentor do ecrã pai e ao painel central da janela.
    private StackPane raiz;
    private VBox painel;

    /**
     * Inicializa os metadados e dimensões máximas da janela sobreposta.
     *
     * @param titulo    título principal apresentado no cabeçalho
     * @param subtitulo texto descritivo ou de contexto sob o título
     * @param largura   largura máxima do painel modal em píxeis
     * @param altura    altura máxima do painel modal em píxeis
     */
    protected JanelaSobreposta(String titulo, String subtitulo, double largura, double altura) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.largura = largura;
        this.altura = altura;
    }

    /**
     * Constrói o corpo central específico de cada subclasse modal.
     *
     * @return nó gráfico {@link Node} que compõe a área central da janela
     */
    protected abstract Node criarConteudo();

    /**
     * Constrói o ícone ilustrativo exibido no lado esquerdo do cabeçalho.
     *
     * @return nó gráfico {@link Node} do ícone da janela
     */
    protected abstract Node criarIcone();

    /**
     * Monta o painel sobreposto, regista os eventos de fecho por clique fora ou
     * {@link KeyCode#ESCAPE}, adiciona a janela a {@code raizEcra}, solicita o
     * foco e executa a animação de entrada.
     *
     * @param raizEcra contentor {@link StackPane} onde a janela será apresentada
     */
    public void mostrarEm(StackPane raizEcra) {
        this.raiz = raizEcra;
        setBackground(Estilos.fundo("#080514b8", 0));
        setFocusTraversable(true);

        painel = new VBox(14, criarCabecalho(), criarConteudo(), criarRodape());
        painel.setMaxSize(largura, altura);
        painel.setPadding(new Insets(18, 24, 18, 24));
        painel.setBackground(Estilos.fundo(Estilos.gradiente("#241a45", "#1a1233"), 16));
        painel.setBorder(Estilos.borda(OURO, 2, 16));
        painel.setEffect(Estilos.sombra("#000000cc", 30, 0.3, 8));
        // Impede que cliques no interior do painel fechem a janela.
        painel.setOnMouseClicked(e -> e.consume());
        getChildren().setAll(painel);

        // Fecha ao clicar no fundo escurecido ou ao premir ESC.
        setOnMouseClicked(e -> fechar());
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fechar();
            }
        });

        raiz.getChildren().add(this);
        requestFocus();
        // Anima em paralelo o esbatimento do fundo e a escala do painel.
        FadeTransition aparecer = new FadeTransition(Duration.millis(200), this);
        aparecer.setFromValue(0);
        aparecer.setToValue(1);
        ScaleTransition crescer = new ScaleTransition(Duration.millis(220), painel);
        crescer.setFromX(0.9);
        crescer.setFromY(0.9);
        crescer.setToX(1);
        crescer.setToY(1);
        new ParallelTransition(aparecer, crescer).play();
    }

    /**
     * Esbate a janela e remove-a do contentor raiz quando a transição de saída
     * termina.
     */
    protected void fechar() {
        FadeTransition sair = new FadeTransition(Duration.millis(180), this);
        sair.setToValue(0);
        sair.setOnFinished(e -> raiz.getChildren().remove(this));
        sair.play();
    }

    /**
     * Monta a barra superior da janela com ícone, título, subtítulo e botão de
     * fecho.
     *
     * @return nó gráfico {@link Node} correspondente ao cabeçalho
     */
    private Node criarCabecalho() {
        Label lblTitulo = new Label(titulo);
        Estilos.texto(lblTitulo, OURO, 26, true);
        Label lblSubtitulo = new Label(subtitulo);
        Estilos.texto(lblSubtitulo, TEXTO_SECUNDARIO, 13, false);
        VBox textos = new VBox(2, lblTitulo, lblSubtitulo);
        textos.setAlignment(Pos.CENTER_LEFT);
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        Button fechar = new Button("✕");
        Estilos.botaoFechar(fechar);
        fechar.setOnAction(e -> fechar());
        HBox cabecalho = new HBox(14, criarIcone(), textos, espaco, fechar);
        cabecalho.setAlignment(Pos.CENTER_LEFT);
        return cabecalho;
    }

    /**
     * Reconstrói e substitui apenas o conteúdo central do painel quando o estado
     * interno da janela é atualizado.
     */
    protected void atualizarConteudo() {
        if (painel != null) {
            painel.getChildren().set(1, criarConteudo());
        }
    }

    /**
     * Cria o rodapé padrão da janela com o botão principal {@code "Voltar"} que
     * fecha a sobreposição.
     *
     * @return nó gráfico {@link Node} correspondente ao rodapé
     */
    protected Node criarRodape() {
        Button voltar = new Button("Voltar");
        Estilos.botaoPrincipal(voltar);
        voltar.setOnAction(e -> fechar());
        HBox rodape = new HBox(voltar);
        rodape.setAlignment(Pos.CENTER_RIGHT);
        return rodape;
    }

    /**
     * Cria uma {@link Label} já estilizada para reutilização nas subclasses.
     *
     * @param texto   texto a apresentar na etiqueta
     * @param cor     código de cor web/hexadecimal do texto
     * @param tamanho tamanho da fonte
     * @param negrito {@code true} para fonte em negrito, {@code false} caso contrário
     * @return instância configurada de {@link Label}
     */
    protected static Label texto(String texto, String cor, double tamanho, boolean negrito) {
        Label l = new Label(texto);
        Estilos.texto(l, cor, tamanho, negrito);
        return l;
    }
}