# Guia para a apresentação (não precisa ir para o repositório)

Cada pessoa deve conseguir explicar a sua parte sem olhar o código e fazer uma alteração pequena na hora.

## A ideia em uma frase
A carta é um grafo. A tela só desenha o estado; a regra é uma função pura `mover(estado, direcao)` que devolve outro estado.

## Parte 1: regras (`domain/`)
- `Regras.kt > mover`: 1) traduz o botão da tela para a direção no cartão (`direcaoNaTela.girar(-giros)`); 2) acha a passagem; 3) se é porta, vê se a seta, girada junto com a carta, aponta para CIMA; 4) chega no nó e o ícone age (GIRO soma 1 em `giros`, VIRAR troca de nó); 5) se é a saída, confere a sequência de rotações.
- `desfazer`: guarda uma pilha de "fotos" (`anteriores`); desfazer tira a última.
- `Solver.kt`: busca em largura usando o próprio `mover`. É por isso que os testes provam que os 12 labirintos têm solução.
- Alterações simples para treinar: mudar a rotação do GIRO para meia volta (`giros + 2`); mudar o aviso de porta bloqueada; fazer a porta abrir com a seta para BAIXO.

## Parte 2: interface (`ui/`)
- `JogoViewModel`: um `UiState` num `StateFlow`; os eventos chamam as funções do domínio.
- `JogoScreen`: lê o estado e desenha; botões chamam `onAndar`, `onDesfazer`.
- `MapaLabirinto`: `animateFloatAsState(giros * 90f)` e `withTransform { rotate }` dentro do Canvas. A rotação vem do estado (armadilha do enunciado: não girar a imagem sem estado).
- Alterações simples: cor da porta (`Cores.kt`), texto do rastro (`descreverRastro`), adicionar um botão.

## Parte 3: dados e publicação (`data/`, `assets/`)
- `labirintos.json` e `LabirintoJson.kt`: ler, validar e entregar `Labirinto`.
- Room: tabela `concluidos` (uma linha por labirinto feito); `zerar()` apaga tudo.
- Alteração simples: acrescentar um 13º labirinto só no JSON e vê-lo no menu sem mexer na interface (rode os testes: eles resolvem o novo labirinto).

## Perguntas prováveis
- Por que o estado é imutável? Porque `copy` cria um estado novo e o Compose só redesenha o que mudou; desfazer vira só guardar o anterior.
- Por que a regra fica fora do `@Composable`? Para testar em segundos e porque a tela pode ser recriada.
- Onde fica "para cima"? Em `mover`: `seta.girar(giros) == CIMA`.
- Como o app funciona offline? Os labirintos vêm do `assets`, o progresso do Room. Sem `INTERNET` no manifesto.
