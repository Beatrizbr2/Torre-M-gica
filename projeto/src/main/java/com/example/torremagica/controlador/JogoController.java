package com.example.torremagica.controlador;

// Modelo e regras principais do jogo
import com.example.torremagica.modelo.EstadoPartida;
import com.example.torremagica.modelo.GestorPontuacao;
import com.example.torremagica.modelo.Jogador;
import com.example.torremagica.modelo.PartidaJogo;
import com.example.torremagica.modelo.ResultadoJogada;
// Cartas e exceções do domínio
import com.example.torremagica.modelo.cartas.Carta;
import com.example.torremagica.modelo.cartas.CartaComEscolha;
import com.example.torremagica.modelo.cartas.TipoCarta;
import com.example.torremagica.modelo.excecoes.AcaoInvalidaException;
import com.example.torremagica.modelo.excecoes.PontuacaoException;
import com.example.torremagica.modelo.herois.TipoHeroi;
// Componentes visuais e estilos da interface
import com.example.torremagica.vista.BarraVidaView;
import com.example.torremagica.vista.DadoView;
import com.example.torremagica.vista.Estilos;
import com.example.torremagica.vista.Estilos.TipoMensagem;
import com.example.torremagica.vista.FimJogoView;
import com.example.torremagica.vista.Ilustracoes;
import com.example.torremagica.vista.LojaView;
import com.example.torremagica.vista.RegrasView;
import com.example.torremagica.vista.TorreView;
// Animações, thread UI e controlos JavaFX
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Controlador JavaFX responsável pelo ecrã principal de jogo da Torre Mágica.
 * Coordena a interação do utilizador (tirar cartas, efetuar escolhas, lançar o dado,
 * aceder ao acampamento/loja e reiniciar ou sair), atualiza os elementos visuais e
 * sincroniza o estado da interface com {@link PartidaJogo} e {@link GestorPontuacao}.
 */
public class JogoController {

    private static final int MAXIMO_HISTORICO = 12;
    private static final double TAMANHO_ILUSTRACAO = 115;

    // Elementos de informação do jogador e da partida.
    @FXML private Label lblJogador;
    @FXML private Label lblDificuldade;
    @FXML private Label lblAndar;
    @FXML private Label lblZona;
    @FXML private Label lblVidas;
    @FXML private Label lblCarteira;
    @FXML private Label lblVida;
    @FXML private StackPane contentorVida;
    @FXML private Label lblPontuacao;
    @FXML private Label lblRecorde;

    // Contentor principal do ecrã.
    @FXML private StackPane raiz;

    // Contentor visual da torre.
    @FXML private StackPane contentorTorre;

    // Elementos da carta atual.
    @FXML private VBox painelCarta;
    @FXML private Label lblTipoCarta;
    @FXML private StackPane contentorIlustracao;
    @FXML private Label lblNomeCarta;
    @FXML private Label lblDescricaoCarta;
    @FXML private Label lblDetalhesCarta;

    // Controlos do dado, ações e histórico.
    @FXML private StackPane contentorDado;
    @FXML private Button btnTirarCarta;
    @FXML private Button btnLancarDado;
    @FXML private Label lblMensagem;
    @FXML private Label lblEfeitos;
    @FXML private VBox caixaHistorico;

    // Painel de opções para cartas com escolha.
    @FXML private VBox caixaEscolha;
    @FXML private Label lblPergunta;
    @FXML private HBox caixaOpcoes;

    private PartidaJogo partida;
    private GestorPontuacao gestorPontuacao;
    private TorreView torre;
    private TipoHeroi heroiDesenhado;
    private DadoView dado;
    private BarraVidaView barraVida;
    private boolean animacaoEmCurso;

    /**
     * Inicializa os componentes visuais auxiliares (dado e barra de vida) após o
     * carregamento do FXML.
     */
    @FXML
    private void initialize() {
        dado = new DadoView();
        contentorDado.getChildren().setAll(dado);
        barraVida = new BarraVidaView();
        contentorVida.getChildren().setAll(barraVida);
    }

    /**
     * Prepara e inicia o ecrã de jogo para uma nova partida.
     *
     * @param partida         instância da partida a decorrer
     * @param gestorPontuacao gestor responsável pela consulta e registo de recordes
     */
    public void iniciar(PartidaJogo partida, GestorPontuacao gestorPontuacao) {
        this.partida = partida;
        this.gestorPontuacao = gestorPontuacao;
        this.animacaoEmCurso = false;

        // Cria a torre visual de acordo com o herói escolhido.
        heroiDesenhado = partida.getJogador().getHeroi().getTipo();
        torre = new TorreView(heroiDesenhado);
        contentorTorre.getChildren().setAll(torre);
        torre.posicionar(partida.getAndarAtual());

        caixaHistorico.getChildren().clear();
        dado.mostrarDesconhecido();
        mostrarVersoCarta();
        esconderEscolha();
        mostrarMensagem(partida.getJogador().getHeroi().getNome() + ", a princesa está presa no topo da torre, "
                + "no andar " + partida.getTotalAndares() + ". Há acampamentos de 10 em 10 andares e o Troll espera-te no andar "
                + partida.getAndarDoTroll()
                + "! Tira a primeira carta.", TipoMensagem.NORMAL);
        atualizarInterface();
    }

    /**
     * Processa o clique no botão de tirar carta ou, quando em acampamento,
     * prossegue a subida para o andar seguinte.
     */
    @FXML
    private void onTirarCarta() {
        if (animacaoEmCurso) {
            return;
        }
        // No acampamento, este botão avança para o próximo andar.
        if (partida.getEstado() == EstadoPartida.NO_ACAMPAMENTO) {
            continuarSubida();
            return;
        }
        try {
            Carta carta = partida.tirarCarta();
            mostrarCarta(carta);
            animarCarta();
            dado.mostrarDesconhecido();
            torre.revelarCarta(carta);
            // Algumas cartas exigem uma decisão antes de lançar o dado.
            if (partida.getEstado() == EstadoPartida.AGUARDA_ESCOLHA) {
                mostrarEscolha((CartaComEscolha) carta);
                mostrarMensagem("Andar " + partida.getAndarAtual() + ": " + carta.getNome()
                        + "! Primeiro escolhe o que fazer.", TipoMensagem.AVISO);
            } else if (partida.getAndarAtual() == partida.getTotalAndares()) {
                mostrarMensagem("Último andar: o Dragão Ancião acordou! Derrota-o para salvares a princesa!",
                        TipoMensagem.AVISO);
            } else if (partida.getAndarAtual() == partida.getAndarDoTroll() && !partida.isTrollDerrotado()) {
                mostrarMensagem("O Troll da Ponte bloqueia o caminho! Não se pode fugir dele.",
                        TipoMensagem.AVISO);
            } else {
                mostrarMensagem("Andar " + partida.getAndarAtual() + ": " + carta.getNome()
                        + "! Lança o dado para enfrentar a carta.", TipoMensagem.NORMAL);
            }
        } catch (AcaoInvalidaException e) {
            mostrarMensagem(e.getMessage(), TipoMensagem.AVISO);
        }
        atualizarInterface();
    }

    /**
     * Processa o clique no botão de lançar o dado ou, quando em acampamento,
     * abre a loja do acampamento.
     */
    @FXML
    private void onLancarDado() {
        if (animacaoEmCurso) {
            return;
        }
        // No acampamento, este botão abre a loja.
        if (partida.getEstado() == EstadoPartida.NO_ACAMPAMENTO) {
            abrirLoja();
            return;
        }
        try {
            ResultadoJogada jogada = partida.lancarDado();
            // Bloqueia ações até terminar a animação do dado.
            animacaoEmCurso = true;
            atualizarBotoes();
            dado.rolar(jogada.getValorDado(), () -> mostrarResultado(jogada));
        } catch (AcaoInvalidaException e) {
            mostrarMensagem(e.getMessage(), TipoMensagem.AVISO);
        }
    }

    /**
     * Reinicia a partida mantendo o nome do jogador e a dificuldade atual,
     * pedindo confirmação caso exista uma partida em curso.
     */
    @FXML
    private void onNovaPartida() {
        if (animacaoEmCurso) {
            return;
        }
        if (partidaEmCurso()) {
            boolean sim = Alertas.confirmar("Nova partida",
                    "A partida atual vai ser abandonada. Queres mesmo começar de novo?");
            if (!sim) {
                return;
            }
        }
        iniciar(new PartidaJogo(partida.getJogador().getNome(), partida.getDificuldade()), gestorPontuacao);
    }

    /**
     * Navega de volta para o menu principal, pedindo confirmação se a partida
     * estiver a decorrer.
     */
    @FXML
    private void onMenu() {
        if (animacaoEmCurso) {
            return;
        }
        if (partidaEmCurso()) {
            boolean sim = Alertas.confirmar("Voltar ao menu",
                    "A partida atual vai ser abandonada. Queres mesmo voltar ao menu?");
            if (!sim) {
                return;
            }
        }
        Navegador.mostrarMenu(partida.getJogador().getNome(), partida.getDificuldade());
    }

    /**
     * Abre a janela de regras do jogo sobre o contentor principal.
     */
    @FXML
    private void onRegras() {
        RegrasView.mostrar(raiz);
    }

    /**
     * Apresenta a pergunta e os botões de opção correspondentes a uma {@link CartaComEscolha}.
     *
     * @param carta carta que requer escolha do jogador
     */
    private void mostrarEscolha(CartaComEscolha carta) {
        lblPergunta.setText(carta.getPergunta());
        Estilos.texto(lblPergunta, Estilos.OURO_CLARO, 15, true);
        caixaOpcoes.getChildren().clear();
        String[] opcoes = carta.getOpcoes();
        for (int i = 0; i < opcoes.length; i++) {
            int indice = i;
            Button botao = new Button(opcoes[i]);
            Estilos.botaoAcao(botao);
            Estilos.destacar(botao, true);
            botao.setOnAction(e -> onEscolher(indice));
            caixaOpcoes.getChildren().add(botao);
        }
        caixaEscolha.setVisible(true);
        caixaEscolha.setManaged(true);
        ScaleTransition aparecer = new ScaleTransition(Duration.millis(200), caixaEscolha);
        aparecer.setFromX(0.6);
        aparecer.setFromY(0.6);
        aparecer.setToX(1);
        aparecer.setToY(1);
        aparecer.play();
    }

    /**
     * Oculta o painel de escolha e remove os botões de opção criados anteriormente.
     */
    private void esconderEscolha() {
        caixaEscolha.setVisible(false);
        caixaEscolha.setManaged(false);
        caixaOpcoes.getChildren().clear();
    }

    /**
     * Regista a opção selecionada pelo jogador na carta atual e atualiza a interface.
     *
     * @param opcao índice da opção escolhida
     */
    private void onEscolher(int opcao) {
        if (animacaoEmCurso) {
            return;
        }
        try {
            String texto = ((CartaComEscolha) partida.getCartaAtual()).getOpcoes()[opcao];
            partida.escolher(opcao);
            esconderEscolha();
            lblDetalhesCarta.setText(partida.getCartaAtual().getDetalhes().replace("   ", "\n"));
            mostrarMensagem("Escolheste: " + texto + ". Agora lança o dado!", TipoMensagem.NORMAL);
        } catch (AcaoInvalidaException e) {
            mostrarMensagem(e.getMessage(), TipoMensagem.AVISO);
        }
        atualizarInterface();
    }

    /**
     * Apresenta o resultado da jogada na mensagem, no histórico e na animação da torre.
     *
     * @param jogada resultado produzido pela resolução da jogada atual
     */
    private void mostrarResultado(ResultadoJogada jogada) {
        boolean sucesso = jogada.getResultadoCarta().isSucesso();

        String pontos = "";
        if (jogada.getPontosGanhos() > 0) {
            pontos = "  (+" + jogada.getPontosGanhos() + " pontos)";
        }

        // Indica se o valor do dado sofreu alteração por bónus ou efeito.
        String dadoTexto = "" + jogada.getValorDado();
        String extra = "";
        if (jogada.getValorEfetivo() != jogada.getValorDado()) {
            dadoTexto = jogada.getValorDado() + "→" + jogada.getValorEfetivo();
            extra = "  (dado " + dadoTexto + ")";
        }

        // Acrescenta detalhes conforme o impacto no andar ou na vida.
        if (jogada.isRenasceu()) {
            extra = extra + "  Ficaste sem vida! Perdes uma vida e metade dos pontos para gastar, e renasces no andar "
                    + jogada.getAndarDepois() + ".";
        } else if (jogada.isProtegidoPeloHeroi()) {
            extra = extra + "  Um escudo mágico impediu-te de descer!";
        } else if (jogada.subiu()) {
            extra = extra + "  Sobes para o andar " + jogada.getAndarDepois() + ".";
        } else if (jogada.desceu()) {
            extra = extra + "  Desces para o andar " + jogada.getAndarDepois() + ".";
        }

        if (sucesso) {
            mostrarMensagem(jogada.getMensagem() + pontos + extra, TipoMensagem.SUCESSO);
            adicionarHistorico("✔ " + jogada.getCarta().getNome() + " · dado " + dadoTexto + pontos, true);
        } else {
            mostrarMensagem(jogada.getMensagem() + pontos + extra, TipoMensagem.FALHA);
            adicionarHistorico("✘ " + jogada.getCarta().getNome() + " · dado " + dadoTexto + pontos, false);
        }
        if (jogada.isRenasceu()) {
            adicionarHistorico("✝ Renasceste no andar " + jogada.getAndarDepois(), false);
        }

        if (jogada.getVariacaoVida() < 0) {
            tremer(painelCarta);
        }
        atualizarInterface();

        // Pequena pausa antes de animar a resolução na torre.
        PauseTransition pausa = new PauseTransition(Duration.millis(200));
        pausa.setOnFinished(e -> torre.resolverJogada(jogada, partida.getEstado(), () -> fimDasAnimacoes()));
        pausa.play();
    }

    /**
     * Finaliza o bloqueio de animação e encaminha o fluxo conforme o estado da partida
     * (acampamento/loja, próximo turno ou fim de jogo).
     */
    private void fimDasAnimacoes() {
        animacaoEmCurso = false;
        if (partida.getEstado() == EstadoPartida.NO_ACAMPAMENTO) {
            mostrarAcampamento();
            atualizarInterface();
            abrirLoja();
            return;
        }
        if (!partida.isTerminada()) {
            mostrarVersoCarta();
        }
        atualizarInterface();
        if (partida.isTerminada()) {
            // Agenda o ecrã final para depois do ciclo de animação atual.
            Platform.runLater(() -> terminarPartida());
        }
    }

    /**
     * Abre a vista da loja no acampamento atual.
     */
    private void abrirLoja() {
        new LojaView(partida, () -> aposCompra(), () -> continuarSubida()).mostrarEm(raiz);
    }

    /**
     * Atualiza o herói visual na torre, o histórico e os indicadores após uma compra na loja.
     */
    private void aposCompra() {
        TipoHeroi atual = partida.getJogador().getHeroi().getTipo();
        // Atualiza o visual do herói caso tenha sido trocado na loja.
        if (atual != heroiDesenhado) {
            heroiDesenhado = atual;
            torre.trocarHeroi(atual);
            adicionarHistorico("★ Agora és " + partida.getJogador().getHeroi().getNome() + "!", true);
        }
        if (partida.getEstado() == EstadoPartida.NO_ACAMPAMENTO) {
            lblDetalhesCarta.setText("◆ " + partida.getJogador().getCarteira() + " pontos para gastar");
        }
        atualizarInterface();
    }

    /**
     * Sai do acampamento e anima a subida do jogador para o andar seguinte.
     */
    private void continuarSubida() {
        try {
            partida.sairDoAcampamento();
        } catch (AcaoInvalidaException e) {
            mostrarMensagem(e.getMessage(), TipoMensagem.AVISO);
            return;
        }
        animacaoEmCurso = true;
        atualizarBotoes();
        torre.irPara(partida.getAndarAtual(), () -> {
            animacaoEmCurso = false;
            mostrarVersoCarta();
            mostrarMensagem("Andar " + partida.getAndarAtual() + " (" + partida.getZona().getNome()
                    + "). Tira a próxima carta!", TipoMensagem.NORMAL);
            atualizarInterface();
        });
    }

    /**
     * Atualiza o painel central para refletir o estado de acampamento e ponto de renascimento.
     */
    private void mostrarAcampamento() {
        Estilos.carta(painelCarta, TipoCarta.DESCANSO, 16, 3);
        lblTipoCarta.setText("ACAMPAMENTO");
        contentorIlustracao.getChildren().setAll(Ilustracoes.acampamento(TAMANHO_ILUSTRACAO));
        lblNomeCarta.setText("Andar " + partida.getAndarAtual());
        lblDescricaoCarta.setText("Ponto de renascimento guardado. Compra heróis, poções e vidas na loja.");
        lblDetalhesCarta.setText("◆ " + partida.getJogador().getCarteira() + " pontos para gastar");
        mostrarMensagem("Chegaste ao acampamento do andar " + partida.getAndarAtual()
                + "! Daqui para cima já não voltas para trás: se caíres, renasces no andar "
                + (partida.getAndarAtual() + 1) + ".", TipoMensagem.SUCESSO);
    }

    /**
     * Sincroniza etiquetas de jogador, andar, vida, carteira, pontuação, recorde,
     * efeitos ativos e estado dos botões com os dados atuais da partida.
     */
    private void atualizarInterface() {
        Jogador jogador = partida.getJogador();
        lblJogador.setText(jogador.getNome() + " · " + jogador.getHeroi().getNome());
        lblDificuldade.setText(partida.getDificuldade().getNome());
        lblAndar.setText(partida.getAndarAtual() + " / " + partida.getTotalAndares());
        lblZona.setText(partida.getZona().getNome());
        String coracoes = "";
        for (int i = 0; i < jogador.getVidas(); i++) {
            coracoes = coracoes + "♥";
        }
        lblVidas.setText(coracoes);
        lblCarteira.setText(String.valueOf(jogador.getCarteira()));
        lblVida.setText(jogador.getVida() + " / " + jogador.getVidaMaxima());
        lblPontuacao.setText(String.valueOf(jogador.getPontuacao()));

        double percentagemVida = (double) jogador.getVida() / jogador.getVidaMaxima();
        barraVida.setPercentagem(percentagemVida);

        // Compara a pontuação atual com o recorde registado.
        int recorde = gestorPontuacao.getPontuacaoMaxima();
        if (jogador.getPontuacao() > recorde) {
            recorde = jogador.getPontuacao();
        }
        lblRecorde.setText(String.valueOf(recorde));

        atualizarEfeitos();
        atualizarBotoes();
    }

    /**
     * Atualiza a indicação de efeitos ativos do jogador (bênçãos e estados do herói).
     */
    private void atualizarEfeitos() {
        String efeitos = "";
        if (partida.getCartasComBencao() > 0) {
            efeitos = "✨ Bênção +1 no dado (" + partida.getCartasComBencao() + " cartas)";
        }
        String estadoHeroi = partida.getJogador().getHeroi().getEstado();
        if (estadoHeroi != null && !estadoHeroi.isEmpty()) {
            if (!efeitos.isEmpty()) {
                efeitos = efeitos + "\n";
            }
            efeitos = efeitos + "🛡 " + estadoHeroi;
        }
        lblEfeitos.setText(efeitos);
        Estilos.texto(lblEfeitos, Estilos.TEXTO_ETIQUETA, 12, false);
    }

    /**
     * Atualiza o texto, o estado ativo/desativado e o destaque visual dos controlos principais.
     */
    private void atualizarBotoes() {
        boolean bloqueado = animacaoEmCurso || partida.isTerminada();
        btnTirarCarta.setDisable(bloqueado);
        btnLancarDado.setDisable(bloqueado);
        caixaOpcoes.setDisable(bloqueado);

        EstadoPartida estado = partida.getEstado();
        boolean acampamento = estado == EstadoPartida.NO_ACAMPAMENTO;
        if (acampamento) {
            btnTirarCarta.setText("1. Continuar a subida ▲");
            btnLancarDado.setText("2. Abrir a loja");
        } else {
            btnTirarCarta.setText("1. Tirar carta");
            btnLancarDado.setText("2. Lançar dado");
        }
        Estilos.destacar(btnTirarCarta, !bloqueado && (estado == EstadoPartida.AGUARDA_CARTA || acampamento));
        Estilos.destacar(btnLancarDado, !bloqueado && estado == EstadoPartida.AGUARDA_DADO);
    }

    /**
     * Preenche o painel de carta com a ilustração, nome, descrição e detalhes da carta revelada.
     *
     * @param carta carta a apresentar na interface
     */
    private void mostrarCarta(Carta carta) {
        Estilos.carta(painelCarta, carta.getTipo(), 16, 3);
        lblTipoCarta.setText(carta.getTipo().getNome().toUpperCase());
        contentorIlustracao.getChildren().setAll(Ilustracoes.paraCarta(carta, TAMANHO_ILUSTRACAO));
        lblNomeCarta.setText(carta.getNome());
        lblDescricaoCarta.setText(carta.getDescricao());
        lblDetalhesCarta.setText(carta.getDetalhes().replace("   ", "\n"));
    }

    /**
     * Repõe o painel de carta para o estado de verso/aguardar nova carta no andar atual.
     */
    private void mostrarVersoCarta() {
        Estilos.carta(painelCarta, null, 16, 3);
        lblTipoCarta.setText("TORRE MÁGICA");
        Label interrogacao = new Label("?");
        Estilos.texto(interrogacao, Estilos.OURO, 64, true);
        contentorIlustracao.getChildren().setAll(interrogacao);
        lblNomeCarta.setText("Andar " + partida.getAndarAtual());
        lblDescricaoCarta.setText("Tira uma carta para descobrir o que te espera neste andar.");
        lblDetalhesCarta.setText("");
    }

    /**
     * Apresenta uma mensagem de feedback ao utilizador aplicando o estilo correspondente ao tipo.
     *
     * @param texto texto da mensagem
     * @param tipo  categoria visual da mensagem
     */
    private void mostrarMensagem(String texto, TipoMensagem tipo) {
        lblMensagem.setText(texto);
        Estilos.mensagem(lblMensagem, tipo);
    }

    /**
     * Insere uma nova linha no topo do histórico de jogadas e limita o número de entradas visíveis.
     *
     * @param texto   descrição resumida da jogada ou evento
     * @param sucesso {@code true} se o evento foi favorável, {@code false} caso contrário
     */
    private void adicionarHistorico(String texto, boolean sucesso) {
        Label linha = new Label(texto);
        if (sucesso) {
            Estilos.texto(linha, "#b9f6ca", 13, false);
        } else {
            Estilos.texto(linha, "#ffcdd2", 13, false);
        }
        linha.setWrapText(true);
        linha.setMinHeight(Region.USE_PREF_SIZE);
        linha.setPadding(new Insets(5, 8, 5, 8));
        linha.setMaxWidth(Double.MAX_VALUE);
        linha.setBackground(Estilos.fundo("#ffffff1a", 6));
        if (!caixaHistorico.getChildren().isEmpty()) {
            Label anterior = (Label) caixaHistorico.getChildren().get(0);
            anterior.setBackground(null);
        }
        caixaHistorico.getChildren().add(0, linha);
        // Mantém apenas os registos mais recentes no histórico.
        if (caixaHistorico.getChildren().size() > MAXIMO_HISTORICO) {
            caixaHistorico.getChildren().remove(MAXIMO_HISTORICO);
        }
    }

    /**
     * Verifica se a partida já progrediu além do estado inicial e ainda não terminou.
     *
     * @return {@code true} se a partida estiver a decorrer com progresso registado,
     *         {@code false} caso contrário
     */
    private boolean partidaEmCurso() {
        if (partida.isTerminada()) {
            return false;
        }
        return partida.getAndarAtual() > 1 || partida.getEstado() == EstadoPartida.AGUARDA_DADO;
    }

    /**
     * Executa uma animação de viragem horizontal no painel da carta.
     */
    private void animarCarta() {
        ScaleTransition virar = new ScaleTransition(Duration.millis(250), painelCarta);
        virar.setFromX(0.0);
        virar.setToX(1.0);
        virar.play();
    }

    /**
     * Aplica uma animação curta de tremor horizontal num nó JavaFX.
     *
     * @param no elemento visual a animar
     */
    private void tremer(Node no) {
        TranslateTransition t = new TranslateTransition(Duration.millis(50), no);
        t.setFromX(-6);
        t.setToX(6);
        t.setAutoReverse(true);
        t.setCycleCount(6);
        t.setOnFinished(e -> no.setTranslateX(0));
        t.play();
    }

    /**
     * Regista a pontuação final (se possível) e abre o ecrã de conclusão da partida.
     */
    private void terminarPartida() {
        Jogador jogador = partida.getJogador();
        boolean vitoria = partida.getEstado() == EstadoPartida.VITORIA;

        int posicaoRanking = 0;
        String erroGravacao = null;
        // Tenta guardar a pontuação final no ranking.
        try {
            posicaoRanking = gestorPontuacao.registarPontuacao(jogador.getNome(), jogador.getHeroi().getNome(),
                    partida.getDificuldade().getNome(), partida.getAndarMaximo(), jogador.getPontuacao());
        } catch (PontuacaoException e) {
            erroGravacao = e.getMessage();
        }
        atualizarInterface();

        if (vitoria) {
            mostrarMensagem("Vitória! Salvaste a princesa!", TipoMensagem.SUCESSO);
        } else {
            mostrarMensagem("Derrota... A torre venceu desta vez.", TipoMensagem.FALHA);
        }

        FimJogoView.mostrar(raiz, partida, gestorPontuacao, posicaoRanking, erroGravacao,
                () -> onNovaPartida(), () -> onMenu());
    }
}