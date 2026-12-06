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

// Controlador do menu inicial.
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

    // Prepara o fundo, as dificuldades e os eventos iniciais.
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

    // Repõe valores iniciais no nome e na dificuldade.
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

    // Valida os dados e inicia a partida.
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

    // Mostra ou esconde a mensagem de erro.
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

    // Encerra a aplicação.
    @FXML
    private void onSair() {
        Platform.exit();
    }
}