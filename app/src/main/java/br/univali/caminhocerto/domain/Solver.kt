package br.univali.caminhocerto.domain

// Procura o menor caminho até a saída, usando a MESMA função mover() do jogo.
// Serve para duas coisas: provar nos testes que todo labirinto tem solução, e dar as dicas.
fun resolver(inicial: EstadoJogo): List<Direcao>? {
    if (inicial.venceu) return emptyList()
    val k = inicial.labirinto.saida.sequencia.size

    // Dois estados com a mesma chave se comportam igual daqui para frente.
    fun chave(e: EstadoJogo) = Triple(e.posicao.no, e.posicao.giros.mod(4), e.posicao.rotacoes.takeLast(k))

    val visto = mutableSetOf(chave(inicial))
    val fila = ArrayDeque<Pair<EstadoJogo, List<Direcao>>>()
    fila.add(inicial to emptyList())
    while (fila.isNotEmpty()) {
        val (atual, caminho) = fila.removeFirst()
        for (direcao in Direcao.entries) {
            val novo = mover(atual, direcao)
            if (novo.passos.size == atual.passos.size) continue   // bloqueado ou sem passagem
            val novoCaminho = caminho + direcao
            if (novo.venceu) return novoCaminho
            if (visto.add(chave(novo))) fila.add(novo to novoCaminho)
        }
    }
    return null
}
