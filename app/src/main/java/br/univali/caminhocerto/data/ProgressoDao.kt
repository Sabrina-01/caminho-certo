package br.univali.caminhocerto.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressoDao {

    @Query("SELECT labirintoId FROM concluidos")
    fun observarConcluidos(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun marcar(progresso: ProgressoEntity)

    // Zerar o progresso (R6): apaga todas as linhas.
    @Query("DELETE FROM concluidos")
    suspend fun zerar()
}
