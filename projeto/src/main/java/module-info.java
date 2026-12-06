/**
 * Declaração do módulo Java Platform Module System (JPMS) da aplicação
 * {@code A Torre Mágica}, definindo as dependências JavaFX e os pacotes
 * exportados ou abertos a reflexão.
 */
module com.example.torremagica {
    // Dependências de módulos JavaFX para controlos de UI e carregamento FXML.
    requires javafx.controls;
    requires javafx.fxml;

    // Permite acesso reflexivo ao pacote de controladores durante o carregamento de vistas FXML.
    opens com.example.torremagica.controlador to javafx.fxml;

    // Exporta os pacotes públicos da raiz, controladores, vista e modelo/subpacotes.
    exports com.example.torremagica;
    exports com.example.torremagica.controlador;
    exports com.example.torremagica.vista;
    exports com.example.torremagica.modelo;
    exports com.example.torremagica.modelo.cartas;
    exports com.example.torremagica.modelo.herois;
    exports com.example.torremagica.modelo.excecoes;
}