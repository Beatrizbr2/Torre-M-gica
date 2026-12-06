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

// Classe utilitária para navegar entre ecrãs.
public final class Navegador {

    private static final String PASTA_VISTAS = "/com/example/torremagica/";

    // Referências partilhadas da janela e do ranking.
    private static Stage janela;
    private static GestorPontuacao gestorPontuacao;

    // Impede criar instâncias.
    private Navegador() {
    }

    // Guarda a janela principal e o gestor de pontuação.
    public static void inicializar(Stage stage, GestorPontuacao pontuacao) {
        janela = stage;
        gestorPontuacao = pontuacao;
    }

    // Abre o menu inicial sem valores pré-preenchidos.
    public static void mostrarMenu() {
        mostrarMenu("", null);
    }

    // Abre o menu inicial com nome e dificuldade definidos.
    public static void mostrarMenu(String nomeJogador, Dificuldade dificuldade) {
        MenuController controlador = carregar("menu-view.fxml", 960, 600);
        controlador.configurar(nomeJogador, dificuldade);
    }

    // Abre o ecrã principal de jogo.
    public static void mostrarJogo(PartidaJogo partida) {
        JogoController controlador = carregar("jogo-view.fxml", 1240, 720);
        controlador.iniciar(partida, gestorPontuacao);
    }

    // Carrega o FXML, aplica estilos e troca a cena da janela.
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