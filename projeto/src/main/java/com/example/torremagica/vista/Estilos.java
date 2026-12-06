package com.example.torremagica.vista;

// Tipos de carta e APIs JavaFX para layout, cores, fontes, efeitos e controlos
import com.example.torremagica.modelo.cartas.TipoCarta;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.effect.BlurType;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Paint;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontPosture;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/**
 * Classe utilitária final que centraliza a estilização programática da interface
 * JavaFX da Torre Mágica (sem folhas CSS externas), aplicando cores, gradientes,
 * bordas, sombras, botões interativos e mapeando as classes de estilo
 * ({@code styleClass}) declaradas nos ficheiros FXML.
 */
public final class Estilos {

    // Paleta de cores

    /** Cor dourada principal usada em destaques, títulos e botões primários. */
    public static final String OURO = "#f4d35e";

    /** Variante clara de dourado utilizada no estado de hover de elementos dourados. */
    public static final String OURO_CLARO = "#ffe27a";

    /** Tom roxo muito escuro usado nos fundos principais e no texto sobre dourado. */
    public static final String ROXO_ESCURO = "#1d1633";

    /** Tom roxo base usado em gradientes de fundo e versos de cartas. */
    public static final String ROXO = "#2c2050";

    /** Tom roxo médio usado em botões de ação e versos de cartas. */
    public static final String ROXO_BOTAO = "#4a3b7a";

    /** Cor de texto clara principal para leitura sobre fundos escuros. */
    public static final String TEXTO = "#ece6ff";

    /** Cor de texto usada em etiquetas de apoio e cabeçalhos discretos. */
    public static final String TEXTO_ETIQUETA = "#c9bfe6";

    /** Cor de texto secundária para descrições e metadados. */
    public static final String TEXTO_SECUNDARIO = "#a99fcc";

    /** Cor branca pura para valores em destaque e títulos de carta. */
    public static final String BRANCO = "#ffffff";

    private static final String CHAVE_BOTAO = "estilo-botao";

    /**
     * Construtor privado para impedir a instanciação da classe utilitária.
     */
    private Estilos() {
        // Classe utilitária: não deve ser instanciada.
    }

    // Blocos básicos

    /**
     * Cria uma fonte da família do sistema com o tamanho e o peso indicados.
     *
     * @param tamanho tamanho da fonte em pontos/píxeis
     * @param negrito {@code true} para peso {@link FontWeight#BOLD}, {@code false}
     *                para {@link FontWeight#NORMAL}
     * @return instância de {@link Font} configurada
     */
    public static Font fonte(double tamanho, boolean negrito) {
        return Font.font(Font.getDefault().getFamily(), negrito ? FontWeight.BOLD : FontWeight.NORMAL, tamanho);
    }

    /**
     * Aplica cor de texto e fonte a um componente {@link Labeled} (como
     * {@link Label} ou {@link Button}).
     *
     * @param l       componente textual a estilizar
     * @param cor     código de cor web/hexadecimal aceite por {@link Color#web(String)}
     * @param tamanho tamanho da fonte
     * @param negrito {@code true} para texto em negrito, {@code false} caso contrário
     */
    public static void texto(Labeled l, String cor, double tamanho, boolean negrito) {
        l.setTextFill(Color.web(cor));
        l.setFont(fonte(tamanho, negrito));
    }

    /**
     * Cria um {@link Background} de cor sólida com cantos arredondados uniformes.
     *
     * @param cor  código de cor web/hexadecimal
     * @param raio raio dos cantos arredondados
     * @return fundo sólido criado
     */
    public static Background fundo(String cor, double raio) {
        return fundo(Color.web(cor), raio);
    }

    /**
     * Cria um {@link Background} preenchido com qualquer {@link Paint} (cor ou
     * gradiente) e raio de canto uniforme.
     *
     * @param pintura pintura a aplicar no preenchimento
     * @param raio    raio dos cantos arredondados
     * @return fundo configurado
     */
    public static Background fundo(Paint pintura, double raio) {
        return new Background(new BackgroundFill(pintura, new CornerRadii(raio), Insets.EMPTY));
    }

    /**
     * Cria um gradiente linear vertical entre duas cores.
     *
     * @param cima  cor no topo do gradiente
     * @param baixo cor na base do gradiente
     * @return gradiente linear vertical {@link LinearGradient}
     */
    public static LinearGradient gradiente(String cima, String baixo) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(cima)), new Stop(1, Color.web(baixo)));
    }

    /**
     * Cria uma borda sólida contínua com raio de canto uniforme.
     *
     * @param cor     cor da borda
     * @param largura espessura do traço da borda
     * @param raio    raio dos cantos arredondados
     * @return instância de {@link Border} configurada
     */
    public static Border borda(String cor, double largura, double raio) {
        return new Border(new BorderStroke(Color.web(cor), BorderStrokeStyle.SOLID,
                new CornerRadii(raio), new BorderWidths(largura)));
    }

    /**
     * Cria um efeito de sombra gaussiana com deslocamento vertical.
     *
     * @param cor    cor da sombra
     * @param raio   raio de desfocagem gaussiana
     * @param spread fator de espalhamento da sombra
     * @param dy     deslocamento vertical da sombra
     * @return efeito {@link DropShadow} configurado
     */
    public static DropShadow sombra(String cor, double raio, double spread, double dy) {
        return new DropShadow(BlurType.GAUSSIAN, Color.web(cor), raio, spread, 0, dy);
    }

    /**
     * Aplica fundo sólido, borda opcional e cantos arredondados a uma região
     * JavaFX.
     *
     * @param r        região alvo
     * @param cor      cor de fundo
     * @param corBorda cor da borda de espessura {@code 1}, ou {@code null} para sem borda
     * @param raio     raio dos cantos arredondados
     */
    public static void caixa(Region r, String cor, String corBorda, double raio) {
        r.setBackground(fundo(cor, raio));
        r.setBorder(corBorda == null ? null : borda(corBorda, 1, raio));
    }

    // Botões (com efeito ao passar o rato)

    /**
     * Guarda as configurações visuais de um botão para os estados normal, hover,
     * desativado e destacado.
     */
    private static final class EstiloBotao {
        private String fundo;
        private String fundoHover;
        private String corTexto;
        private final String corBorda;
        private final double raio;

        /**
         * Inicializa o conjunto de cores e geometria de um estilo de botão.
         *
         * @param fundo      cor de fundo no estado normal
         * @param fundoHover cor de fundo ao passar o rato (quando ativo)
         * @param corTexto   cor do texto do botão
         * @param corBorda   cor da borda (ou {@code null} sem borda)
         * @param raio       raio dos cantos arredondados
         */
        private EstiloBotao(String fundo, String fundoHover, String corTexto, String corBorda, double raio) {
            this.fundo = fundo;
            this.fundoHover = fundoHover;
            this.corTexto = corTexto;
            this.corBorda = corBorda;
            this.raio = raio;
        }
    }

    /**
     * Configura fonte, preenchimento interno, cursor, borda e ouvintes reativos
     * para alterações de {@code hover} e {@code disabled} num {@link Button}.
     *
     * @param b       botão a configurar
     * @param e       especificação visual do botão
     * @param tamanho tamanho da fonte
     * @param negrito {@code true} para fonte em negrito
     * @param espaco  margens internas ({@link Insets}) do botão
     */
    private static void botao(Button b, EstiloBotao e, double tamanho, boolean negrito, Insets espaco) {
        boolean primeiraVez = !b.getProperties().containsKey(CHAVE_BOTAO);
        b.getProperties().put(CHAVE_BOTAO, e);
        b.setFont(fonte(tamanho, negrito));
        b.setPadding(espaco);
        b.setCursor(Cursor.HAND);
        b.setBorder(e.corBorda == null ? null : borda(e.corBorda, 1, e.raio));
        if (primeiraVez) {
            // Reaplica o estilo sempre que o rato entra/sai ou quando o botão fica desativado.
            b.hoverProperty().addListener((obs, antes, agora) -> pintarBotao(b));
            b.disabledProperty().addListener((obs, antes, agora) -> pintarBotao(b));
        }
        pintarBotao(b);
    }

    /**
     * Atualiza o fundo, a cor do texto e a opacidade de um botão de acordo com o
     * seu estado atual de {@code hover} e {@code disabled}.
     *
     * @param b botão a repintar
     */
    private static void pintarBotao(Button b) {
        EstiloBotao e = (EstiloBotao) b.getProperties().get(CHAVE_BOTAO);
        b.setBackground(fundo(b.isHover() && !b.isDisabled() ? e.fundoHover : e.fundo, e.raio));
        b.setTextFill(Color.web(e.corTexto));
        b.setOpacity(b.isDisabled() ? 0.45 : 1);
    }

    /**
     * Aplica o estilo de botão principal em dourado com texto escuro.
     *
     * @param b botão a estilizar
     */
    public static void botaoPrincipal(Button b) {
        botao(b, new EstiloBotao(OURO, OURO_CLARO, ROXO_ESCURO, null, 8), 16, true, new Insets(12, 34, 12, 34));
    }

    /**
     * Aplica o estilo secundário semitransparente sobre painéis.
     *
     * @param b botão a estilizar
     */
    public static void botaoSecundario(Button b) {
        botao(b, new EstiloBotao("#ffffff1f", "#ffffff38", TEXTO, null, 8), 14, false, new Insets(8, 18, 8, 18));
    }

    /**
     * Aplica o estilo escuro com borda subtil pensado para sobrepor cenários
     * animados no menu.
     *
     * @param b botão a estilizar
     */
    public static void botaoMenu(Button b) {
        botao(b, new EstiloBotao("#140c28b3", "#4a3b7ae6", TEXTO, "#ffffff33", 8), 14, false,
                new Insets(8, 18, 8, 18));
    }

    /**
     * Aplica o estilo padrão aos botões de ação durante a partida.
     *
     * @param b botão a estilizar
     */
    public static void botaoAcao(Button b) {
        botao(b, new EstiloBotao(ROXO_BOTAO, "#5c4a96", TEXTO, null, 8), 15, false, new Insets(10, 24, 10, 24));
    }

    /**
     * Aplica o estilo arredondado com realce vermelho no hover para botões de
     * fechar janelas ou sobreposições.
     *
     * @param b botão a estilizar
     */
    public static void botaoFechar(Button b) {
        botao(b, new EstiloBotao("#ffffff1a", "#e53935", TEXTO, null, 20), 16, false, new Insets(4, 11, 4, 11));
    }

    /**
     * Alterna um botão de ação configurado previamente entre o destaque dourado
     * e o estilo roxo normal.
     *
     * @param b        botão de ação a atualizar
     * @param destacar {@code true} para destacar a dourado e em negrito, {@code false}
     *                 para voltar ao estilo normal
     */
    public static void destacar(Button b, boolean destacar) {
        EstiloBotao e = (EstiloBotao) b.getProperties().get(CHAVE_BOTAO);
        if (e == null) {
            return;
        }
        if (destacar) {
            e.fundo = OURO;
            e.fundoHover = OURO_CLARO;
            e.corTexto = ROXO_ESCURO;
        } else {
            e.fundo = ROXO_BOTAO;
            e.fundoHover = "#5c4a96";
            e.corTexto = TEXTO;
        }
        b.setFont(fonte(15, destacar));
        pintarBotao(b);
    }

    // Cartas e mensagens

    /**
     * Aplica gradiente de fundo e borda a uma região de carta consoante o
     * {@link TipoCarta}, ou o visual de verso quando {@code tipo} é {@code null}.
     *
     * @param r       região visual da carta
     * @param tipo    tipo da carta, ou {@code null} para o verso da carta
     * @param raio    raio dos cantos arredondados da carta
     * @param largura espessura da borda da carta
     */
    public static void carta(Region r, TipoCarta tipo, double raio, double largura) {
        String cima;
        String baixo;
        String corBorda;
        if (tipo == null) {
            cima = ROXO_BOTAO;
            baixo = ROXO;
            corBorda = OURO;
        } else {
            switch (tipo) {
                case MONSTRO -> {
                    cima = "#7b1f24";
                    baixo = "#4a1014";
                    corBorda = "#ff6b6b";
                }
                case TESOURO -> {
                    cima = "#8a6d12";
                    baixo = "#4f3e08";
                    corBorda = OURO;
                }
                case ARMADILHA -> {
                    cima = "#5a4a3a";
                    baixo = "#2f261d";
                    corBorda = "#ff9f43";
                }
                case MAGIA -> {
                    cima = "#3949ab";
                    baixo = "#1a237e";
                    corBorda = "#9fa8ff";
                }
                case ENIGMA -> {
                    cima = "#00796b";
                    baixo = "#004d40";
                    corBorda = "#64ffda";
                }
                case DESCANSO -> {
                    cima = "#bf5b17";
                    baixo = "#6d2f08";
                    corBorda = "#ffb74d";
                }
                default -> {
                    cima = "#1f6b45";
                    baixo = "#0f3d26";
                    corBorda = "#6ee7a8";
                }
            }
        }
        r.setBackground(fundo(gradiente(cima, baixo), raio));
        r.setBorder(borda(corBorda, largura, raio));
    }

    /**
     * Categorias visuais usadas para estilizar mensagens de feedback apresentadas
     * ao jogador.
     */
    public enum TipoMensagem {
        /** Mensagem neutra ou informativa padrão. */
        NORMAL,

        /** Mensagem de êxito, ganho ou resolução favorável. */
        SUCESSO,

        /** Mensagem de erro, dano ou resultado adverso. */
        FALHA,

        /** Mensagem de atenção ou aviso. */
        AVISO
    }

    /**
     * Estiliza uma etiqueta ({@link Label}) de mensagem com cor, fundo,
     * preenchimento e alinhamento adequados ao {@link TipoMensagem}.
     *
     * @param l    etiqueta a estilizar
     * @param tipo categoria visual da mensagem
     */
    public static void mensagem(Label l, TipoMensagem tipo) {
        String cor;
        String fundo;
        switch (tipo) {
            case SUCESSO -> {
                cor = "#b9f6ca";
                fundo = "#4caf5040";
            }
            case FALHA -> {
                cor = "#ffcdd2";
                fundo = "#e5393540";
            }
            case AVISO -> {
                cor = "#ffe0b2";
                fundo = "#ff9f4340";
            }
            default -> {
                cor = TEXTO;
                fundo = "#00000000";
            }
        }
        texto(l, cor, 16, false);
        l.setBackground(fundo(fundo, 8));
        l.setPadding(new Insets(10, 16, 10, 16));
        l.setTextAlignment(TextAlignment.CENTER);
        l.setAlignment(Pos.CENTER);
    }

    // Aplicar os papéis definidos no FXML

    /**
     * Percorre recursivamente uma árvore de nós JavaFX e aplica os estilos
     * correspondentes às classes de estilo ({@code styleClass}) de cada nó.
     *
     * @param no nó raiz ou subárvore a estilizar
     */
    public static void aplicar(Node no) {
        for (String papel : no.getStyleClass()) {
            aplicarPapel(no, papel);
        }
        if (no instanceof Parent) {
            Parent pai = (Parent) no;
            for (Node filho : pai.getChildrenUnmodifiable()) {
                aplicar(filho);
            }
        }
    }

    /**
     * Aplica ao nó indicado o estilo visual associado a um nome de papel
     * ({@code styleClass}) definido no FXML.
     *
     * @param no    nó gráfico alvo
     * @param papel nome da classe de estilo/papel a aplicar
     */
    private static void aplicarPapel(Node no, String papel) {
        switch (papel) {
            // Fundos e painéis
            case "fundo" -> ((Region) no).setBackground(fundo(gradiente(ROXO_ESCURO, ROXO), 0));
            case "barra-topo", "barra-fundo" -> ((Region) no).setBackground(fundo("#00000040", 0));
            case "painel-torre" -> {
                Region r = (Region) no;
                r.setBackground(fundo(gradiente("#120c24", "#2a1f4a"), 12));
                r.setBorder(borda("#ffffff1f", 1, 12));
                r.setEffect(sombra("#00000080", 14, 0.2, 4));
            }
            case "painel-menu" -> {
                Region r = (Region) no;
                r.setBackground(fundo("#140c28c7", 14));
                r.setBorder(borda("#f4d35e8c", 1.5, 14));
                r.setEffect(sombra("#00000099", 20, 0.2, 6));
            }
            // Textos
            case "etiqueta" -> texto((Labeled) no, TEXTO_ETIQUETA, 12, true);
            case "texto-secundario" -> texto((Labeled) no, TEXTO_SECUNDARIO, 12, false);
            case "stat-titulo" -> texto((Labeled) no, TEXTO_SECUNDARIO, 11, true);
            case "stat-valor" -> texto((Labeled) no, BRANCO, 18, true);
            case "stat-pequeno" -> texto((Labeled) no, TEXTO, 12, false);
            case "pontuacao" -> ((Labeled) no).setTextFill(Color.web(OURO));
            case "titulo-menu" -> {
                texto((Labeled) no, OURO, 44, true);
                no.setEffect(sombra("#ff9f43", 22, 0.35, 0));
            }
            case "subtitulo-menu" -> {
                texto((Labeled) no, "#e6dcff", 16, false);
                no.setEffect(sombra("#000000cc", 6, 0.4, 1));
            }
            case "mensagem" -> mensagem((Label) no, TipoMensagem.NORMAL);
            // Carta
            case "carta" -> {
                carta((Region) no, null, 16, 3);
                no.setEffect(sombra("#00000080", 18, 0.2, 6));
            }
            case "carta-tipo" -> texto((Labeled) no, "#ffffffbf", 13, true);
            case "carta-nome" -> {
                texto((Labeled) no, BRANCO, 22, true);
                ((Labeled) no).setTextAlignment(TextAlignment.CENTER);
            }
            case "carta-descricao" -> {
                Labeled l = (Labeled) no;
                l.setTextFill(Color.web("#ffffffd9"));
                l.setFont(Font.font(Font.getDefault().getFamily(), FontWeight.NORMAL, FontPosture.ITALIC, 14));
                l.setTextAlignment(TextAlignment.CENTER);
            }
            case "carta-detalhes" -> {
                texto((Labeled) no, BRANCO, 14, true);
                ((Labeled) no).setTextAlignment(TextAlignment.CENTER);
            }
            case "carta-moldura" -> {
                Region r = (Region) no;
                r.setBackground(fundo("#00000040", 60));
                r.setMinWidth(125);
                r.setMaxWidth(125);
            }
            // Botões
            case "botao-principal" -> botaoPrincipal((Button) no);
            case "botao-secundario" -> botaoSecundario((Button) no);
            case "botao-menu" -> botaoMenu((Button) no);
            case "botao-acao" -> botaoAcao((Button) no);
            case "historico" -> {
                Region r = (Region) no;
                r.setBackground(fundo("#00000040", 8));
            }
            // Campos de texto e listas: cantos arredondados e borda dourada
            case "campo" -> {
                Control c = (Control) no;
                c.setBackground(fundo("#f5f2ff", 6));
                c.setBorder(borda("#f4d35e99", 1, 6));
                c.setPrefHeight(34);
            }
            default -> {
                // Papel sem estilo próprio (por exemplo "stat"): não faz nada
            }
        }
    }
}