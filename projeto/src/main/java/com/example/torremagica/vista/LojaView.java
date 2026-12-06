package com.example.torremagica.vista;

// Classes do modelo para artigos da loja, jogador, partida, tipos de carta e exceção de compra
import com.example.torremagica.modelo.ArtigoHeroi;
import com.example.torremagica.modelo.ArtigoLoja;
import com.example.torremagica.modelo.ArtigoPocao;
import com.example.torremagica.modelo.Jogador;
import com.example.torremagica.modelo.PartidaJogo;
import com.example.torremagica.modelo.cartas.TipoCarta;
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;
// Componentes de layout e controlos JavaFX
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;

import static com.example.torremagica.vista.Estilos.OURO;
import static com.example.torremagica.vista.Estilos.TEXTO_SECUNDARIO;

/**
 * Janela modal sobreposta ({@link JanelaSobreposta}) que representa a loja do
 * acampamento nos andares de descanso da Torre Mágica, permitindo consultar o
 * estado do jogador, comprar ou equipar artigos e prosseguir com a subida.
 */
public class LojaView extends JanelaSobreposta {

    // Referência à partida ativa, callbacks externos e feedback visual da última operação.
    private final PartidaJogo partida;
    private final Runnable aoComprar;
    private final Runnable aoContinuar;
    private String mensagem = "";
    private boolean mensagemErro;

    /**
     * Cria a janela da loja para o andar atual da partida e regista as ações
     * executadas após uma compra válida e ao continuar a subida.
     *
     * @param partida     partida em curso onde as compras são efetuadas
     * @param aoComprar   callback opcional executado quando uma compra/troca é
     *                    concluída com sucesso (pode ser {@code null})
     * @param aoContinuar callback opcional executado ao sair do acampamento para
     *                    continuar a subida (pode ser {@code null})
     */
    public LojaView(PartidaJogo partida, Runnable aoComprar, Runnable aoContinuar) {
        super("Acampamento do andar " + partida.getAndarAtual(),
                "Ponto de renascimento guardado! Gasta os teus pontos antes de continuar.", 860, 600);
        this.partida = partida;
        this.aoComprar = aoComprar;
        this.aoContinuar = aoContinuar;
    }

    /**
     * Cria o ícone ilustrativo do acampamento apresentado no cabeçalho da janela.
     *
     * @return nó gráfico {@link Node} com a ilustração do acampamento
     */
    @Override
    protected Node criarIcone() {
        return Ilustracoes.acampamento(56);
    }

    /**
     * Constrói o corpo da loja com o resumo da carteira e estado do jogador, os
     * cartões dos artigos disponíveis e a mensagem de feedback da última ação.
     *
     * @return nó gráfico {@link Node} com o conteúdo principal da loja
     */
    @Override
    protected Node criarConteudo() {
        Jogador j = partida.getJogador();
        Label carteira = texto("◆ " + j.getCarteira() + " pontos para gastar", OURO, 18, true);
        Label estado = texto("❤ " + j.getVida() + " / " + j.getVidaMaxima() + "    ♥ × " + j.getVidas()
                + "    Herói: " + j.getHeroi().getNome(), Estilos.TEXTO, 15, false);
        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);
        HBox topo = new HBox(12, carteira, espaco, estado);
        topo.setAlignment(Pos.CENTER_LEFT);

        HBox artigos = new HBox(12);
        artigos.setAlignment(Pos.CENTER);
        for (ArtigoLoja artigo : partida.getArtigosLoja()) {
            artigos.getChildren().add(cartao(artigo));
        }

        String corAviso = "#86c79a";
        if (mensagemErro) {
            corAviso = "#ff8a80";
        }
        Label aviso = texto(mensagem, corAviso, 15, true);
        aviso.setWrapText(true);
        VBox caixa = new VBox(14, topo, artigos, aviso);
        caixa.setAlignment(Pos.TOP_CENTER);
        return caixa;
    }

    /**
     * Cria o cartão visual de um {@link ArtigoLoja} com ilustração, nome,
     * descrição, preço ajustado e botão de compra/equipamento.
     *
     * @param artigo artigo da loja a representar no cartão
     * @return contentor {@link VBox} estilizado correspondente ao artigo
     */
    private VBox cartao(ArtigoLoja artigo) {
        Node desenho;
        if (artigo instanceof ArtigoHeroi) {
            ArtigoHeroi heroi = (ArtigoHeroi) artigo;
            desenho = Ilustracoes.heroi(heroi.getTipo(), 86);
        } else if (artigo instanceof ArtigoPocao) {
            desenho = Ilustracoes.porNome("Elixir Mágico", TipoCarta.POCAO, 86);
        } else {
            desenho = Ilustracoes.coracao(70);
        }
        Label nome = texto(artigo.getNome(), Estilos.BRANCO, 16, true);
        Label descricao = texto(artigo.getDescricao(), TEXTO_SECUNDARIO, 12, false);
        descricao.setWrapText(true);
        descricao.setTextAlignment(TextAlignment.CENTER);
        // Altura fixa para alinhar preços e botões na base de todos os cartões.
        descricao.setMinHeight(72);
        descricao.setPrefHeight(72);
        descricao.setMaxHeight(72);
        descricao.setAlignment(Pos.TOP_CENTER);
        StackPane caixaDesenho = new StackPane(desenho);
        caixaDesenho.setMinHeight(104);
        caixaDesenho.setPrefHeight(104);
        caixaDesenho.setAlignment(Pos.BOTTOM_CENTER);
        int preco = artigo.getPreco(partida);
        String textoPreco = preco + " pts";
        if (preco == 0) {
            textoPreco = "Grátis";
        }
        Label lblPreco = texto(textoPreco, OURO, 16, true);

        String acao = artigo.getAcao(partida);
        Button botao = new Button(acao);
        Estilos.botaoAcao(botao);
        boolean emUso = "Em uso".equals(acao);
        boolean semPontos = preco > partida.getJogador().getCarteira();
        botao.setDisable(emUso);
        Estilos.destacar(botao, !emUso && !semPontos);
        botao.setMaxWidth(Double.MAX_VALUE);
        botao.setMinHeight(46);
        botao.setPrefHeight(46);
        botao.setOnAction(e -> comprar(artigo));

        // Espaçador flexível para empurrar preço e botão para o fundo do cartão.
        Region empurrar = new Region();
        VBox.setVgrow(empurrar, Priority.ALWAYS);
        VBox cartao = new VBox(6, caixaDesenho, nome, descricao, empurrar, lblPreco, botao);
        cartao.setAlignment(Pos.TOP_CENTER);
        cartao.setPadding(new Insets(10));
        cartao.setPrefWidth(152);
        cartao.setMinWidth(152);
        if (emUso) {
            Estilos.caixa(cartao, "#f4d35e1f", OURO, 12);
        } else {
            Estilos.caixa(cartao, "#ffffff0d", "#ffffff22", 12);
        }
        return cartao;
    }

    /**
     * Tenta adquirir ou equipar o {@code artigo} na partida atual, atualizando a
     * mensagem de sucesso ou erro, notificando {@code aoComprar} quando aplicável
     * e refrescando o conteúdo da janela.
     *
     * @param artigo artigo selecionado para compra ou equipamento
     */
    private void comprar(ArtigoLoja artigo) {
        // Distingue a primeira compra de um herói da simples troca para um já adquirido.
        boolean jaEra = false;
        if (artigo instanceof ArtigoHeroi) {
            ArtigoHeroi heroi = (ArtigoHeroi) artigo;
            jaEra = partida.temHeroi(heroi.getTipo());
        }
        try {
            partida.comprar(artigo);
            if (jaEra) {
                mensagem = "Agora jogas com o " + artigo.getNome() + "!";
            } else {
                mensagem = "Compraste: " + artigo.getNome() + "!";
            }
            mensagemErro = false;
            if (aoComprar != null) {
                aoComprar.run();
            }
        } catch (CompraInvalidaException ex) {
            mensagem = ex.getMessage();
            mensagemErro = true;
        }
        atualizarConteudo();
    }

    /**
     * Cria o rodapé da loja com os botões para fechar a janela ou prosseguir
     * para o próximo andar da torre.
     *
     * @return nó gráfico {@link Node} correspondente ao rodapé
     */
    @Override
    protected Node criarRodape() {
        Button ficar = new Button("Fechar a loja");
        Estilos.botaoSecundario(ficar);
        ficar.setOnAction(e -> fechar());
        Button continuar = new Button("Continuar a subida ▲");
        Estilos.botaoPrincipal(continuar);
        continuar.setOnAction(e -> {
            fechar();
            if (aoContinuar != null) {
                aoContinuar.run();
            }
        });
        for (Button b : new Button[]{ficar, continuar}) {
            b.setMinHeight(52);
            b.setPrefHeight(52);
        }
        HBox rodape = new HBox(10, ficar, continuar);
        rodape.setAlignment(Pos.CENTER_RIGHT);
        return rodape;
    }
}