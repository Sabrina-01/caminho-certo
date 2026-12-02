# Caminho Certo

Um jogo de labirintos para Android em que o próprio labirinto ensina as regras. Você atravessa uma carta até a saída. A cada labirinto aparece uma ideia nova: portas que só abrem com a seta para cima, giros da carta, o outro lado da carta e saídas que exigem uma sequência de giros. Não há tutorial em texto: aprende-se jogando.

Trabalho final de Programação de Dispositivos Móveis (Univali, Itajaí), professor Thiago Felski Pereira.

> Inspirado no jogo de cartas One Card Maze — onecardmaze.com. Nome, arte, labirintos e código deste projeto são próprios.

## Capturas de tela

| Menu de fases | Porta bloqueada |
|---|---|
| <img src="https://github.com/user-attachments/assets/63196d0d-51ce-45e9-af57-6bd23fecb5bb" alt="Menu com capítulos e fases" width="250"> | <img src="https://github.com/user-attachments/assets/25a87568-1d8f-4724-b863-ab4c292cbacc" alt="Porta bloqueada pela orientação da seta" width="250"> |

| Giro de 90° | Outro lado da carta |
|---|---|
| <img src="https://github.com/user-attachments/assets/6928004a-b1b2-4d5b-a006-8d224824bcdc" alt="Carta girada em 90°" width="250"> | <img src="https://github.com/user-attachments/assets/621e4461-09a3-4472-ae67-fa29c3f22899" alt="Face B após virar a carta" width="250"> |

## Como jogar

- Os botões ↑ ← ↓ → são direções **da tela**. Quando a carta gira, o que cada botão faz no cartão muda.
- Uma **porta** (barra terracota com seta branca) só abre quando a seta aponta **para cima na tela**. O triângulo fixo no topo do mapa marca esse "para cima".
- O ícone de **seta circular** gira a carta um quarto de volta (sentido horário) ao chegar nele.
- O ícone de **duas setas opostas** vira a carta: o jogador passa para o outro lado, na mesma posição.
- Algumas saídas só valem depois de uma **sequência de rotações** (o aviso diz qual).
- **Desfazer** volta o último movimento. **Rastro** lista, por passo, qual lado da carta estava "para cima".
- **Dica**: três níveis (a regra, onde olhar, o próximo passo). Nunca mostra a solução inteira.

## Eixo de ampliação E3 — Dicas progressivas

O botão **Dica** oferece ajuda em três etapas. A primeira lembra a regra do labirinto. A segunda destaca no mapa um ponto relevante, como uma porta ou um ícone. A terceira indica um único movimento a partir da posição atual. Por exemplo, diante de uma porta fechada, o jogador pode pedir uma orientação e ainda decidir como continuar.

A lógica está em `domain/Dicas.kt`. A segunda e a terceira dicas consultam o caminho calculado por `resolver` a partir do estado atual. Quando a saída está inacessível desse ponto, o jogo sugere desfazer movimentos.

## Progressão

3 níveis, 12 labirintos. Um labirinto abre quando o anterior é concluído. O nível seguinte abre ao concluir 3 labirintos do nível atual. Labirintos trancados mostram o motivo na lista. O progresso fica salvo no aparelho (Room) e pode ser zerado no menu.

## Como compilar

Requisitos: Android Studio recente (usa AGP 9.4.1, Kotlin 2.2.10) e JDK 17 ou superior.

1. `git clone` este repositório e abra a pasta no Android Studio.
2. Aguarde o Gradle sincronizar (o `local.properties` é criado pelo próprio Android Studio e não vai para o Git).
3. Rode no emulador ou no celular (Run). Ou, pelo terminal: `./gradlew assembleDebug`. O APK sai em `app/build/outputs/apk/debug/app-debug.apk`.
   No Windows (PowerShell), use `.\gradlew.bat assembleDebug`. O projeto usa o Android SDK 37 e requer um aparelho ou emulador com API 26 ou superior.
4. Testes: `./gradlew testDebugUnitTest` (rodam na JVM, sem emulador). No PowerShell, use `.\gradlew.bat testDebugUnitTest`.

O app funciona offline e sem conta. Não usa permissões nem chaves de API.

## Arquitetura

```
domain/   regra do jogo, sem Android: Direcao, Labirinto, EstadoJogo, Regras (mover, desfazer),
          Solver (busca o menor caminho), Dicas, Progressao, Validacao
data/     leitura do JSON (LabirintoJson), assets, Room (progresso)
ui/       JogoViewModel (um UiState via StateFlow), telas Compose, desenho do mapa
```

- **Estado único e imutável**: `UiState` (com `EstadoJogo` dentro) no `JogoViewModel`, exposto como `StateFlow` e lido com `collectAsStateWithLifecycle()`.
- **Regra pura**: `fun mover(estado: EstadoJogo, direcao: Direcao): EstadoJogo` em `domain/Regras.kt`. Nenhuma regra mora em `@Composable`.
- **Giro é estado**: a carta gira porque `posicao.giros` mudou; o desenho só anima até `giros * 90°`.
- **Testes** em `app/src/test/`: movimento, porta bloqueada com mensagem, giro que abre porta, desfazer, sequência de saída, virar, rastro, dicas, progressão, e um teste que **resolve os 12 labirintos do JSON real** com a mesma função `mover`.

## Formato dos labirintos

Os labirintos são dados em `app/src/main/assets/labirintos.json`. **Para acrescentar um labirinto, edite só esse arquivo**: a interface não muda. Ao abrir o app, cada labirinto é validado (`domain/Validacao.kt`) e o erro diz qual labirinto e o que está errado. Os testes também conferem que todo labirinto tem solução.

Um labirinto é um grafo: pontos (nós) ligados por passagens retas. Exemplo completo (os comentários `//` são só explicação; JSON de verdade não aceita comentários):

```jsonc
{
  "formato": 1,
  "labirintos": [
    {
      "id": "exemplo-01",          // identificador único (é o que o progresso guarda)
      "nome": "Porta e giro",      // nome mostrado no menu
      "nivel": 2,                  // nível (1, 2, 3...)
      "nivelNome": "Giros",        // nome do nível (igual em todos os labirintos do nível)
      "ordem": 1,                  // posição dentro do nível: 1, 2, 3... sem repetir
      "novaMecanica": "giro",      // opcional: a mecânica que este labirinto ensina
      "mecanicas": ["percurso", "porta", "giro"],  // tudo o que aparece nele
      "dica": "Uma porta só abre com a seta para cima.",  // dica de nível 1
      "inicio": "a",               // nó onde o jogador começa
      "saida": {
        "no": "c",                 // nó da saída (sem ícone)
        "sequencia": [90]          // opcional: rotações exigidas ao chegar, em graus
      },
      "nos": [                     // pontos do mapa: x e y inteiros (y cresce para baixo)
        { "id": "a", "x": 0, "y": 0 },
        { "id": "b", "x": 2, "y": 0 },
        { "id": "d", "x": 2, "y": 2 },
        { "id": "c", "x": 4, "y": 0 }
        // "face": "B" coloca o nó do outro lado da carta (padrão é "A")
      ],
      "arestas": [                 // passagens: sempre horizontais ou verticais
        { "de": "a", "para": "b" },
        { "de": "b", "para": "d" },
        // porta: a seta está impressa na carta e pode ser CIMA, DIREITA, BAIXO ou ESQUERDA
        { "de": "b", "para": "c", "seta": "ESQUERDA" }
      ],
      "icones": [                  // ícones em nós
        { "no": "d", "tipo": "GIRO" }
        // { "no": "x", "tipo": "VIRAR", "destino": "x2" }  // x2: outra face, mesma posição
      ]
    }
  ]
}
```

Regras que a validação confere: ids únicos, início e saída existentes, passagens retas, no máximo uma passagem por direção em cada nó, `VIRAR` com destino na outra face e na mesma posição, saída sem ícone.

Conta da porta: ela abre quando `(seta + giros) mod 4` aponta para cima, com CIMA=0, DIREITA=1, BAIXO=2, ESQUERDA=3.

## Uso de IA (declaração)

O código deste projeto foi desenvolvido com ajuda do Claude (Anthropic), um assistente de IA. O ChatGPT auxiliou na revisão deste README, na implementação da interface inspirada em cordel e na correção da referência de cor no painel de dicas.

**Onde o Claude foi usado.**

- **Estrutura do projeto**: a organização em `domain/`, `data/` e `ui/`.
- **Regras do jogo** (`domain/`): `mover`, `desfazer`, a conta da porta, os ícones de giro e de virar, a sequência exigida na saída, a progressão e a validação dos labirintos. Os comentários que explicam o porquê de cada passo também foram escritos com ajuda do Claude.
- **Solver** (`domain/Solver.kt`): a busca em largura sobre `mover` e as dicas que dependem dela (`domain/Dicas.kt`).
- **Desenho em Canvas** (`ui/MapaLabirinto.kt`): o mapa do labirinto e a rotação animada da carta.
- **Testes** (`app/src/test/`): os testes de regras, progressão e dos labirintos do JSON.
- **README** e demais documentos do repositório.

**O que verificamos.**

- Os 23 testes automáticos da regra do jogo (app/src/test/) foram executados durante o desenvolvimento com o Claude e passaram, incluindo um teste que resolve os 12 labirintos do arquivo labirintos.json real usando a mesma função mover do jogo.
- A compilação (assembleDebug) também foi executada com sucesso nesse ambiente. O APK gerado não declara permissão de internet.
- Depois, o Dhavi fez alterações apenas em comentários e documentação (pacote domain/, README, EQUIPE.md e docs/). Foi conferido, comparando com a versão anterior, que nenhuma linha de código mudou.
- Em 2 de dezembro de 2026, após a correção do painel de dicas, Sabrina testou o app no emulador Pixel 4 XL (API 29) do Android Studio e em um celular Android físico. O app funcionou nos dois ambientes.

- Na cópia local usada para testar no Android Studio, a equipe executou `testDebugUnitTest assembleDebug` pelo Gradle. O terminal registrou `BUILD SUCCESSFUL` em 33 segundos.

## Equipe

Ver [EQUIPE.md](EQUIPE.md).

## Licença

MIT. Ver [LICENSE](LICENSE).
