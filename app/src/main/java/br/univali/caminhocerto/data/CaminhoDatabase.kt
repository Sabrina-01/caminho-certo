package br.univali.caminhocerto.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [ProgressoEntity::class], version = 1, exportSchema = false)
abstract class CaminhoDatabase : RoomDatabase() {

    abstract fun progressoDao(): ProgressoDao

    companion object {
        @Volatile
        private var INSTANCE: CaminhoDatabase? = null

        fun obter(context: Context): CaminhoDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    CaminhoDatabase::class.java,
                    "caminho_certo.db"
                ).build().also { INSTANCE = it }
            }
    }
}
