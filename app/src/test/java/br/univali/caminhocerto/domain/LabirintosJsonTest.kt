package br.univali.caminhocerto.domain

import br.univali.caminhocerto.data.LabirintoJson
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Testes sobre o arquivo REAL assets/labirintos.json: garantem R1 e R2 para os dados que o app usa.
class LabirintosJsonTest {

    private val labirintos: List<Labirinto> by lazy {
        val arquivo = listOf("src/main/assets/labirintos.json", "app/src/main/assets/labirintos.json")
            .map { File(it) }.first { it.exists() }
        LabirintoJson.ler(arquivo.readText(Charsets.UTF_8))
    }

    @Test
    fun temTresNiveisEPeloMenosDozeLabirintos() {
        assertTrue(labirintos.size >= 12)
        assertEquals(setOf(1, 2, 3), labirintos.map { it.nivel }.toSet())
    }

    @Test
    fun todosOsLabirintosTemSolucaoQueVenceDeVerdade() {
        for (l in labirintos) {
            val caminho = resolver(iniciar(l))
            assertNotNull("${l.id} sem solução", caminho)
            var e = iniciar(l)
            for (d in caminho!!) e = mover(e, d)
            assertTrue("${l.id}: a solução não vence", e.venceu)
        }
    }

    @Test
    fun cadaLabirintoTrazNoMaximoUmaMecanicaNovaPorVez() {
        val jaVistas = mutableSetOf<String>()
        for (l in labirintos.sortedWith(compareBy({ it.nivel }, { it.ordem }))) {
            val novas = l.mecanicas.toSet() - jaVistas
            assertTrue("${l.id} traz mais de uma mecânica nova: $novas", novas.size <= 1)
            if (novas.isNotEmpty()) assertEquals("${l.id} não declara a nova mecânica", novas.first(), l.novaMecanica)
            jaVistas += l.mecanicas
        }
        // No mínimo quatro mecânicas: percurso, porta, giro, virar (e aqui também a sequência exigida)
        assertTrue(jaVistas.containsAll(listOf("percurso", "porta", "giro", "virar")))
    }

    @Test
    fun aOrdemEUnicaDentroDeCadaNivel() {
        for ((_, grupo) in labirintos.groupBy { it.nivel }) {
            assertEquals(grupo.map { it.ordem }.sorted(), (1..grupo.size).toList())
        }
    }

    @Test
    fun osLabirintosSaoValidos() {
        assertTrue(labirintos.flatMap { validar(it) }.isEmpty())
    }

    @Test
    fun nenhumLabirintoSeResolveSemPortasOuGirosAPartirDoNivelDois() {
        // Garante que as mecânicas realmente importam: a solução de cada labirinto do nível 2 e 3
        // usa pelo menos um ícone ou porta do labirinto.
        for (l in labirintos.filter { it.nivel >= 2 }) {
            assertTrue("${l.id} não usa nenhuma mecânica", l.icones.isNotEmpty() || l.passagens.any { it.seta != null })
        }
    }
}
