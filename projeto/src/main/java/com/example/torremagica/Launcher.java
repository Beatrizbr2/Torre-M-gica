package com.example.torremagica;

// Ponto de entrada JavaFX da aplicação
import javafx.application.Application;

/**
 * Classe de arranque alternativa que delega a inicialização de
 * {@link TorreMagicaApp} através de {@link Application#launch(Class, String[])},
 * facilitando a execução a partir de JARs ou IDEs sem necessidade de configurar
 * manualmente as opções de módulos JavaFX na linha de comandos.
 */
public class Launcher {

    /**
     * Inicia o ciclo de vida da aplicação JavaFX para {@link TorreMagicaApp}.
     *
     * @param args argumentos da linha de comandos passados à aplicação
     */
    public static void main(String[] args) {
        Application.launch(TorreMagicaApp.class, args);
    }
}