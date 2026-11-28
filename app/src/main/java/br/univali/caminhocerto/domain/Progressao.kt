package br.univali.caminhocerto.domain

// Quantos labirintos de um nível é preciso concluir para liberar o nível seguinte.
const val MINIMO_PARA_LIBERAR_NIVEL = 3

fun nivelLiberado(nivel: Int, todos: List<Labirinto>, concluidos: Set<String>): Boolean {
    if (nivel <= 1) return true
    val anteriores = todos.filter { it.nivel == nivel - 1 }
    val feitos = anteriores.count { it.id in concluidos }
    return feitos >= minOf(MINIMO_PARA_LIBERAR_NIVEL, anteriores.size)
}

// Um labirinto abre quando o nível dele está liberado e o labirinto anterior (na ordem) foi concluído.
fun labirintoLiberado(labirinto: Labirinto, todos: List<Labirinto>, concluidos: Set<String>): Boolean {
    if (!nivelLiberado(labirinto.nivel, todos, concluidos)) return false
    if (labirinto.ordem <= 1) return true
    val anterior = todos.firstOrNull { it.nivel == labirinto.nivel && it.ordem == labirinto.ordem - 1 }
    return anterior == null || anterior.id in concluidos
}

// O que mostrar para o jogador quando algo está trancado: a regra precisa ficar visível.
fun motivoBloqueio(labirinto: Labirinto, todos: List<Labirinto>, concluidos: Set<String>): String? {
    if (!nivelLiberado(labirinto.nivel, todos, concluidos)) {
        val total = todos.count { it.nivel == labirinto.nivel - 1 }
        val minimo = minOf(MINIMO_PARA_LIBERAR_NIVEL, total)
        return "Conclua $minimo labirintos do nível ${labirinto.nivel - 1}."
    }
    if (!labirintoLiberado(labirinto, todos, concluidos)) return "Conclua o labirinto anterior."
    return null
}
