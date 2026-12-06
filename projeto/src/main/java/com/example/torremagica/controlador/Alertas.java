package com.example.torremagica.controlador;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

// Classe utilitária com alertas simples.
public final class Alertas {

    // Impede criar instâncias.
    private Alertas() {
    }

    // Mostra um alerta de informação.
    public static void info(String titulo, String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensagem);
    }

    // Mostra um alerta de aviso.
    public static void aviso(String titulo, String mensagem) {
        mostrar(Alert.AlertType.WARNING, titulo, mensagem);
    }

    // Mostra um alerta de erro.
    public static void erro(String titulo, String mensagem) {
        mostrar(Alert.AlertType.ERROR, titulo, mensagem);
    }

    // Pede confirmação e devolve true se clicar em OK.
    public static boolean confirmar(String titulo, String mensagem) {
        Alert alerta = criar(Alert.AlertType.CONFIRMATION, titulo, mensagem);
        alerta.showAndWait();
        return alerta.getResult() == ButtonType.OK;
    }

    // Cria e configura o alerta sem o mostrar.
    public static Alert criar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        // Evita cortar textos grandes.
        alerta.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alerta;
    }

    // Cria o alerta e espera que seja fechado.
    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        criar(tipo, titulo, mensagem).showAndWait();
    }
}