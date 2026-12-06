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

// Coordena todas as regras, estados, movimentação e loja de uma partida.
public class PartidaJogo {

    // Constantes globais da torre e da cura inicial em acampamentos.
    public static final int TOTAL_ANDARES = 50;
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

    // Inicia uma partida padrão com baralho da dificuldade escolhida e dado de 6 faces.
    public PartidaJogo(String nomeJogador, Dificuldade dificuldade) {
        this(nomeJogador, dificuldade, criarBaralho(dificuldade), new Dado(6));
    }

    // Cria o baralho quando a dificuldade existe (deixa a validação principal para o construtor completo).
    private static Baralho criarBaralho(Dificuldade dificuldade) {
        if (dificuldade == null) {
            return null;
        }
        return new Baralho(dificuldade);
    }

    // Inicializa jogador, baralho, dado, estado inicial no andar 1 e artigos da loja.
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

    // Verifica se o andar corresponde a um acampamento (múltiplo do tamanho da zona, excluindo o topo).
    public static boolean isAcampamento(int andar) {
        return andar > 0 && andar < TOTAL_ANDARES && andar % ZonaTorre.ANDARES_POR_ZONA == 0;
    }

    // ------------------------------------------------------------------
    // As três ações do jogador
    // ------------------------------------------------------------------

    // Retira a carta do andar atual e avança o estado para escolha ou lançamento do dado.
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

    // Regista a opção escolhida na carta atual e liberta o lançamento do dado.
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

    // Lança o dado, aplica modificadores e bênção, resolve a carta e atualiza estado/posição.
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

    // Aplica perda ou cura de vida (com ajuste do herói) e devolve a variação efetiva.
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

    // Atualiza contadores de fugas, monstros vencidos e derrota do Troll da Ponte.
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

    // Resolve morte/renascimento, vitória no andar 50, proteções e deslocação entre andares.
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

    // Entra no estado de acampamento, atualiza o checkpoint e cura na primeira visita.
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

    // Atualiza o registo do andar mais alto alcançado na partida.
    private void atualizarAndarMaximo() {
        if (andarAtual > andarMaximo) {
            andarMaximo = andarAtual;
        }
    }

    // Multiplica os pontos base pelos fatores da dificuldade e da zona atual.
    private int calcularPontos(int pontosBase) {
        double pontos = pontosBase * dificuldade.getMultiplicadorPontos() * getZona().getMultiplicadorPontos();
        return (int) Math.round(pontos);
    }

    // ------------------------------------------------------------------
    // Acampamento e loja
    // ------------------------------------------------------------------

    // Valida, cobra na carteira e aplica o efeito de um artigo da loja no acampamento.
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

    // Avança do acampamento para o andar seguinte e retoma a extração de cartas.
    public void sairDoAcampamento() throws AcaoInvalidaException {
        if (estado != EstadoPartida.NO_ACAMPAMENTO) {
            throw new AcaoInvalidaException("Não estás num acampamento.");
        }
        andarAtual++;
        atualizarAndarMaximo();
        estado = EstadoPartida.AGUARDA_CARTA;
    }

    // Reutiliza instâncias de heróis já criados para preservar o respetivo estado interno.
    void equiparHeroi(TipoHeroi tipo) {
        Heroi heroi = herois.get(tipo);
        if (heroi == null) {
            heroi = tipo.criar();
            herois.put(tipo, heroi);
        }
        jogador.trocarHeroi(heroi);
    }

    // Indica se o herói já foi adquirido pelo jogador.
    public boolean temHeroi(TipoHeroi tipo) {
        return herois.containsKey(tipo);
    }

    // Incrementa o contador de vidas extras compradas.
    void registarVidaComprada() {
        vidasCompradas++;
    }

    // Devolve a lista de artigos disponíveis na loja.
    public List<ArtigoLoja> getArtigosLoja() {
        return artigosLoja;
    }

    // ------------------------------------------------------------------
    // Consultas
    // ------------------------------------------------------------------

    // Devolve o jogador da partida.
    public Jogador getJogador() {
        return jogador;
    }

    // Devolve a dificuldade selecionada.
    public Dificuldade getDificuldade() {
        return dificuldade;
    }

    // Devolve o andar atual.
    public int getAndarAtual() {
        return andarAtual;
    }

    // Devolve o total de andares da torre.
    public int getTotalAndares() {
        return TOTAL_ANDARES;
    }

    // Devolve a zona correspondente ao andar atual.
    public ZonaTorre getZona() {
        return ZonaTorre.doAndar(andarAtual);
    }

    // Devolve o último acampamento alcançado.
    public int getUltimoAcampamento() {
        return ultimoAcampamento;
    }

    // Devolve o andar mínimo permitido após o último acampamento (ou 1 no início).
    public int getAndarSeguro() {
        if (ultimoAcampamento > 1) {
            return ultimoAcampamento + 1;
        }
        return 1;
    }

    // Devolve o andar mais alto já atingido.
    public int getAndarMaximo() {
        return andarMaximo;
    }

    // Devolve o total de mortes ocorridas.
    public int getMortes() {
        return mortes;
    }

    // Devolve o número de renascimentos efetivos (exclui a derrota final).
    public int getRenascimentos() {
        if (estado == EstadoPartida.DERROTA) {
            return mortes - 1;
        }
        return mortes;
    }

    // Devolve quantas vidas extras foram compradas.
    public int getVidasCompradas() {
        return vidasCompradas;
    }

    // Devolve quantos heróis extra foram adquiridos além do Aprendiz.
    public int getHeroisComprados() {
        return herois.size() - 1;
    }

    // Devolve a carta ativa por resolver, ou null se não existir.
    public Carta getCartaAtual() {
        return cartaAtual;
    }

    // Devolve o estado atual da partida.
    public EstadoPartida getEstado() {
        return estado;
    }

    // Indica se a partida terminou por vitória ou derrota.
    public boolean isTerminada() {
        return estado.isTerminada();
    }

    // Devolve o bónus de pontuação atribuído na vitória.
    public int getBonusVitoria() {
        return bonusVitoria;
    }

    // Devolve +1 enquanto houver cartas com bênção ativa, ou 0 caso contrário.
    public int getModificadorDado() {
        if (cartasComBencao > 0) {
            return 1;
        }
        return 0;
    }

    // Devolve o número de cartas restantes com bênção ativa.
    public int getCartasComBencao() {
        return cartasComBencao;
    }

    // Devolve o total de monstros derrotados.
    public int getMonstrosDerrotados() {
        return monstrosDerrotados;
    }

    // Devolve o total de fugas realizadas.
    public int getFugas() {
        return fugas;
    }

    // Devolve o total de cartas jogadas.
    public int getCartasJogadas() {
        return cartasJogadas;
    }

    // Indica se o Troll da Ponte já foi derrotado.
    public boolean isTrollDerrotado() {
        return trollDerrotado;
    }

    // Devolve o andar onde se encontra o Troll da Ponte.
    public int getAndarDoTroll() {
        return Baralho.ANDAR_TROLL;
    }
}