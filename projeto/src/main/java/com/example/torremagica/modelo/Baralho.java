package com.example.torremagica.modelo;

// Classes de cartas do domínio do jogo
import com.example.torremagica.modelo.cartas.Carta;
import com.example.torremagica.modelo.cartas.CartaArmadilha;
import com.example.torremagica.modelo.cartas.CartaChefe;
import com.example.torremagica.modelo.cartas.CartaEsfinge;
import com.example.torremagica.modelo.cartas.CartaFada;
import com.example.torremagica.modelo.cartas.CartaFogueira;
import com.example.torremagica.modelo.cartas.CartaMonstro;
import com.example.torremagica.modelo.cartas.CartaPocao;
import com.example.torremagica.modelo.cartas.CartaPortal;
import com.example.torremagica.modelo.cartas.CartaTesouro;

// Coleções e geração aleatória
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Responsável pela geração das cartas da torre de acordo com o andar atual,
 * a {@link ZonaTorre} correspondente e a {@link Dificuldade} selecionada.
 * Trata encontros especiais (como o Troll da Ponte e o Dragão Ancião), ajusta
 * parâmetros de dificuldade/dano e mantém um histórico recente para reduzir
 * repetições consecutivas de cartas comuns.
 */
public class Baralho {

    /** Nome do chefe final localizado no último andar da torre. */
    public static final String NOME_DRAGAO = "Dragão Ancião";

    /** Nome do chefe intermédio que bloqueia a passagem até ser derrotado. */
    public static final String NOME_TROLL = "Troll da Ponte";

    /** Número do andar onde aparece o {@link #NOME_TROLL}. */
    public static final int ANDAR_TROLL = 25;

    /** Número máximo de cartas recentes mantidas em memória para evitar repetições imediatas. */
    public static final int MEMORIA = 3;

    private final Dificuldade dificuldade;
    private final Random random;
    // Guarda nomes das últimas cartas para reduzir repetições seguidas.
    private final List<String> recentes = new ArrayList<>();

    /**
     * Cria um baralho para a dificuldade indicada utilizando um gerador
     * aleatório {@link Random} por omissão.
     *
     * @param dificuldade nível de dificuldade da partida (não pode ser {@code null})
     * @throws IllegalArgumentException se {@code dificuldade} for {@code null}
     */
    public Baralho(Dificuldade dificuldade) {
        this(dificuldade, new Random());
    }

    /**
     * Cria um baralho com dificuldade e gerador aleatório explícitos (útil para
     * testes determinísticos ou sementes controladas).
     *
     * @param dificuldade nível de dificuldade da partida (não pode ser {@code null})
     * @param random      gerador de números aleatórios a utilizar (não pode ser {@code null})
     * @throws IllegalArgumentException se {@code dificuldade} ou {@code random} forem {@code null}
     */
    public Baralho(Dificuldade dificuldade, Random random) {
        if (dificuldade == null || random == null) {
            throw new IllegalArgumentException("A dificuldade e o gerador aleatório são obrigatórios.");
        }
        this.dificuldade = dificuldade;
        this.random = random;
    }

    /**
     * Obtém a carta correspondente ao andar indicado, tendo em conta os andares de
     * chefe, a zona da torre e o histórico de cartas sorteadas recentemente.
     *
     * @param andar          andar atual da torre (entre {@code 1} e {@link PartidaJogo#TOTAL_ANDARES})
     * @param trollDerrotado {@code true} se o Troll da Ponte já tiver sido derrotado,
     *                       {@code false} caso contrário
     * @return instância concreta de {@link Carta} para o andar
     * @throws IllegalArgumentException se o andar for inválido ou corresponder a um andar de acampamento
     */
    public Carta tirarCarta(int andar, boolean trollDerrotado) {
        if (andar < 1 || andar > PartidaJogo.TOTAL_ANDARES) {
            throw new IllegalArgumentException("Andar inválido: " + andar);
        }
        if (PartidaJogo.isAcampamento(andar)) {
            throw new IllegalArgumentException("O andar " + andar + " é um acampamento: não tem carta.");
        }
        ZonaTorre zona = ZonaTorre.doAndar(andar);
        // No topo da torre aparece sempre o chefe final.
        if (andar == PartidaJogo.TOTAL_ANDARES) {
            return new CartaChefe(NOME_DRAGAO, "O guardião do topo da torre. Tem a princesa presa!",
                    forca(4, zona), dano(14, zona), 300);
        }
        // Bloqueia o andar 25 enquanto o Troll não for derrotado.
        if (andar == ANDAR_TROLL && !trollDerrotado) {
            return new CartaChefe(NOME_TROLL, "Não deixa ninguém atravessar a ponte.",
                    forca(3, zona), dano(12, zona), 200);
        }
        // Evita repetir cartas recentes até ao limite de tentativas.
        Carta carta = gerarCarta(zona);
        int tentativas = 0;
        while (recentes.contains(carta.getNome()) && tentativas < 5) {
            carta = gerarCarta(zona);
            tentativas++;
        }
        recentes.add(carta.getNome());
        if (recentes.size() > MEMORIA) {
            recentes.remove(0);
        }
        return carta;
    }

    /**
     * Sorteia uma carta comum (monstro, armadilha, tesouro, poção ou evento especial)
     * com base na probabilidade de ameaça da zona e no bónus da dificuldade.
     *
     * @param zona zona da torre onde o jogador se encontra
     * @return carta sorteada
     */
    private Carta gerarCarta(ZonaTorre zona) {
        boolean ameaca = random.nextInt(100) < zona.getPercentagemAmeacas() + dificuldade.getBonusAmeacas();
        int sorteio = random.nextInt(100);
        if (ameaca) {
            if (sorteio < 65) {
                return criarMonstro(zona);
            }
            return criarArmadilha(zona);
        }
        if (sorteio < 30) {
            return criarTesouro();
        } else if (sorteio < 52) {
            return criarPocao();
        } else if (sorteio < 64) {
            return new CartaFada();
        } else if (sorteio < 76) {
            return new CartaPortal();
        } else if (sorteio < 88) {
            return new CartaEsfinge();
        }
        return new CartaFogueira();
    }

    /**
     * Cria uma carta de {@link CartaMonstro} com força, dano e recompensa ajustados
     * à zona e à dificuldade.
     *
     * @param z zona atual da torre
     * @return monstro criado
     */
    private CartaMonstro criarMonstro(ZonaTorre z) {
        switch (random.nextInt(4)) {
            case 0:
                return new CartaMonstro("Goblin da Torre", "Um pequeno monstro ágil.", forca(2, z), dano(8, z), 40);
            case 1:
                return new CartaMonstro("Esqueleto", "Ossos que ainda guardam rancor.", forca(3, z), dano(12, z), 60);
            case 2:
                return new CartaMonstro("Orc Guardião", "Um monstro robusto e forte.", forca(3, z), dano(16, z), 90);
            default:
                return new CartaMonstro("Feiticeiro Sombrio", "Domina magias proibidas.", forca(4, z), dano(20, z), 130);
        }
    }

    /**
     * Cria uma carta de {@link CartaArmadilha} com valor de fuga e dano ajustados
     * à zona e à dificuldade.
     *
     * @param z zona atual da torre
     * @return armadilha criada
     */
    private CartaArmadilha criarArmadilha(ZonaTorre z) {
        if (random.nextBoolean()) {
            return new CartaArmadilha("Chão Falso", "O chão desaba debaixo dos teus pés.", forca(3, z), dano(10, z));
        }
        return new CartaArmadilha("Dardos Envenenados", "Disparam das paredes.", forca(3, z), dano(14, z));
    }

    /**
     * Cria uma carta aleatória de {@link CartaTesouro}.
     *
     * @return tesouro criado
     */
    private CartaTesouro criarTesouro() {
        switch (random.nextInt(3)) {
            case 0:
                return new CartaTesouro("Bolsa de Moedas", "Algumas moedas esquecidas.", 30);
            case 1:
                return new CartaTesouro("Baú de Ouro", "Tesouro escondido nas pedras.", 50);
            default:
                return new CartaTesouro("Gema Preciosa", "Brilha no escuro.", 100);
        }
    }

    /**
     * Cria uma carta aleatória de {@link CartaPocao}.
     *
     * @return poção criada
     */
    private CartaPocao criarPocao() {
        if (random.nextBoolean()) {
            return new CartaPocao("Poção Pequena", "Um frasco com líquido vermelho.", 3);
        }
        return new CartaPocao("Elixir Mágico", "Brilha com uma luz dourada.", 5);
    }

    /**
     * Calcula o valor final de força/fuga somando os bónus de dificuldade e zona,
     * limitando o resultado ao máximo de {@code 6} (dado de seis faces).
     *
     * @param forcaBase valor base de força ou fuga
     * @param z         zona atual da torre
     * @return valor final limitado a {@code 6}
     */
    private int forca(int forcaBase, ZonaTorre z) {
        int forca = forcaBase + dificuldade.getBonusForca() + z.getBonusForca();
        if (forca > 6) {
            forca = 6;
        }
        return forca;
    }

    /**
     * Calcula o dano final arredondado aplicando os multiplicadores da dificuldade
     * e da zona atual.
     *
     * @param danoBase dano base antes dos multiplicadores
     * @param z        zona atual da torre
     * @return dano final arredondado para inteiro
     */
    private int dano(int danoBase, ZonaTorre z) {
        double dano = danoBase * dificuldade.getMultiplicadorDano() * z.getMultiplicadorDano();
        return (int) Math.round(dano);
    }
}