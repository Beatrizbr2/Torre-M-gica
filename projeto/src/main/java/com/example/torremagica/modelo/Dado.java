package com.example.torremagica.modelo;

// Coleções e geração aleatória para baralhar os valores do dado
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Representa um dado equilibrado de {@code N} faces que sorteia valores entre
 * {@code 1} e {@code faces} sem reposição dentro de cada ciclo: cada face sai
 * uma única vez antes de o saco de valores ser novamente preenchido e baralhado.
 */
public class Dado {

    private final int faces;
    private final Random random;
    // Guarda os valores disponíveis no ciclo atual de lançamentos.
    private final List<Integer> saco = new ArrayList<>();

    /**
     * Cria um dado com o número de faces indicado utilizando um gerador
     * aleatório {@link Random} por omissão.
     *
     * @param faces número de faces do dado (deve ser pelo menos {@code 2})
     * @throws IllegalArgumentException se {@code faces} for inferior a {@code 2}
     */
    public Dado(int faces) {
        this(faces, new Random());
    }

    /**
     * Cria um dado com o número de faces indicado e um gerador aleatório
     * explícito, após validar o número mínimo de faces.
     *
     * @param faces  número de faces do dado (deve ser pelo menos {@code 2})
     * @param random gerador de números aleatórios usado para baralhar o saco
     * @throws IllegalArgumentException se {@code faces} for inferior a {@code 2}
     */
    public Dado(int faces, Random random) {
        if (faces < 2) {
            throw new IllegalArgumentException("Um dado precisa de pelo menos 2 faces.");
        }
        this.faces = faces;
        this.random = random;
    }

    /**
     * Devolve o próximo valor sorteado do dado. Se o saco de faces estiver vazio,
     * preenche-o com os valores de {@code 1} a {@code faces} e baralha-os antes
     * de retirar e devolver um valor.
     *
     * @return valor inteiro obtido no lançamento (entre {@code 1} e {@code faces})
     */
    public int rolar() {
        if (saco.isEmpty()) {
            for (int i = 1; i <= faces; i++) {
                saco.add(i);
            }
            Collections.shuffle(saco, random);
        }
        // Remove e devolve o último elemento do saco.
        int valor = saco.remove(saco.size() - 1);
        return valor;
    }

    /**
     * Devolve o número total de faces do dado.
     *
     * @return quantidade de faces do dado
     */
    public int getFaces() {
        return faces;
    }
}