# A Torre Mágica

Jogo de cartas e dados feito em **Java 21** com **JavaFX 21**, para a unidade curricular de **Programação Orientada por Objetos** (CTeSP em Tecnologias Informáticas, 2026/2027).

O jogador é um herói que tem de subir os **50 andares** de uma torre para salvar a princesa guardada pelo **Dragão**. Em cada andar sai uma carta, e é o **dado** que decide se o herói sobe ou desce, quanta vida perde e quantos pontos ganha.

**Grupo:** Beatriz de Brito Rodrigues (2026134247) · Guilherme Paulo (2026134270) · Joana Gonçalves Charneca (2026134219)
**Docente:** Leandro Francisco


---

## Como executar

### Requisitos

- **JDK 21** ou superior.
- **Ligação à Internet na primeira execução**: o Maven descarrega o JavaFX automaticamente. Não é preciso instalar o JavaFX nem o Maven.

> O código está na pasta **`projeto`** deste repositório. Todos os passos abaixo são feitos dentro dessa pasta.

### No IntelliJ IDEA (recomendado)

1. Clonar o repositório, ou descarregá-lo em **Code → Download ZIP** e extrair:
   ```bash
   git clone https://github.com/Beatrizbr2/Torre-M-gica.git
   ```
2. No IntelliJ, escolher **File → Open** e abrir a pasta **`projeto`** (a que tem o `pom.xml`).
3. Se aparecer a pergunta, escolher **Trust Project**.
4. Esperar que o Maven descarregue as dependências (barra de progresso em baixo, à direita).
5. Confirmar que o projeto usa o JDK 21: **File → Project Structure → Project → SDK**.
6. Abrir `src/main/java/com/example/torremagica/Launcher.java` e carregar no **▶** ao lado de `main`.

Também se pode correr pelo painel **Maven**: **Plugins → javafx → javafx:run**.

> **Porquê o `Launcher`?** No IntelliJ, correr diretamente uma classe que estende `Application` pode dar o erro *"JavaFX runtime components are missing"*. O `Launcher` arranca a classe principal, `TorreMagicaApp`, sem esse problema.

### Na linha de comandos

```bash
# Windows
.\mvnw.cmd clean javafx:run

# Linux / macOS
./mvnw clean javafx:run
```

Quem já tiver o Maven instalado também pode usar `mvn clean javafx:run`.

### Ranking

O Top 5 é guardado no ficheiro **`ranking_torre.txt`**, criado na pasta a partir da qual o jogo é executado. Se o ficheiro não existir ou estiver danificado, o jogo começa na mesma, com o ranking vazio, e mostra um aviso.

---

## Objetivo do jogo

A princesa está presa no **andar 50** da Torre Mágica, guardada pelo **Dragão**. O jogador começa como **Aprendiz** no andar 1 e sobe a torre andar a andar. Pelo caminho junta pontos, compra heróis mais fortes nos **acampamentos**, vence o **Troll** (andar 25) e, no topo, derrota o dragão para salvar a princesa.

- **Vitória:** derrotar o Dragão no andar 50.
- **Derrota:** ficar sem vida e sem vidas para renascer.

## Como se joga

No menu inicial escreve-se o **nome** (obrigatório, até 20 caracteres) e escolhe-se a **dificuldade**. Se o nome estiver vazio, aparece um aviso a vermelho na mesma janela.

Em cada andar há, no máximo, 3 passos:

1. **Tirar carta** — revela o que está no andar.
2. **Escolher** (só em algumas cartas) — lutar ou fugir, alto ou baixo, descansar ou treinar.
3. **Lançar o dado** (6 faces) — resolve a carta.

Regra geral: se venceres a carta, **sobes um andar**; se falhares, **perdes vida e desces um andar**.

O jogo não deixa fazer as coisas fora de ordem (por exemplo, lançar o dado sem tirar carta). Se tentares, aparece uma mensagem a explicar o que tens de fazer.

**Dado justo:** o dado funciona como um saco com os números de 1 a 6 baralhados. Em cada 6 lançamentos sai cada número uma vez, por isso não há azares seguidos.
**Menos cartas repetidas:** o baralho lembra-se das últimas 3 cartas e tenta não as repetir.

### Cartas

| Carta | O que acontece |
|---|---|
| **Monstro** | **Lutar:** se o dado for maior ou igual à força do monstro, ganhas a recompensa e sobes; senão perdes vida e desces. **Fugir:** não perdes vida, só desces um andar (e não ganhas pontos). |
| **Armadilha** | Se o dado for maior ou igual ao valor de fuga, escapas e sobes. Senão perdes vida e desces. |
| **Tesouro** | Ganhas o valor do tesouro mais 10 pontos por cada ponto do dado, e sobes. |
| **Poção** | Recuperas vida igual a dado × cura (sem passar da vida máxima), e sobes. |
| **Fada Madrinha** | Bênção: +1 no dado durante as 3 cartas seguintes, e sobes. |
| **Portal Mágico** | 5–6: sobes 2 andares · 3–4: sobes 1 · 1–2: desces 2. |
| **Esfinge** | Apostas se o dado sai alto (4–6) ou baixo (1–3). Acertar vale 150 pontos. |
| **Fogueira** | Escolhes descansar (recuperas vida) ou treinar (ganhas pontos). |
| **Troll** | Chefe do andar 25. Bloqueia a passagem até ser vencido. Não se pode fugir. |
| **Dragão** | Chefe final, sempre no andar 50. Não se pode fugir. |

### A torre: 5 zonas de 10 andares

| Andares | Zona |
|---|---|
| 1–10 | Masmorras |
| 11–20 | Biblioteca Proibida |
| 21–30 | Ponte do Troll |
| 31–40 | Cripta Gelada |
| 41–50 | Covil do Dragão |

Cada zona é mais perigosa do que a anterior (mais ameaças e mais dano; monstros mais fortes a partir da Cripta Gelada), mas os pontos também valem mais: de ×1 nas Masmorras até ×2,2 no Covil do Dragão.

### Acampamentos (andares 10, 20, 30 e 40)

- Não têm carta. São **pontos de controlo**: depois de passares um acampamento, nunca desces abaixo dele.
- Na primeira visita, curam 40% da vida máxima.
- A subir, não se passa um acampamento sem parar (nem com o Portal).
- Têm uma **loja** onde se gastam pontos:

| Artigo | Preço base (× dificuldade) | Efeito |
|---|---|---|
| **Cavaleiro** | 800 | +30 de vida máxima. |
| **Arqueira** | 1800 | +1 no dado contra monstros (exceto chefes). |
| **Mago** | 3000 | As poções curam o dobro; 3 escudos mágicos que evitam descer de andar. |
| **Poção Grande** | 400 | Recupera metade da vida máxima. |
| **Vida Extra** | 2000 (+1000 por cada compra) | Mais uma vida. |

O **Aprendiz** é o herói inicial e não tem habilidade. Um herói já comprado pode voltar a ser escolhido de graça em qualquer acampamento. Para sair do acampamento, carrega em **Continuar a subida**.

### Vidas

Se a vida chegar a 0, perdes **uma vida** e **metade dos pontos para gastar**, e renasces com a vida cheia no andar a seguir ao último acampamento. Sem vidas, perdes o jogo.

### Níveis de dificuldade

| Nível | Vidas | Pontos | Dano | Ameaças | Preços da loja |
|---|---|---|---|---|---|
| Fácil | 5 | ×1 | ×0,9 | +0% | ×0,7 |
| Médio | 4 | ×1,5 | ×1,45 | +6% | ×0,9 |
| Difícil | 3 | ×2 | ×1,75 | +10% | ×1,1 |

### Pontuação

- Os pontos de cada carta são multiplicados pelo nível de dificuldade e pela zona.
- Há dois contadores: a **pontuação** (tudo o que ganhaste; nunca desce) e os **pontos para gastar** na loja.
- **Bónus de vitória:** 10 pontos por cada ponto de vida que resta, também multiplicados pela dificuldade e pela zona.
- A **pontuação máxima** é o 1.º lugar do **ranking** (Top 5 com nome, herói, dificuldade, andar máximo e pontos). Aparece no ecrã de jogo e no ecrã final. As derrotas também entram no ranking.
- No fim da partida podes começar uma **nova partida** ou voltar ao **Menu principal**.

---

## Estrutura do código

```
projeto/
├── pom.xml                      Maven: Java 21 e JavaFX 21
├── mvnw, mvnw.cmd, .mvn/        Maven Wrapper
└── src/main/
    ├── java/com/example/torremagica/
    │   ├── Launcher.java        Arranque no IntelliJ
    │   ├── TorreMagicaApp.java  Classe principal JavaFX
    │   ├── modelo/              Regras do jogo (não usa JavaFX)
    │   │   ├── cartas/          Carta (abstrata), as 9 cartas, CartaComEscolha (interface)
    │   │   ├── herois/          Heroi (abstrata), Aprendiz, Cavaleiro, Arqueira, Mago
    │   │   └── excecoes/        AcaoInvalidaException, CompraInvalidaException, PontuacaoException
    │   ├── controlador/         Liga a interface ao modelo
    │   └── vista/               Componentes desenhados em JavaFX (sem CSS)
    └── resources/com/example/torremagica/
        ├── menu-view.fxml       Janela inicial
        └── jogo-view.fxml       Janela principal
```

**Conceitos de POO:** herança e classes abstratas (`Carta`, `Heroi`, `ArtigoLoja`, `JanelaSobreposta`), interface (`CartaComEscolha`), polimorfismo (`aplicarEfeito`, `ajustarDado`, `aplicar`), enumerações (`Dificuldade`, `ZonaTorre`, `EstadoPartida`…), exceções verificadas próprias, coleções e genéricos (`List`, `Set`, `EnumMap`, `Comparable<T>`), leitura e escrita de ficheiros, e separação **Modelo–Vista–Controlador**.
