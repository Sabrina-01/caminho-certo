# Minha parte: dados dos labirintos, persistência e publicação

Arquivos principais: `app/src/main/assets/labirintos.json`, pacote `data/` e `README.md`.

**1. Os labirintos como dados (`assets/labirintos.json`)**
"No nosso projeto, os labirintos não ficam programados dentro das telas. Eles são guardados como dados nesse arquivo JSON, em formato de grafo: cada nó tem uma posição (x, y) e cada aresta é um caminho que pode ter uma porta com seta. Eu criei o labirinto `n1-05` (*Caminho da porta*) direto aqui para mostrar que basta adicionar um bloco no JSON para a fase nova aparecer sozinha no menu, sem mexer em nenhuma tela."

**2. Leitura e persistência offline (`data/`)**
"O pacote `data/` lê esse JSON, confere se os caminhos são válidos e entrega os mapas prontos para o jogo. Já o progresso do jogador — quais labirintos foram concluídos — fica salvo localmente no aparelho usando o banco Room, funcionando totalmente sem internet e sem login, com opção de zerar no menu."

## Alterações ao vivo (caso o professor peça na hora)

### Opção 1: alterar o texto ou a dica do labirinto `n1-05`
1. Abra `app/src/main/assets/labirintos.json` e vá até o final do arquivo, no bloco `"id": "n1-05"`.
2. Altere o texto do campo `"nome"` ou `"dica"` e rode o app para mostrar a mudança imediata na tela.

### Opção 2: mudar a condição da porta no `n1-05`
1. No mesmo bloco `"n1-05"`, localize a passagem com `"seta": "CIMA"`.
2. Troque `"CIMA"` por `"DIREITA"` ou `"BAIXO"`. Como a carta começa sem giro, a porta passa a iniciar trancada.

## Perguntas rápidas

- **Como o app funciona sem internet?** Os mapas já vão embutidos na pasta `assets/` do aplicativo e o progresso fica gravado no banco local (Room) do celular.
- **O que impede um labirinto quebrado de ir para o jogo?** Ao carregar o JSON, o validador confere se existem início, saída e caminhos retos, e os testes unitários resolvem cada labirinto para garantir que todos têm solução.
