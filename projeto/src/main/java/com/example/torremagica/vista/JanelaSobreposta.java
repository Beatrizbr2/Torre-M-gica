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

// Classe base abstrata para modais sobrepostos no ecrã com cabeçalho, conteúdo, rodapé e ESC.
public abstract class JanelaSobreposta extends StackPane {

    // Configurações dimensionais e textuais da janela modal.
    private final String titulo;
    private final String subtitulo;
    private final double largura;
    private final double altura;
    // Referências ao contentor do ecrã pai e ao painel central da janela.
    private StackPane raiz;
    private VBox painel;

    // Guarda metadados e limites de tamanho da janela sobreposta.
    protected JanelaSobreposta(String titulo, String subtitulo, double largura, double altura) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.largura = largura;
        this.altura = altura;
    }

    // Constrói o corpo central específico de cada subclasse.
    protected abstract Node criarConteudo();

    // Constrói o ícone ilustrativo exibido no cabeçalho.
    protected abstract Node criarIcone();

    // Monta o painel, regista fecho por clique fora/ESC, insere na raiz e anima a entrada.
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

    // Esbate a janela e remove-a do contentor raiz no fim da transição.
    protected void fechar() {
        FadeTransition sair = new FadeTransition(Duration.millis(180), this);
        sair.setToValue(0);
        sair.setOnFinished(e -> raiz.getChildren().remove(this));
        sair.play();
    }

    // Monta a barra superior com ícone, título, subtítulo e botão de fechar.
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

    // Substitui apenas o miolo do painel quando os dados internos mudam.
    protected void atualizarConteudo() {
        if (painel != null) {
            painel.getChildren().set(1, criarConteudo());
        }
    }

    // Cria o rodapé padrão com o botão principal "Voltar".
    protected Node criarRodape() {
        Button voltar = new Button("Voltar");
        Estilos.botaoPrincipal(voltar);
        voltar.setOnAction(e -> fechar());
        HBox rodape = new HBox(voltar);
        rodape.setAlignment(Pos.CENTER_RIGHT);
        return rodape;
    }

    // Cria uma Label já estilizada para reutilização nas subclasses.
    protected static Label texto(String texto, String cor, double tamanho, boolean negrito) {
        Label l = new Label(texto);
        Estilos.texto(l, cor, tamanho, negrito);
        return l;
    }
}