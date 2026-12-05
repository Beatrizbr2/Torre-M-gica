package com.example.torremagica;

// Utilitários de navegação, alertas, persistência de pontuação e exceção associada
import com.example.torremagica.controlador.Alertas;
import com.example.torremagica.controlador.Navegador;
import com.example.torremagica.modelo.GestorPontuacao;
import com.example.torremagica.modelo.excecoes.PontuacaoException;
// Ciclo de vida e janela principal JavaFX
import javafx.application.Application;
import javafx.stage.Stage;

// Classe principal da aplicação JavaFX que carrega o ranking e abre o menu inicial.
public class TorreMagicaApp extends Application {

    // Tenta carregar as pontuações guardadas, configura o Stage, abre o menu e notifica falhas de leitura.
    @Override
    public void start(Stage stage) {
        GestorPontuacao gestorPontuacao = new GestorPontuacao();
        String avisoPontuacao = null;
        try {
            gestorPontuacao.carregar();
        } catch (PontuacaoException e) {
            // Permite iniciar o jogo mesmo que o ficheiro de ranking falhe ou esteja corrompido.
            avisoPontuacao = e.getMessage();
        }

        stage.setTitle("A Torre Mágica");
        stage.setMinWidth(640);
        stage.setMinHeight(480);
        Navegador.inicializar(stage, gestorPontuacao);
        Navegador.mostrarMenu();
        stage.show();

        if (avisoPontuacao != null) {
            Alertas.aviso("Dados guardados", avisoPontuacao + "\nO jogo vai começar sem esses dados.");
        }
    }

    // Ponto de entrada padrão da aplicação JavaFX.
    public static void main(String[] args) {
        launch(args);
    }
}