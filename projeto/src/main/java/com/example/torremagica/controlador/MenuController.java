package com.example.torremagica.controlador;

// Modelo e vista do jogo
import com.example.torremagica.modelo.Dificuldade;
import com.example.torremagica.modelo.PartidaJogo;
import com.example.torremagica.vista.Estilos;
import com.example.torremagica.vista.MenuFundoView;
// JavaFX e controlos do menu
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;

/**
 * Controlador JavaFX responsável pelo menu inicial da aplicação Torre Mágica.
 * Permite introduzir o nome do jogador, selecionar o nível de dificuldade,
 * iniciar uma nova partida ou encerrar a aplicação.
 */
public class MenuController {

    // Campos de entrada e mensagens do menu.
    @FXML
    private TextField txtNome;
    @FXML
    private ComboBox<Dificuldade> cbDificuldade;
    @FXML
    private Label lblErro;
    @FXML
    private StackPane contentorFundo;

    private MenuFundoView fundo;

    /**
     * Inicializa o fundo animado, preenche as opções de dificuldade (com
     * {@link Dificuldade#MEDIO} selecionada por omissão) e configura a limpeza
     * da mensagem de erro ao digitar no campo de nome.
     */
    @FXML
    private void initialize() {
        fundo = new MenuFundoView();
        contentorFundo.getChildren().setAll(fundo);

        // Preenche as dificuldades e define Médio por omissão.
        cbDificuldade.getItems().setAll(Dificuldade.values());
        cbDificuldade.getSelectionModel().select(Dificuldade.MEDIO);

        Estilos.texto(lblErro, "#ff6b6b", 13, true);
        txtNome.setOnKeyTyped(evento -> mostrarErro(null));
    }

    /**
     * Configura os valores iniciais do nome do jogador e da dificuldade no menu,
     * limpando qualquer mensagem de erro visível.
     *
     * @param nomeJogador nome a preencher no campo de texto, ou {@code null} para limpar
     * @param dificuldade dificuldade a selecionar na caixa de opções, ou {@code null}
     *                    para manter a seleção atual
     */
    public void configurar(String nomeJogador, Dificuldade dificuldade) {
        if (nomeJogador == null) {
            txtNome.setText("");
        } else {
            txtNome.setText(nomeJogador);
        }
        mostrarErro(null);
        if (dificuldade != null) {
            cbDificuldade.getSelectionModel().select(dificuldade);
        }
    }

    /**
     * Valida os dados introduzidos, cria uma nova {@link PartidaJogo}, interrompe
     * a animação de fundo e abre o ecrã principal de jogo. Caso a validação falhe,
     * apresenta a mensagem de erro ao utilizador.
     */
    @FXML
    private void onIniciar() {
        try {
            PartidaJogo partida = new PartidaJogo(txtNome.getText(), cbDificuldade.getValue());
            // Para o fundo animado antes de mudar para o ecrã de jogo.
            fundo.parar();
            Navegador.mostrarJogo(partida);
        } catch (IllegalArgumentException e) {
            mostrarErro("⚠ " + e.getMessage());
            txtNome.requestFocus();
        }
    }

    /**
     * Apresenta ou oculta a etiqueta de erro no menu.
     *
     * @param mensagem texto de erro a exibir, ou {@code null} para ocultar e limpar
     */
    private void mostrarErro(String mensagem) {
        if (mensagem == null) {
            lblErro.setText("");
            lblErro.setVisible(false);
            lblErro.setManaged(false);
        } else {
            lblErro.setText(mensagem);
            lblErro.setVisible(true);
            lblErro.setManaged(true);
        }
    }

    /**
     * Encerra a aplicação JavaFX.
     */
    @FXML
    private void onSair() {
        Platform.exit();
    }
}