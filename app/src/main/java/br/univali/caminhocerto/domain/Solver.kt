package br.univali.caminhocerto.domain

// Procura o menor caminho até a saída, usando a MESMA função mover() do jogo.
// Serve para duas coisas: provar nos testes que todo labirinto tem solução, e dar as dicas.
//
// Por que usar mover() em vez de reescrever as regras aqui?
// Se o solver tivesse a própria cópia das regras (portas, giros, virar, sequência da saída),
// as duas versões poderiam discordar. Usando mover(), "o solver achou solução" quer dizer
// exatamente "dá para vencer jogando no app". Qualquer mudança na regra vale para os dois.
//
// Por que busca em largura (BFS)?
// Todo movimento custa 1. A busca em largura visita primeiro todos os estados a 1 passo,
// depois todos a 2 passos, e assim por diante. Por isso o primeiro caminho que vence é o
// MENOR possível. Isso importa para as dicas: o "próximo passo" sugerido é de um caminho curto.
// Devolve a lista de botões DA TELA (como o jogador apertaria), ou null se não houver solução.
fun resolver(inicial: EstadoJogo): List<Direcao>? {
    if (inicial.venceu) return emptyList()
    // Tamanho da sequência exigida na saída: só as k últimas rotações podem influenciar a vitória.
    val k = inicial.labirinto.saida.sequencia.size

    // Dois estados com a mesma chave se comportam igual daqui para frente.
    // Por que estes três campos?
    //  - o nó: onde o jogador está;
    //  - giros mod 4: as regras só usam a orientação da carta (girar() já faz mod 4), então
    //    giros = 1 e giros = 5 são a mesma situação;
    //  - as últimas k rotações: é só isso que sequenciaCumprida() olha.
    // "passos" e "anteriores" ficam de fora porque não mudam o que acontece daqui para frente.
    // Como a chave tem um número finito de valores, a busca sempre termina.
    fun chave(e: EstadoJogo) = Triple(e.posicao.no, e.posicao.giros.mod(4), e.posicao.rotacoes.takeLast(k))

    // "visto" evita andar em círculos: um estado que já entrou na fila não entra de novo.
    val visto = mutableSetOf(chave(inicial))
    // Cada item da fila leva o estado e o caminho (botões) usado para chegar nele.
    val fila = ArrayDeque<Pair<EstadoJogo, List<Direcao>>>()
    fila.add(inicial to emptyList())
    while (fila.isNotEmpty()) {
        // removeFirst(): fila "primeiro a entrar, primeiro a sair". É isso que faz ser em largura.
        val (atual, caminho) = fila.removeFirst()
        // A ordem fixa de Direcao.entries deixa o resultado determinístico: a mesma situação
        // sempre gera a mesma solução (e, portanto, a mesma dica).
        for (direcao in Direcao.entries) {
            val novo = mover(atual, direcao)
            // mover() só acrescenta um passo quando o jogador de fato andou. Se o número de passos
            // não mudou, foi bloqueio (porta ou falta de passagem) e não há estado novo para visitar.
            if (novo.passos.size == atual.passos.size) continue   // bloqueado ou sem passagem
            val novoCaminho = caminho + direcao
            // Testar a vitória na hora de gerar (e não ao tirar da fila) é seguro aqui porque todos
            // os movimentos custam 1, e economiza uma volta inteira da busca.
            if (novo.venceu) return novoCaminho
            // add() devolve false se a chave já existia: só enfileira estados realmente novos.
            if (visto.add(chave(novo))) fila.add(novo to novoCaminho)
        }
    }
    // A fila esvaziou sem vencer: a partir deste estado não existe caminho até a saída.
    return null
}
