package br.univali.caminhocerto.data

import android.content.Context
import br.univali.caminhocerto.domain.Labirinto

// Lê assets/labirintos.json. Acrescentar um labirinto novo é editar esse arquivo: nada na interface muda.
object LabirintoAssets {
    const val ARQUIVO = "labirintos.json"

    fun carregar(context: Context): List<Labirinto> {
        val texto = context.assets.open(ARQUIVO).bufferedReader(Charsets.UTF_8).use { it.readText() }
        return LabirintoJson.ler(texto)
    }
}
