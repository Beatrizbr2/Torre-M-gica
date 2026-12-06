package com.example.torremagica.controlador;

// Modelo, estilos e elementos JavaFX
import com.example.torremagica.modelo.Dificuldade;
import com.example.torremagica.modelo.GestorPontuacao;
import com.example.torremagica.modelo.PartidaJogo;
import com.example.torremagica.vista.Estilos;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

// Utilitários de E/S e recursos
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;

/**
 * Classe utilitária responsável pela navegação entre os ecrãs da aplicação JavaFX.
 * Gere o carregamento dos ficheiros FXML, a aplicação dos estilos visuais, a troca de
 * cenas na janela principal ({@link Stage}) e a passagem do {@link GestorPontuacao}
 * partilhado aos controladores.
 */
public final class Navegador {

    private static final String PASTA_VISTAS = "/com/example/torremagica/";

    // Referências partilhadas da janela e do ranking.
    private static Stage janela;
    private static GestorPontuacao gestorPontuacao;

    /**
     * Construtor privado para impedir a instanciação desta classe utilitária.
     */
    private Navegador() {
    }

    /**
     * Regista a janela principal da aplicação e o gestor de pontuação partilhado.
     *
     * @param stage     janela principal onde as cenas serão apresentadas
     * @param pontuacao gestor responsável pela pontuação máxima e ranking
     */
    public static void inicializar(Stage stage, GestorPontuacao pontuacao) {
        janela = stage;
        gestorPontuacao = pontuacao;
    }

    /**
     * Abre o menu inicial com o campo do nome vazio e sem forçar alteração da dificuldade.
     */
    public static void mostrarMenu() {
        mostrarMenu("", null);
    }

    /**
     * Abre o menu inicial configurando previamente o nome do jogador e a dificuldade.
     *
     * @param nomeJogador nome a preencher no menu inicial
     * @param dificuldade dificuldade a pré-selecionar no menu inicial
     */
    public static void mostrarMenu(String nomeJogador, Dificuldade dificuldade) {
        MenuController controlador = carregar("menu-view.fxml", 960, 600);
        controlador.configurar(nomeJogador, dificuldade);
    }

    /**
     * Abre o ecrã principal de jogo e inicializa-o com a partida indicada e o gestor de pontuação.
     *
     * @param partida instância da partida a iniciar
     */
    public static void mostrarJogo(PartidaJogo partida) {
        JogoController controlador = carregar("jogo-view.fxml", 1240, 720);
        controlador.iniciar(partida, gestorPontuacao);
    }

    /**
     * Carrega um ficheiro FXML das vistas, aplica a folha/regras de estilo, substitui
     * a cena da janela principal, centra-a no ecrã e devolve o respetivo controlador.
     *
     * @param <T>         tipo do controlador associado ao FXML
     * @param ficheiroFxml nome do ficheiro FXML dentro da pasta de vistas
     * @param largura     largura inicial da cena em píxeis
     * @param altura      altura inicial da cena em píxeis
     * @return instância do controlador carregada pelo {@link FXMLLoader}
     * @throws UncheckedIOException se o ficheiro FXML não existir ou ocorrer um erro de E/S
     *                              ao carregar a vista
     */
    private static <T> T carregar(String ficheiroFxml, double largura, double altura) {
        URL localizacao = Navegador.class.getResource(PASTA_VISTAS + ficheiroFxml);
        try {
            if (localizacao == null) {
                throw new IOException("Ficheiro não encontrado: " + ficheiroFxml);
            }
            FXMLLoader loader = new FXMLLoader(localizacao);
            Parent raiz = loader.load();
            Estilos.aplicar(raiz);
            Scene cena = new Scene(raiz, largura, altura);
            janela.setScene(cena);
            janela.centerOnScreen();
            return loader.getController();
        } catch (IOException e) {
            Alertas.erro("Erro ao abrir ecrã", "Não foi possível carregar " + ficheiroFxml + ":\n" + e.getMessage());
            throw new UncheckedIOException(e);
        }
    }
}