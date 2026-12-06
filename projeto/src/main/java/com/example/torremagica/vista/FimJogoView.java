package com.example.torremagica.vista;

// Classes do modelo do jogo e do ranking
import com.example.torremagica.modelo.EstadoPartida;
import com.example.torremagica.modelo.GestorPontuacao;
import com.example.torremagica.modelo.Jogador;
import com.example.torremagica.modelo.PartidaJogo;
// APIs JavaFX para layout, controlos, teclado e estilos auxiliares
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import static com.example.torremagica.vista.Estilos.OURO;

/**
 * Sobreposição JavaFX apresentada no final da partida (vitória ou derrota),
 * exibindo o desfecho, métricas principais, estatísticas da corrida, posição no
 * ranking, eventual aviso de erro de persistência e ações para inspecionar o
 * tabuleiro, regressar ao menu principal ou iniciar uma nova partida.
 */
public final class FimJogoView extends StackPane {

    private final StackPane raiz;

    /**
     * Constrói o painel de resumo final de acordo com o resultado da partida,
     * os dados do ranking e as ações de continuação fornecidas.
     *
     * @param raiz           contentor {@link StackPane} principal onde a vista será sobreposta
     * @param partida        partida concluída cujo estado e estatísticas são apresentados
     * @param gestor         gestor de pontuação utilizado para consultar a pontuação máxima
     * @param posicaoRanking posição obtida no ranking (baseada em {@code 1}), ou valor
     *                       não positivo se não entrou na tabela
     * @param erroGravacao   mensagem de erro caso a gravação do ranking tenha falhado,
     *                       ou {@code null} se não houve erro
     * @param aoNovaPartida  ação executada ao iniciar uma nova partida após fechar a vista
     * @param aoMenu         ação executada ao regressar ao menu principal após fechar a vista
     */
    private FimJogoView(StackPane raiz, PartidaJogo partida, GestorPontuacao gestor, int posicaoRanking,
                        String erroGravacao, Runnable aoNovaPartida, Runnable aoMenu) {
        this.raiz = raiz;
        boolean vitoria = partida.getEstado() == EstadoPartida.VITORIA;
        Jogador jogador = partida.getJogador();

        setBackground(Estilos.fundo("#080514cc", 0));
        setFocusTraversable(true);

        // Define cor de destaque, mensagens e segundo cartão conforme vitória ou derrota.
        String cor;
        Label titulo;
        Label frase;
        VBox segundoCartao;
        if (vitoria) {
            cor = OURO;
            titulo = new Label("VITÓRIA!");
            frase = new Label("Derrotaste o Dragão Ancião e salvaste a princesa, " + jogador.getNome()
                    + " (" + jogador.getHeroi().getNome() + ")!");
            segundoCartao = cartao("BÓNUS DE VIDA", "+" + partida.getBonusVitoria(), "#9cff6b");
        } else {
            cor = "#ff6b6b";
            titulo = new Label("DERROTA");
            frase = new Label("Ficaste sem vidas e a princesa continua presa... Chegaste ao andar "
                    + partida.getAndarMaximo() + " de " + partida.getTotalAndares() + ".");
            segundoCartao = cartao("ANDAR MÁXIMO", partida.getAndarMaximo() + " / " + partida.getTotalAndares(), "#ff9f43");
        }
        Estilos.texto(titulo, cor, 42, true);
        Estilos.texto(frase, "#e6dcff", 15, false);
        frase.setWrapText(true);

        // Considera a pontuação atual caso supere o recorde previamente guardado.
        int maxima = gestor.getPontuacaoMaxima();
        if (jogador.getPontuacao() > maxima) {
            maxima = jogador.getPontuacao();
        }
        String posicao = "—";
        if (posicaoRanking > 0) {
            posicao = "#" + posicaoRanking;
        }

        HBox cartoes = new HBox(10,
                cartao("PONTUAÇÃO FINAL", "" + jogador.getPontuacao(), OURO),
                segundoCartao,
                cartao("PONTUAÇÃO MÁXIMA", "" + maxima, "#ffb3e6"),
                cartao("RANKING (TOP " + GestorPontuacao.TAMANHO_RANKING + ")", posicao, "#7df9ff"));
        cartoes.setAlignment(Pos.CENTER);

        Label estatisticas = new Label("⚔ " + partida.getMonstrosDerrotados() + " monstros   🏃 "
                + partida.getFugas() + " fugas   🃏 " + partida.getCartasJogadas() + " cartas   ✝ "
                + partida.getRenascimentos() + " renascimentos   ★ " + partida.getHeroisComprados()
                + " heróis comprados");
        Estilos.texto(estatisticas, Estilos.TEXTO_ETIQUETA, 13, false);

        VBox painel = new VBox(12, titulo, frase, cartoes, estatisticas);
        // Destaca o 1.º lugar no ranking e exibe aviso caso a gravação tenha falhado.
        if (posicaoRanking == 1) {
            Label recorde = new Label("★  NOVO RECORDE!  ★");
            Estilos.texto(recorde, Estilos.ROXO_ESCURO, 16, true);
            recorde.setBackground(Estilos.fundo(OURO, 16));
            recorde.setPadding(new Insets(6, 18, 6, 18));
            painel.getChildren().add(recorde);
        }
        if (erroGravacao != null) {
            Label erro = new Label("Atenção: " + erroGravacao);
            Estilos.texto(erro, "#ffcdd2", 12, false);
            painel.getChildren().add(erro);
        }

        // Botões para inspecionar o tabuleiro, regressar ao menu ou iniciar nova partida.
        Button verTabuleiro = new Button("Ver tabuleiro");
        Estilos.botaoSecundario(verTabuleiro);
        verTabuleiro.setOnAction(e -> fechar(null));
        Button menu = new Button("Menu principal");
        Estilos.botaoSecundario(menu);
        menu.setOnAction(e -> fechar(aoMenu));
        Button novaPartida = new Button("Nova partida");
        Estilos.botaoPrincipal(novaPartida);
        novaPartida.setOnAction(e -> fechar(aoNovaPartida));
        verTabuleiro.setPrefHeight(48);
        menu.setPrefHeight(48);
        novaPartida.setPrefHeight(48);
        verTabuleiro.setMinHeight(48);
        menu.setMinHeight(48);
        novaPartida.setMinHeight(48);
        HBox botoes = new HBox(12, verTabuleiro, menu, novaPartida);
        botoes.setAlignment(Pos.CENTER);
        botoes.setPadding(new Insets(6, 0, 0, 0));
        painel.getChildren().add(botoes);

        painel.setAlignment(Pos.CENTER);
        painel.setMaxWidth(720);
        painel.setMaxHeight(Region.USE_PREF_SIZE);
        painel.setPadding(new Insets(24, 24, 22, 24));
        painel.setBackground(Estilos.fundo(Estilos.gradiente("#241a45", "#1a1233"), 18));
        painel.setBorder(Estilos.borda(cor, 2, 18));
        painel.setEffect(Estilos.sombra("#000000cc", 30, 0.3, 8));
        getChildren().add(painel);

        // Permite fechar a sobreposição com ESC para ver o tabuleiro final.
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fechar(null);
            }
        });
    }

    /**
     * Cria e apresenta a vista final sobre o painel {@code raiz}, atribuindo-lhe
     * o foco de teclado para suportar atalhos como {@link KeyCode#ESCAPE}.
     *
     * @param raiz           contentor {@link StackPane} principal
     * @param partida        partida terminada a resumir
     * @param gestor         gestor de pontuação para consulta do recorde
     * @param posicaoRanking posição alcançada no ranking (ou valor não positivo se fora do top)
     * @param erroGravacao   mensagem de erro ao persistir o ranking, ou {@code null}
     * @param aoNovaPartida  ação a executar ao escolher nova partida
     * @param aoMenu         ação a executar ao escolher menu principal
     */
    public static void mostrar(StackPane raiz, PartidaJogo partida, GestorPontuacao gestor, int posicaoRanking,
                               String erroGravacao, Runnable aoNovaPartida, Runnable aoMenu) {
        FimJogoView fim = new FimJogoView(raiz, partida, gestor, posicaoRanking, erroGravacao,
                aoNovaPartida, aoMenu);
        raiz.getChildren().add(fim);
        fim.requestFocus();
    }

    /**
     * Remove esta sobreposição do painel raiz e executa a ação {@code depois},
     * caso não seja {@code null}.
     *
     * @param depois callback a executar após remover a vista (pode ser {@code null})
     */
    private void fechar(Runnable depois) {
        raiz.getChildren().remove(this);
        if (depois != null) {
            depois.run();
        }
    }

    /**
     * Cria um cartão visual compacto com título e valor em destaque para métricas
     * da partida.
     *
     * @param titulo rótulo superior do cartão
     * @param valor  valor principal apresentado em destaque
     * @param cor    cor aplicada ao texto do valor
     * @return contentor {@link VBox} estilizado representando o cartão
     */
    private VBox cartao(String titulo, String valor, String cor) {
        Label t = new Label(titulo);
        Estilos.texto(t, Estilos.TEXTO_SECUNDARIO, 11, true);
        Label v = new Label(valor);
        Estilos.texto(v, cor, 26, true);
        VBox c = new VBox(2, t, v);
        c.setAlignment(Pos.CENTER);
        c.setPadding(new Insets(10, 12, 10, 12));
        c.setMinWidth(150);
        Estilos.caixa(c, "#ffffff0f", "#ffffff26", 12);
        return c;
    }
}