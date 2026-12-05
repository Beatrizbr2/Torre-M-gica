package com.example.torremagica;

// Ponto de entrada JavaFX da aplicação
import javafx.application.Application;

// Classe de arranque para facilitar execução via JAR ou IDE sem flags manuais de módulos JavaFX.
public class Launcher {

    // Delega o arranque da aplicação para a classe principal JavaFX.
    public static void main(String[] args) {
        Application.launch(TorreMagicaApp.class, args);
    }
}