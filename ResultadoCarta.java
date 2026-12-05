package com.example.torremagica.modelo;

// Objeto imutável com o desfecho da resolução de uma carta.
public class ResultadoCarta {

    // Indicadores de sucesso, pontuação, vida, mensagem, movimento e efeito extra.
    private final boolean sucesso;
    private final int pontos;
    private final int variacaoVida;
    private final String mensagem;
    private final int movimento;
    private final EfeitoEspecial efeito;

    // Cria um resultado padrão (+1 andar no sucesso, -1 na falha) sem efeito especial.
    public ResultadoCarta(boolean sucesso, int pontos, int variacaoVida, String mensagem) {
        this(sucesso, pontos, variacaoVida, mensagem, movimentoNormal(sucesso), EfeitoEspecial.NENHUM);
    }

    // Define o movimento padrão de andares consoante o sucesso da jogada.
    private static int movimentoNormal(boolean sucesso) {
        if (sucesso) {
            return 1;
        }
        return -1;
    }

    // Cria o resultado completo, garantindo NENHUM quando o efeito especial é nulo.
    public ResultadoCarta(boolean sucesso, int pontos, int variacaoVida, String mensagem,
                          int movimento, EfeitoEspecial efeito) {
        this.sucesso = sucesso;
        this.pontos = pontos;
        this.variacaoVida = variacaoVida;
        this.mensagem = mensagem;
        this.movimento = movimento;
        if (efeito == null) {
            this.efeito = EfeitoEspecial.NENHUM;
        } else {
            this.efeito = efeito;
        }
    }

    // Devolve o deslocamento em andares (positivo sobe, negativo desce, 0 mantém).
    public int getMovimento() {
        return movimento;
    }

    // Devolve o efeito especial associado ao resultado.
    public EfeitoEspecial getEfeito() {
        return efeito;
    }

    // Indica se a resolução da carta foi bem-sucedida.
    public boolean isSucesso() {
        return sucesso;
    }

    // Devolve os pontos base obtidos.
    public int getPontos() {
        return pontos;
    }

    // Devolve a variação de vida (positiva para cura, negativa para dano).
    public int getVariacaoVida() {
        return variacaoVida;
    }

    // Devolve a mensagem descritiva do acontecimento.
    public String getMensagem() {
        return mensagem;
    }
}