package br.univali.caminhocerto.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressaoTest {

    private fun l(nivel: Int, ordem: Int) = Labirinto(
        id = "n$nivel-$ordem", nome = "L$nivel$ordem", nivel = nivel, nivelNome = "N$nivel", ordem = ordem,
        novaMecanica = null, mecanicas = listOf("percurso"), dica = "", inicio = "a", saida = Saida("a"),
        nos = listOf(No("a", 0, 0)), passagens = emptyList(), icones = emptyList()
    )

    private val todos = (1..2).flatMap { n -> (1..4).map { o -> l(n, o) } }

    @Test
    fun primeiroLabirintoDoPrimeiroNivelComecaLiberado() {
        assertTrue(labirintoLiberado(todos.first(), todos, emptySet()))
    }

    @Test
    fun segundoLabirintoSoAbreDepoisDoPrimeiro() {
        val segundo = todos[1]
        assertFalse(labirintoLiberado(segundo, todos, emptySet()))
        assertTrue(labirintoLiberado(segundo, todos, setOf("n1-1")))
    }

    @Test
    fun oNivelSeguinteSoAbreComOMinimoConcluido() {
        val primeiroDoNivel2 = todos.first { it.nivel == 2 }
        assertFalse(labirintoLiberado(primeiroDoNivel2, todos, setOf("n1-1", "n1-2")))
        assertTrue(labirintoLiberado(primeiroDoNivel2, todos, setOf("n1-1", "n1-2", "n1-3")))
    }

    @Test
    fun oMotivoDoBloqueioFicaVisivel() {
        val primeiroDoNivel2 = todos.first { it.nivel == 2 }
        assertEquals("Conclua 3 labirintos do nível 1.", motivoBloqueio(primeiroDoNivel2, todos, emptySet()))
        assertEquals("Conclua o labirinto anterior.", motivoBloqueio(todos[1], todos, emptySet()))
        assertNull(motivoBloqueio(todos[0], todos, emptySet()))
    }
}
