# Minha parte: regras do jogo e testes

Dhavi Ioshua Grandó Da Silva. Arquivos: `domain/` (principalmente `Regras.kt`, `Solver.kt`, `Dicas.kt`, `Progressao.kt`) e `app/src/test/`.

## Roteiro de 2 minutos

**1. A ideia (15 s)**
"A regra do jogo fica no pacote `domain/` e não conhece Android nem Compose. Ela é feita de funções puras: recebem um estado e devolvem um estado novo. A tela só desenha esse estado."

**2. A regra de mover (40 s)** (abrir `Regras.kt`, função `mover`)
"Quando o jogador aperta um botão, ele aperta uma direção *da tela*. Mas a carta pode estar girada, e as passagens estão guardadas em direções *do cartão*. Então o primeiro passo é traduzir: `direcaoNaTela.girar(-giros)`. É menos porque estamos desfazendo o giro da carta.
Depois procuro a passagem. Se for uma porta, a seta está impressa no cartão e gira junto com ele: `seta.girar(giros)`. A porta só abre se isso der `CIMA`, o 'para cima' da tela.
Ao chegar no nó, o ícone age: GIRO soma 1 em `giros`, VIRAR troca para o nó da outra face. Por fim, se é a saída, confiro a sequência de rotações exigida."

**3. O desfazer (20 s)**
"Cada movimento guarda a posição antiga numa pilha, `anteriores`. Como a posição tem o nó, os giros e as rotações juntos, desfazer é só tirar a última foto da pilha. Não precisa fazer nenhuma conta ao contrário, nem para desfazer um giro."

**4. O solver (25 s)** (abrir `Solver.kt`)
"O solver faz uma busca em largura usando a mesma função `mover` do jogo. Por ser em largura, o primeiro caminho que vence é o menor. Por usar `mover`, não existe uma segunda cópia das regras que possa discordar do jogo. Ele é usado nas dicas 2 e 3 e nos testes."

**5. Os testes (20 s)** (abrir `app/src/test/`)
"Os testes rodam na JVM, sem emulador, justamente porque a regra é pura. `RegrasTest` cobre movimento, porta bloqueada com a mensagem, giro que abre porta, desfazer, sequência da saída, virar, rastro, solver e dicas. `ProgressaoTest` cobre a liberação dos níveis. E `LabirintosJsonTest` lê o JSON real e resolve cada labirinto com o solver, o que garante que todos têm solução."

## Alterações ao vivo

Para rodar os testes: no Android Studio, clique com o botão direito em `app/src/test` → *Run Tests*; ou, no terminal, `.\gradlew.bat testDebugUnitTest` (Windows) ou `./gradlew testDebugUnitTest`.

### Alteração 1: mudar o aviso de porta bloqueada (fácil, nenhum teste quebra)

1. Abra `domain/Regras.kt`, função `mover`, no bloco `if (setaNaTela != Direcao.CIMA)`.
2. Troque o texto, mantendo as duas partes que o teste confere: `"a seta aponta para cima"` e `${setaNaTela.rotulo}`. Por exemplo:
   ```kotlin
   val texto = "Esta porta está trancada: ela só abre quando a seta aponta para cima. " +
       "Gire a carta. Agora a seta aponta ${setaNaTela.rotulo}."
   ```
3. Rode os testes. `portaFechadaBloqueiaEDizAConDicaoComOsTermosDoJogo` continua passando, porque procura essas duas partes com `contains`.
4. O que explicar: o teste verifica a *informação* da mensagem (a condição e para onde a seta aponta), não a frase inteira. Por isso dá para melhorar o texto sem quebrar nada.
5. Se perguntarem: se você tirar "a seta aponta para cima" do texto, o teste falha. É assim que ele protege a regra de deixar a condição visível para o jogador.

### Alteração 2: liberar o próximo nível com 2 labirintos em vez de 3 (média, mostra os testes funcionando)

1. Abra `domain/Progressao.kt` e mude a constante:
   ```kotlin
   const val MINIMO_PARA_LIBERAR_NIVEL = 2
   ```
2. Rode os testes. Dois testes de `ProgressaoTest` devem falhar, porque esperavam o mínimo de 3:
   - `oNivelSeguinteSoAbreComOMinimoConcluido`
   - `oMotivoDoBloqueioFicaVisivel`
3. Mostre a falha e explique: a regra mudou, então o teste que descrevia a regra antiga avisa.
4. Atualize os testes em `app/src/test/.../ProgressaoTest.kt`:
   ```kotlin
   @Test
   fun oNivelSeguinteSoAbreComOMinimoConcluido() {
       val primeiroDoNivel2 = todos.first { it.nivel == 2 }
       assertFalse(labirintoLiberado(primeiroDoNivel2, todos, setOf("n1-1")))
       assertTrue(labirintoLiberado(primeiroDoNivel2, todos, setOf("n1-1", "n1-2")))
   }
   ```
   E em `oMotivoDoBloqueioFicaVisivel`, troque `"Conclua 3 labirintos do nível 1."` por `"Conclua 2 labirintos do nível 1."`.
5. Rode de novo. O que explicar: a mensagem do menu mudou sozinha, porque `motivoBloqueio` usa a mesma constante da regra.
6. Depois da apresentação, desfaça (ou atualize também a seção "Progressão" do README, que fala em 3).

### Alteração 3: escrever um teste novo (porta que já começa aberta)

1. Abra `app/src/test/.../RegrasTest.kt` e acrescente, antes da função auxiliar `private fun labirinto(...)`:
   ```kotlin
   @Test
   fun portaComSetaParaCimaJaComecaAberta() {
       // a(0,0) --porta(seta CIMA)-- b(2,0) saída
       val l = labirinto(
           nos = listOf(No("a", 0, 0), No("b", 2, 0)),
           passagens = listOf(Passagem("a", "b", seta = Direcao.CIMA)),
           saida = Saida("b")
       )
       val e = mover(iniciar(l), Direcao.DIREITA)
       assertEquals("b", e.posicao.no)
       assertTrue(e.venceu)
   }
   ```
2. Rode só esse teste (seta verde ao lado do nome, no Android Studio).
3. O que explicar: a carta começa com `giros = 0`, então `CIMA.girar(0)` é `CIMA` e a porta abre sem girar nada. O teste monta um labirinto pequeno em código, sem JSON e sem emulador, e chama a mesma `mover` que o botão da tela chama.
4. Variação, se pedirem: troque a seta para `Direcao.BAIXO` e mude a verificação para `assertEquals("a", e.posicao.no)` e `assertEquals(TipoAviso.BLOQUEIO, e.aviso?.tipo)`. A porta fica fechada e o jogador não sai do lugar.

## Perguntas prováveis

- **Por que `girar(-giros)` no botão e `girar(+giros)` na seta?** O botão vai da tela para o cartão, então desfaz o giro. A seta vai do cartão para a tela, então acompanha o giro.
- **Por que `giros` não é guardado com `mod 4`?** Para a animação continuar girando sempre para o mesmo lado (de 270° para 360°, sem voltar para 0°). As regras usam `girar`, que já faz `mod 4`.
- **Como o solver sabe quando parar?** Guarda cada estado visitado pela chave (nó, `giros mod 4`, últimas rotações que a saída confere). Como há um número finito de chaves, a busca termina.
- **Por que um movimento bloqueado não entra no desfazer?** Porque nada aconteceu: a posição não mudou, então não há o que desfazer. O solver usa isso para saber que o movimento foi bloqueado (o número de passos não mudou).
