package br.univali.caminhocerto.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// A camada entre o ViewModel e o banco local. O jogo funciona sem conta e sem rede (R7).
class ProgressoRepository(private val dao: ProgressoDao) {

    val concluidos: Flow<Set<String>> = dao.observarConcluidos().map { it.toSet() }

    suspend fun marcarConcluido(labirintoId: String) = dao.marcar(ProgressoEntity(labirintoId))

    suspend fun zerar() = dao.zerar()
}
