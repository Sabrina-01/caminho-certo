package br.univali.caminhocerto.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Uma linha por labirinto concluído. O progresso inteiro é só esta tabela.
@Entity(tableName = "concluidos")
data class ProgressoEntity(
    @PrimaryKey val labirintoId: String
)
