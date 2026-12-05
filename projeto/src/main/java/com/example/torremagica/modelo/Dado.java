package com.example.torremagica.modelo;

// Coleções e geração aleatória para baralhar os valores do dado
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

// Dado equilibrado que sorteia sem reposição até esvaziar o saco de faces.
public class Dado {

    private final int faces;
    private final Random random;
    // Guarda os valores disponíveis no ciclo atual de lançamentos.
    private final List<Integer> saco = new ArrayList<>();

    // Cria um dado com o número de faces indicado.
    public Dado(int faces) {
        this(faces, new Random());
    }

    // Cria e valida um dado com gerador aleatório próprio.
    public Dado(int faces, Random random) {
        if (faces < 2) {
            throw new IllegalArgumentException("Um dado precisa de pelo menos 2 faces.");
        }
        this.faces = faces;
        this.random = random;
    }

    // Devolve o próximo valor e reabastece o saco quando fica vazio.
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

    // Devolve o total de faces do dado.
    public int getFaces() {
        return faces;
    }

}