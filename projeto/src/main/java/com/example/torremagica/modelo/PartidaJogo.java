package com.example.torremagica.modelo;

// Cartas, tipos, exceções do domínio e heróis
import com.example.torremagica.modelo.cartas.Carta;
import com.example.torremagica.modelo.cartas.CartaComEscolha;
import com.example.torremagica.modelo.cartas.CartaFada;
import com.example.torremagica.modelo.cartas.TipoCarta;
import com.example.torremagica.modelo.excecoes.AcaoInvalidaException;
import com.example.torremagica.modelo.excecoes.CompraInvalidaException;
import com.example.torremagica.modelo.herois.Heroi;
import com.example.torremagica.modelo.herois.TipoHeroi;

// Coleções utilitárias do Java
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Coordena o ciclo de vida, as regras, a máquina de estados, a movimentação
 * entre andares, as estatísticas e a loja de acampamento de uma partida na
 * Torre Mágica.
 */
public class PartidaJogo {

    /** Número total de andares da torre (o último corresponde ao topo/chefe final). */
    public static final int TOTAL_ANDARES = 50;

    /** Percentagem da vida máxima recuperada na primeira visita a um acampamento. */
    public static final int CURA_ACAMPAMENTO = 40;

    // Componentes centrais da partida, posição e estado atual.
    private final Jogador jogador;
    private final Dificuldade dificuldade;
    private final Baralho baralho;
    private final Dado dado;
    private int andarAtual;
    private Carta cartaAtual;
    private EstadoPartida estado;
    private int bonusVitoria;

    // Duração restante da bênção da fada (+1 no dado).
    private int cartasComBencao;

    // Contadores estatísticos da partida e progresso contra o Troll.
    private int monstrosDerrotados;
    private int fugas;
    private int cartasJogadas;
    private boolean trollDerrotado;

    // Checkpoints, vidas, heróis desbloqueados e catálogo da loja.
    private int ultimoAcampamento;
    private int andarMaximo;
    private int mortes;
    private int vidasCompradas;
    private final Set<Integer> acampamentosVisitados = new HashSet<>();
    private final Map<TipoHeroi, Heroi> herois = new EnumMap<>(TipoHeroi.class);
    private final List<ArtigoLoja> artigosLoja = new ArrayList<>();

    /**
     * Inicia uma nova partida com um {@link Baralho} associado à dificuldade
     * escolhida e um {@link Dado} equilibrado de {@code 6} faces.
     *
     * @param nomeJogador nome do jogador
     * @param dificuldade nível de dificuldade da partida (não pode ser {@code null})
     * @throws IllegalArgumentException se {@code dificuldade} ou os dados do jogador
     *                                  forem inválidos
     */
    public PartidaJogo(String nomeJogador, Dificuldade dificuldade) {
        this(nomeJogador, dificuldade, criarBaralho(dificuldade), new Dado(6));
    }

    /**
     * Cria o baralho correspondente à dificuldade indicada, devolvendo {@code null}
     * quando a dificuldade é nula para permitir a validação centralizada no
     * construtor principal.
     *
     * @param dificuldade dificuldade selecionada
     * @return instância de {@link Baralho} ou {@code null} se {@code dificuldade} for nula
     */
    private static Baralho criarBaralho(Dificuldade dificuldade) {
        if (dificuldade == null) {
            return null;
        }
        return new Baralho(dificuldade);
    }

    /**
     * Inicializa uma partida com dificuldade, baralho e dado explícitos,
     * configurando o jogador inicial como {@link TipoHeroi#APRENDIZ} no andar {@code 1}
     * e preenchendo os artigos disponíveis na loja dos acampamentos.
     *
     * @param nomeJogador nome do jogador
     * @param dificuldade nível de dificuldade da partida (não pode ser {@code null})
     * @param baralho     baralho utilizado para gerar cartas (não pode ser {@code null})
     * @param dado        dado utilizado nas resoluções (não pode ser {@code null})
     * @throws IllegalArgumentException se algum argumento obrigatório for inválido ou nulo
     */
    public PartidaJogo(String nomeJogador, Dificuldade dificuldade, Baralho baralho, Dado dado) {
        if (dificuldade == null) {
            throw new IllegalArgumentException("Tens de escolher uma dificuldade.");
        }
        if (baralho == null || dado == null) {
            throw new IllegalArgumentException("Faltam o baralho ou o dado.");
        }
        this.dificuldade = dificuldade;
        Heroi aprendiz = TipoHeroi.APRENDIZ.criar();
        herois.put(TipoHeroi.APRENDIZ, aprendiz);
        this.jogador = new Jogador(nomeJogador, aprendiz, dificuldade.getVidaInicial(), dificuldade.getVidas());
        this.baralho = baralho;
        this.dado = dado;
        this.andarAtual = 1;
        this.andarMaximo = 1;
        this.ultimoAcampamento = 1;
        this.cartaAtual = null;
        this.estado = EstadoPartida.AGUARDA_CARTA;
        // Popula a loja com os restantes heróis, poção e vida extra.
        for (TipoHeroi tipo : TipoHeroi.values()) {
            if (tipo != TipoHeroi.APRENDIZ) {
                Heroi exemplo = tipo.criar();
                artigosLoja.add(new ArtigoHeroi(tipo, exemplo.getNome(), exemplo.getHabilidade()));
            }
        }
        artigosLoja.add(new ArtigoPocao());
        artigosLoja.add(new ArtigoVidaExtra());
    }

    /**
     * Verifica se o andar indicado corresponde a um andar de acampamento (múltiplo
     * de {@link ZonaTorre#ANDARES_POR_ZONA}, estritamente entre {@code 1} e
     * {@value #TOTAL_ANDARES}).
     *
     * @param andar número do andar a verificar
     * @return {@code true} se o andar for um acampamento, {@code false} caso contrário
     */
    public static boolean isAcampamento(int andar) {
        return andar > 0 && andar < TOTAL_ANDARES && andar % ZonaTorre.ANDARES_POR_ZONA == 0;
    }

    // ------------------------------------------------------------------
    // As três ações do jogador
    // ------------------------------------------------------------------

    /**
     * Retira a carta correspondente ao andar atual e transita o estado da partida
     * para {@link EstadoPartida#AGUARDA_ESCOLHA} (se a carta exigir escolha) ou
     * {@link EstadoPartida#AGUARDA_DADO}.
     *
     * @return carta sorteada para o andar atual
     * @throws AcaoInvalidaException se a partida já tiver terminado, se o jogador
     *                               estiver num acampamento ou se já existir uma
     *                               carta por resolver
     */
    public Carta tirarCarta() throws AcaoInvalidaException {
        if (estado.isTerminada()) {
            throw new AcaoInvalidaException("A partida já terminou. Inicia uma nova partida.");
        }
        if (estado == EstadoPartida.NO_ACAMPAMENTO) {
            throw new AcaoInvalidaException("Estás num acampamento: carrega em «Continuar a subida».");
        }
        if (estado != EstadoPartida.AGUARDA_CARTA) {
            throw new AcaoInvalidaException("Já tens uma carta revelada. Resolve-a primeiro!");
        }
        cartaAtual = baralho.tirarCarta(andarAtual, trollDerrotado);
        estado = EstadoPartida.AGUARDA_DADO;
        // Cartas com escolha obrigatória bloqueiam o dado até a opção ser definida.
        if (cartaAtual instanceof CartaComEscolha) {
            CartaComEscolha comEscolha = (CartaComEscolha) cartaAtual;
            if (comEscolha.precisaDeEscolha()) {
                estado = EstadoPartida.AGUARDA_ESCOLHA;
            }
        }
        return cartaAtual;
    }

    /**
     * Regista a opção escolhida na carta atual com escolha e avança o estado para
     * {@link EstadoPartida#AGUARDA_DADO}.
     *
     * @param opcao índice da opção selecionada
     * @throws AcaoInvalidaException se a partida não estiver a aguardar escolha ou
     *                               se a opção for inválida
     */
    public void escolher(int opcao) throws AcaoInvalidaException {
        if (estado != EstadoPartida.AGUARDA_ESCOLHA) {
            throw new AcaoInvalidaException("Não há nenhuma escolha para fazer agora.");
        }
        try {
            ((CartaComEscolha) cartaAtual).escolher(opcao);
        } catch (IllegalArgumentException e) {
            throw new AcaoInvalidaException("Essa opção não existe.");
        }
        estado = EstadoPartida.AGUARDA_DADO;
    }

    /**
     * Lança o dado, aplica os ajustes do herói e da bênção ativa, resolve o efeito
     * da carta atual, atualiza vida, pontuação, estatísticas, posição e estado da
     * partida, devolvendo um resumo completo em {@link ResultadoJogada}.
     *
     * @return objeto {@link ResultadoJogada} com os detalhes da jogada resolvida
     * @throws AcaoInvalidaException se a partida já tiver terminado ou se o estado
     *                               atual não permitir lançar o dado
     */
    public ResultadoJogada lancarDado() throws AcaoInvalidaException {
        if (estado.isTerminada()) {
            throw new AcaoInvalidaException("A partida já terminou. Inicia uma nova partida.");
        }
        if (estado == EstadoPartida.AGUARDA_CARTA) {
            throw new AcaoInvalidaException("Primeiro tens de tirar uma carta!");
        }
        if (estado == EstadoPartida.NO_ACAMPAMENTO) {
            throw new AcaoInvalidaException("Estás num acampamento: continua a subida primeiro.");
        }
        if (estado == EstadoPartida.AGUARDA_ESCOLHA) {
            throw new AcaoInvalidaException("Primeiro tens de escolher: " + ((CartaComEscolha) cartaAtual).getPergunta());
        }

        Heroi heroi = jogador.getHeroi();
        int valor = dado.rolar();
        int efetivo = heroi.ajustarDado(valor, cartaAtual) + getModificadorDado();
        // Garante que o valor efetivo se mantém dentro dos limites das faces do dado.
        if (efetivo > dado.getFaces()) {
            efetivo = dado.getFaces();
        }
        if (efetivo < 1) {
            efetivo = 1;
        }
        if (cartasComBencao > 0) {
            cartasComBencao--;
        }

        ResultadoCarta resultado = cartaAtual.aplicarEfeito(efetivo);
        cartasJogadas++;

        int variacaoVida = aplicarVida(resultado.getVariacaoVida(), heroi);
        int pontos = calcularPontos(resultado.getPontos());
        jogador.adicionarPontos(pontos);
        // Ativa a duração da bênção caso a carta tenha concedido esse efeito.
        if (resultado.getEfeito() == EfeitoEspecial.BENCAO) {
            cartasComBencao = CartaFada.DURACAO;
        }
        atualizarEstatisticas(resultado);

        int andarAntes = andarAtual;
        int mortesAntes = mortes;
        boolean protegido = mover(resultado, heroi);
        boolean renasceu = mortes > mortesAntes && estado != EstadoPartida.DERROTA;
        boolean chegouAoAcampamento = estado == EstadoPartida.NO_ACAMPAMENTO;
        ResultadoJogada jogada = new ResultadoJogada(cartaAtual, valor, efetivo, resultado, pontos, variacaoVida,
                andarAntes, andarAtual, protegido, renasceu, chegouAoAcampamento);
        cartaAtual = null;
        return jogada;
    }

    // ------------------------------------------------------------------
    // Regras aplicadas em cada jogada
    // ------------------------------------------------------------------

    /**
     * Aplica perda ou recuperação de pontos de vida ao jogador (considerando o
     * ajuste de cura do herói quando a variação é positiva) e devolve a variação
     * efetiva sofrida.
     *
     * @param variacao variação base de vida indicada pela carta (negativa para dano,
     *                 positiva para cura)
     * @param heroi    herói ativo do jogador
     * @return variação real de vida aplicada ao jogador
     */
    private int aplicarVida(int variacao, Heroi heroi) {
        if (variacao < 0) {
            int antes = jogador.getVida();
            jogador.perderVida(-variacao);
            int perdida = antes - jogador.getVida();
            return -perdida;
        }
        if (variacao > 0) {
            int antes = jogador.getVida();
            jogador.ganharVida(heroi.ajustarCura(variacao));
            return jogador.getVida() - antes;
        }
        return 0;
    }

    /**
     * Atualiza os contadores estatísticos de fugas, monstros derrotados e derrota
     * do chefe Troll da Ponte com base no resultado da carta.
     *
     * @param resultado resultado produzido pela resolução da carta atual
     */
    private void atualizarEstatisticas(ResultadoCarta resultado) {
        if (resultado.getEfeito() == EfeitoEspecial.FUGA) {
            fugas++;
        } else if (cartaAtual.getTipo() == TipoCarta.MONSTRO && resultado.isSucesso()) {
            monstrosDerrotados++;
            if (Baralho.NOME_TROLL.equals(cartaAtual.getNome())) {
                trollDerrotado = true;
            }
        }
    }

    /**
     * Resolve morte/renascimento, condição de vitória no último andar, proteção
     * contra descida e deslocação do jogador entre andares (incluindo paragem em
     * acampamentos).
     *
     * @param resultado resultado da carta resolvida
     * @param heroi     herói ativo do jogador
     * @return {@code true} se a habilidade do herói impediu uma descida de andar,
     *         {@code false} caso contrário
     */
    private boolean mover(ResultadoCarta resultado, Heroi heroi) {
        if (!jogador.estaVivo()) {
            mortes++;
            if (jogador.getVidas() <= 1) {
                jogador.perderUmaVida();
                estado = EstadoPartida.DERROTA;
                return false;
            }
            // Renasce no primeiro andar após o último acampamento e perde metade da carteira.
            jogador.perderUmaVida();
            jogador.curarTudo();
            cartasComBencao = 0;
            andarAtual = getAndarSeguro();
            estado = EstadoPartida.AGUARDA_CARTA;
            return false;
        }
        if (resultado.isSucesso() && andarAtual == TOTAL_ANDARES) {
            estado = EstadoPartida.VITORIA;
            // Concede bónus final proporcional à vida restante.
            bonusVitoria = calcularPontos(jogador.getVida() * 10);
            jogador.adicionarPontos(bonusVitoria);
            return false;
        }
        int destino = andarAtual + resultado.getMovimento();
        // Impede descer abaixo do andar seguro da zona atual.
        if (destino < getAndarSeguro()) {
            destino = getAndarSeguro();
        }
        // Permite anular uma descida se a habilidade do herói ativar.
        boolean protegido = false;
        if (destino < andarAtual && heroi.evitarDescida()) {
            destino = andarAtual;
            protegido = true;
        }
        if (destino > TOTAL_ANDARES) {
            destino = TOTAL_ANDARES;
        }
        // Interrompe subidas longas ao encontrar o primeiro acampamento no caminho.
        for (int andar = andarAtual + 1; andar < destino; andar++) {
            if (isAcampamento(andar)) {
                destino = andar;
                break;
            }
        }
        andarAtual = destino;
        atualizarAndarMaximo();
        if (isAcampamento(andarAtual)) {
            chegarAoAcampamento();
        } else {
            estado = EstadoPartida.AGUARDA_CARTA;
        }
        return protegido;
    }

    /**
     * Coloca a partida em {@link EstadoPartida#NO_ACAMPAMENTO}, atualiza o último
     * acampamento registado e aplica a cura inicial se for a primeira visita a
     * esse andar.
     */
    private void chegarAoAcampamento() {
        estado = EstadoPartida.NO_ACAMPAMENTO;
        if (andarAtual > ultimoAcampamento) {
            ultimoAcampamento = andarAtual;
        }
        if (!acampamentosVisitados.contains(andarAtual)) {
            acampamentosVisitados.add(andarAtual);
            jogador.ganharVida(jogador.getVidaMaxima() * CURA_ACAMPAMENTO / 100);
        }
    }

    /**
     * Atualiza {@code andarMaximo} caso {@code andarAtual} supere o máximo registado.
     */
    private void atualizarAndarMaximo() {
        if (andarAtual > andarMaximo) {
            andarMaximo = andarAtual;
        }
    }

    /**
     * Calcula a pontuação final arredondada aplicando os multiplicadores da
     * {@link Dificuldade} e da {@link ZonaTorre} atual.
     *
     * @param pontosBase pontuação base antes dos multiplicadores
     * @return pontuação ajustada arredondada para inteiro
     */
    private int calcularPontos(int pontosBase) {
        double pontos = pontosBase * dificuldade.getMultiplicadorPontos() * getZona().getMultiplicadorPontos();
        return (int) Math.round(pontos);
    }

    // ------------------------------------------------------------------
    // Acampamento e loja
    // ------------------------------------------------------------------

    /**
     * Valida, debita o preço na carteira do jogador e aplica o efeito do artigo
     * escolhido na loja do acampamento.
     *
     * @param artigo artigo da loja a adquirir
     * @throws CompraInvalidaException se o jogador não estiver num acampamento, o
     *                                 artigo for nulo, a validação falhar ou o
     *                                 saldo da carteira for insuficiente
     */
    public void comprar(ArtigoLoja artigo) throws CompraInvalidaException {
        if (estado != EstadoPartida.NO_ACAMPAMENTO) {
            throw new CompraInvalidaException("Só podes comprar nos acampamentos.");
        }
        if (artigo == null) {
            throw new CompraInvalidaException("Escolhe um artigo.");
        }
        artigo.validar(this);
        int preco = artigo.getPreco(this);
        if (preco > jogador.getCarteira()) {
            throw new CompraInvalidaException("Faltam-te " + (preco - jogador.getCarteira()) + " pontos para "
                    + artigo.getNome() + ".");
        }
        jogador.gastar(preco);
        artigo.aplicar(this);
    }

    /**
     * Sai do estado de acampamento, avança para o andar seguinte, atualiza o andar
     * máximo e retoma o estado {@link EstadoPartida#AGUARDA_CARTA}.
     *
     * @throws AcaoInvalidaException se a partida não se encontrar no estado
     *                               {@link EstadoPartida#NO_ACAMPAMENTO}
     */
    public void sairDoAcampamento() throws AcaoInvalidaException {
        if (estado != EstadoPartida.NO_ACAMPAMENTO) {
            throw new AcaoInvalidaException("Não estás num acampamento.");
        }
        andarAtual++;
        atualizarAndarMaximo();
        estado = EstadoPartida.AGUARDA_CARTA;
    }

    /**
     * Equipa o herói do tipo indicado, reutilizando a instância já criada caso
     * exista para preservar o seu estado interno (como escudos restantes).
     *
     * @param tipo tipo de herói a equipar
     */
    void equiparHeroi(TipoHeroi tipo) {
        Heroi heroi = herois.get(tipo);
        if (heroi == null) {
            heroi = tipo.criar();
            herois.put(tipo, heroi);
        }
        jogador.trocarHeroi(heroi);
    }

    /**
     * Indica se o jogador já obteve ou desbloqueou o herói do tipo especificado.
     *
     * @param tipo tipo de herói a consultar
     * @return {@code true} se o herói já constar na partida, {@code false} caso contrário
     */
    public boolean temHeroi(TipoHeroi tipo) {
        return herois.containsKey(tipo);
    }

    /**
     * Incrementa o contador de vidas extras compradas na loja durante a partida.
     */
    void registarVidaComprada() {
        vidasCompradas++;
    }

    /**
     * Devolve a lista de artigos disponíveis na loja dos acampamentos.
     *
     * @return lista de {@link ArtigoLoja}
     */
    public List<ArtigoLoja> getArtigosLoja() {
        return artigosLoja;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    /**
     * Devolve o jogador associado à partida.
     *
     * @return instância de {@link Jogador}
     */
    public Jogador getJogador() {
        return jogador;
    }

    /**
     * Devolve o nível de dificuldade da partida.
     *
     * @return {@link Dificuldade} selecionada
     */
    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    /**
     * Devolve o andar onde o jogador se encontra atualmente.
     *
     * @return número do andar atual
     */
    public int getAndarAtual() {
        return andarAtual;
    }

    /**
     * Devolve o número total de andares da torre.
     *
     * @return {@value #TOTAL_ANDARES}
     */
    public int getTotalAndares() {
        return TOTAL_ANDARES;
    }

    /**
     * Devolve a {@link ZonaTorre} correspondente ao andar atual.
     *
     * @return zona atual da torre
     */
    public ZonaTorre getZona() {
        return ZonaTorre.doAndar(andarAtual);
    }

    /**
     * Devolve o número do último acampamento alcançado na partida.
     *
     * @return último andar de acampamento registado
     */
    public int getUltimoAcampamento() {
        return ultimoAcampamento;
    }

    /**
     * Devolve o andar mínimo seguro para recuos ou renascimento após o último
     * acampamento (ou {@code 1} antes de atingir um acampamento avançado).
     *
     * @return andar mínimo seguro
     */
    public int getAndarSeguro() {
        if (ultimoAcampamento > 1) {
            return ultimoAcampamento + 1;
        }
        return 1;
    }

    /**
     * Devolve o andar mais elevado alcançado durante a partida.
     *
     * @return andar máximo atingido
     */
    public int getAndarMaximo() {
        return andarMaximo;
    }

    /**
     * Devolve o número total de vezes que a vida do jogador chegou a zero.
     *
     * @return total de mortes registadas
     */
    public int getMortes() {
        return mortes;
    }

    /**
     * Devolve o número de renascimentos efetivos ocorridos na partida, excluindo
     * a morte final quando o estado é {@link EstadoPartida#DERROTA}.
     *
     * @return quantidade de renascimentos
     */
    public int getRenascimentos() {
        if (estado == EstadoPartida.DERROTA) {
            return mortes - 1;
        }
        return mortes;
    }

    /**
     * Devolve o total de vidas extras compradas na loja durante a partida.
     *
     * @return quantidade de vidas compradas
     */
    public int getVidasCompradas() {
        return vidasCompradas;
    }

    /**
     * Devolve o número de heróis adicionais adquiridos além do {@link TipoHeroi#APRENDIZ}
     * inicial.
     *
     * @return quantidade de heróis comprados
     */
    public int getHeroisComprados() {
        return herois.size() - 1;
    }

    /**
     * Devolve a carta atualmente ativa por resolver, ou {@code null} se não houver
     * nenhuma carta em resolução.
     *
     * @return carta atual ou {@code null}
     */
    public Carta getCartaAtual() {
        return cartaAtual;
    }

    /**
     * Devolve o estado atual da partida.
     *
     * @return {@link EstadoPartida} corrente
     */
    public EstadoPartida getEstado() {
        return estado;
    }

    /**
     * Indica se a partida já terminou (por vitória ou derrota).
     *
     * @return {@code true} se o estado atual for terminal, {@code false} caso contrário
     */
    public boolean isTerminada() {
        return estado.isTerminada();
    }

    /**
     * Devolve o bónus de pontuação atribuído ao concluir a torre com vitória.
     *
     * @return bónus de vitória em pontos
     */
    public int getBonusVitoria() {
        return bonusVitoria;
    }

    /**
     * Devolve o modificador numérico ativo para o dado ({@code 1} enquanto houver
     * cartas com bênção ativa, ou {@code 0} caso contrário).
     *
     * @return modificador atual do dado
     */
    public int getModificadorDado() {
        if (cartasComBencao > 0) {
            return 1;
        }
        return 0;
    }

    /**
     * Devolve o número de cartas restantes com o efeito de bênção ativo.
     *
     * @return cartas restantes com bênção
     */
    public int getCartasComBencao() {
        return cartasComBencao;
    }

    /**
     * Devolve o número total de monstros derrotados na partida.
     *
     * @return total de monstros derrotados
     */
    public int getMonstrosDerrotados() {
        return monstrosDerrotados;
    }

    /**
     * Devolve o número total de fugas realizadas na partida.
     *
     * @return total de fugas
     */
    public int getFugas() {
        return fugas;
    }

    /**
     * Devolve o número total de cartas jogadas na partida.
     *
     * @return total de cartas jogadas
     */
    public int getCartasJogadas() {
        return cartasJogadas;
    }

    /**
     * Indica se o chefe Troll da Ponte já foi derrotado nesta partida.
     *
     * @return {@code true} se o Troll foi derrotado, {@code false} caso contrário
     */
    public boolean isTrollDerrotado() {
        return trollDerrotado;
    }

    /**
     * Devolve o número do andar onde se encontra o Troll da Ponte.
     *
     * @return andar do Troll ({@value Baralho#ANDAR_TROLL})
     */
    public int getAndarDoTroll() {
        return Baralho.ANDAR_TROLL;
    }
}