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

// Centraliza a estilização programática do jogo (sem CSS), mapeando classes FXML para nós JavaFX.
public final class Estilos {

    // Paleta de cores

    // Cores base da interface e chave interna para guardar o estado visual de cada botão.
    public static final String OURO = "#f4d35e";
    public static final String OURO_CLARO = "#ffe27a";
    public static final String ROXO_ESCURO = "#1d1633";
    public static final String ROXO = "#2c2050";
    public static final String ROXO_BOTAO = "#4a3b7a";
    public static final String TEXTO = "#ece6ff";
    public static final String TEXTO_ETIQUETA = "#c9bfe6";
    public static final String TEXTO_SECUNDARIO = "#a99fcc";
    public static final String BRANCO = "#ffffff";

    private static final String CHAVE_BOTAO = "estilo-botao";

    private Estilos() {
        // Classe utilitária: não deve ser instanciada.
    }

    // Blocos básicos

    // Cria uma fonte do sistema com tamanho e peso indicados.
    public static Font fonte(double tamanho, boolean negrito) {
        return Font.font(Font.getDefault().getFamily(), negrito ? FontWeight.BOLD : FontWeight.NORMAL, tamanho);
    }

    // Aplica cor e fonte a qualquer elemento textual (Label, Button, etc.).
    public static void texto(Labeled l, String cor, double tamanho, boolean negrito) {
        l.setTextFill(Color.web(cor));
        l.setFont(fonte(tamanho, negrito));
    }

    // Cria um fundo sólido com cantos arredondados a partir de uma string de cor.
    public static Background fundo(String cor, double raio) {
        return fundo(Color.web(cor), raio);
    }

    // Cria um fundo com cor ou gradiente e raio de canto uniforme.
    public static Background fundo(Paint pintura, double raio) {
        return new Background(new BackgroundFill(pintura, new CornerRadii(raio), Insets.EMPTY));
    }

    // Cria um gradiente linear vertical entre duas cores.
    public static LinearGradient gradiente(String cima, String baixo) {
        return new LinearGradient(0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0, Color.web(cima)), new Stop(1, Color.web(baixo)));
    }

    // Cria uma borda sólida contínua com cantos arredondados.
    public static Border borda(String cor, double largura, double raio) {
        return new Border(new BorderStroke(Color.web(cor), BorderStrokeStyle.SOLID,
                new CornerRadii(raio), new BorderWidths(largura)));
    }

    // Cria uma sombra gaussiana com deslocamento vertical.
    public static DropShadow sombra(String cor, double raio, double spread, double dy) {
        return new DropShadow(BlurType.GAUSSIAN, Color.web(cor), raio, spread, 0, dy);
    }

    // Aplica fundo, borda opcional e cantos arredondados a uma região.
    public static void caixa(Region r, String cor, String corBorda, double raio) {
        r.setBackground(fundo(cor, raio));
        r.setBorder(corBorda == null ? null : borda(corBorda, 1, raio));
    }

    // Botões (com efeito ao passar o rato)

    // Armazena as variantes de cor e geometria de um botão para hover, desativação e destaque.
    private static final class EstiloBotao {
        private String fundo;
        private String fundoHover;
        private String corTexto;
        private final String corBorda;
        private final double raio;

        private EstiloBotao(String fundo, String fundoHover, String corTexto, String corBorda, double raio) {
            this.fundo = fundo;
            this.fundoHover = fundoHover;
            this.corTexto = corTexto;
            this.corBorda = corBorda;
            this.raio = raio;
        }
    }

    // Configura tipografia, espaçamento, cursor e listeners reativos de hover e estado desativado.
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

    // Atualiza fundo, cor do texto e opacidade consoante hover e estado ativo/desativado.
    private static void pintarBotao(Button b) {
        EstiloBotao e = (EstiloBotao) b.getProperties().get(CHAVE_BOTAO);
        b.setBackground(fundo(b.isHover() && !b.isDisabled() ? e.fundoHover : e.fundo, e.raio));
        b.setTextFill(Color.web(e.corTexto));
        b.setOpacity(b.isDisabled() ? 0.45 : 1);
    }

    // Aplica o estilo de destaque principal em dourado.
    public static void botaoPrincipal(Button b) {
        botao(b, new EstiloBotao(OURO, OURO_CLARO, ROXO_ESCURO, null, 8), 16, true, new Insets(12, 34, 12, 34));
    }

    // Aplica o estilo secundário semitransparente.
    public static void botaoSecundario(Button b) {
        botao(b, new EstiloBotao("#ffffff1f", "#ffffff38", TEXTO, null, 8), 14, false, new Insets(8, 18, 8, 18));
    }

    // Aplica o estilo escuro com borda para sobrepor cenários animados no menu.
    public static void botaoMenu(Button b) {
        botao(b, new EstiloBotao("#140c28b3", "#4a3b7ae6", TEXTO, "#ffffff33", 8), 14, false,
                new Insets(8, 18, 8, 18));
    }

    // Aplica o estilo padrão aos botões de ação durante a partida.
    public static void botaoAcao(Button b) {
        botao(b, new EstiloBotao(ROXO_BOTAO, "#5c4a96", TEXTO, null, 8), 15, false, new Insets(10, 24, 10, 24));
    }

    // Aplica o estilo circular para botões de fechar.
    public static void botaoFechar(Button b) {
        botao(b, new EstiloBotao("#ffffff1a", "#e53935", TEXTO, null, 20), 16, false, new Insets(4, 11, 4, 11));
    }

    // Alterna um botão de ação entre destaque dourado e estilo roxo normal.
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

    // Aplica gradiente e borda conforme o TipoCarta, ou o visual de verso quando tipo é null.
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

    // Categorias visuais para mensagens de feedback ao jogador.
    public enum TipoMensagem {
        NORMAL,
        SUCESSO,
        FALHA,
        AVISO
    }

    // Estiliza uma etiqueta de mensagem com cor, fundo e alinhamento adequados ao tipo.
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

    // Percorre recursivamente a árvore de nós e aplica os estilos correspondentes às styleClasses.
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

    // Traduz cada classe de estilo (papel) do FXML para propriedades JavaFX concretas.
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