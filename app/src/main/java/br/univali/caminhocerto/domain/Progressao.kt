package br.univali.caminhocerto.domain

// Regras de progressão: o que está liberado no menu. Ficam aqui, fora da interface, pelo mesmo
// motivo das regras do jogo: são funções puras, fáceis de testar (ProgressaoTest).
// "concluidos" é o conjunto de ids de labirintos já vencidos, que vem do banco (Room).

// Quantos labirintos de um nível é preciso concluir para liberar o nível seguinte.
// Fica numa constante para que a regra, a mensagem de bloqueio e os testes usem o mesmo número.
const val MINIMO_PARA_LIBERAR_NIVEL = 3

// Um nível abre quando o jogador concluiu o mínimo de labirintos do nível anterior.
fun nivelLiberado(nivel: Int, todos: List<Labirinto>, concluidos: Set<String>): Boolean {
    // O primeiro nível está sempre aberto: é por onde o jogo começa.
    if (nivel <= 1) return true
    val anteriores = todos.filter { it.nivel == nivel - 1 }
    val feitos = anteriores.count { it.id in concluidos }
    // Por que minOf? Se o nível anterior tiver menos labirintos que o mínimo (por exemplo, só 2),
    // exigir 3 trancaria o jogo para sempre. Então o mínimo nunca passa do total que existe.
    return feitos >= minOf(MINIMO_PARA_LIBERAR_NIVEL, anteriores.size)
}

// Um labirinto abre quando o nível dele está liberado e o labirinto anterior (na ordem) foi concluído.
fun labirintoLiberado(labirinto: Labirinto, todos: List<Labirinto>, concluidos: Set<String>): Boolean {
    // Primeiro o nível: se o nível está trancado, nenhum labirinto dele abre.
    if (!nivelLiberado(labirinto.nivel, todos, concluidos)) return false
    // O primeiro labirinto de um nível aberto não depende de nenhum outro.
    if (labirinto.ordem <= 1) return true
    val anterior = todos.firstOrNull { it.nivel == labirinto.nivel && it.ordem == labirinto.ordem - 1 }
    // Se não existe labirinto com a ordem anterior (buraco na numeração do JSON), não tranca:
    // melhor liberar do que deixar um labirinto impossível de abrir.
    return anterior == null || anterior.id in concluidos
}

// O que mostrar para o jogador quando algo está trancado: a regra precisa ficar visível.
// Usa as mesmas funções acima, então a mensagem nunca discorda do que de fato está trancado.
// Devolve null quando o labirinto está liberado.
fun motivoBloqueio(labirinto: Labirinto, todos: List<Labirinto>, concluidos: Set<String>): String? {
    // O nível é conferido primeiro porque é o motivo "maior": com o nível trancado, falar do
    // labirinto anterior não ajudaria o jogador.
    if (!nivelLiberado(labirinto.nivel, todos, concluidos)) {
        val total = todos.count { it.nivel == labirinto.nivel - 1 }
        // Mesma conta de nivelLiberado(), para o número da mensagem ser o número que a regra exige.
        val minimo = minOf(MINIMO_PARA_LIBERAR_NIVEL, total)
        return "Conclua $minimo labirintos do nível ${labirinto.nivel - 1}."
    }
    if (!labirintoLiberado(labirinto, todos, concluidos)) return "Conclua o labirinto anterior."
    return null
}
