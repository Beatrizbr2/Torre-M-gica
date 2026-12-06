package com.example.torremagica.controlador;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.layout.Region;

/**
 * Classe utilitária responsável por criar e apresentar caixas de diálogo
 * {@link Alert} do JavaFX na camada de controlo.
 */
public final class Alertas {

    /**
     * Construtor privado para impedir a instanciação desta classe utilitária.
     */
    private Alertas() {
    }

    /**
     * Apresenta um alerta modal de informação e aguarda o seu fecho.
     *
     * @param titulo   título da janela do alerta
     * @param mensagem conteúdo textual apresentado ao utilizador
     */
    public static void info(String titulo, String mensagem) {
        mostrar(Alert.AlertType.INFORMATION, titulo, mensagem);
    }

    /**
     * Apresenta um alerta modal de aviso e aguarda o seu fecho.
     *
     * @param titulo   título da janela do alerta
     * @param mensagem conteúdo textual do aviso
     */
    public static void aviso(String titulo, String mensagem) {
        mostrar(Alert.AlertType.WARNING, titulo, mensagem);
    }

    /**
     * Apresenta um alerta modal de erro e aguarda o seu fecho.
     *
     * @param titulo   título da janela do alerta
     * @param mensagem descrição do erro ocorrido
     */
    public static void erro(String titulo, String mensagem) {
        mostrar(Alert.AlertType.ERROR, titulo, mensagem);
    }

    /**
     * Apresenta um diálogo modal de confirmação e aguarda a escolha do utilizador.
     *
     * @param titulo   título da janela de confirmação
     * @param mensagem pergunta ou aviso apresentado ao utilizador
     * @return {@code true} se o utilizador selecionar {@link ButtonType#OK},
     *         {@code false} caso contrário
     */
    public static boolean confirmar(String titulo, String mensagem) {
        Alert alerta = criar(Alert.AlertType.CONFIRMATION, titulo, mensagem);
        alerta.showAndWait();
        return alerta.getResult() == ButtonType.OK;
    }

    /**
     * Cria e configura um objeto {@link Alert} sem o apresentar de imediato.
     *
     * @param tipo     tipo de alerta JavaFX a criar
     * @param titulo   título da janela do alerta
     * @param mensagem mensagem apresentada no corpo do diálogo
     * @return instância de {@link Alert} configurada
     */
    public static Alert criar(Alert.AlertType tipo, String titulo, String mensagem) {
        Alert alerta = new Alert(tipo, mensagem);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        // Garante que mensagens mais longas não fiquem cortadas verticalmente.
        alerta.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        return alerta;
    }

    /**
     * Cria um alerta do tipo indicado, apresenta-o em modo modal e bloqueia até ser fechado.
     *
     * @param tipo     tipo de alerta JavaFX
     * @param titulo   título da janela do alerta
     * @param mensagem mensagem apresentada ao utilizador
     */
    private static void mostrar(Alert.AlertType tipo, String titulo, String mensagem) {
        criar(tipo, titulo, mensagem).showAndWait();
    }
}