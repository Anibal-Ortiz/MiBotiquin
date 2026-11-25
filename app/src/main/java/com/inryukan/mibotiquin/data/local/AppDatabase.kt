package com.inryukan.mibotiquin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.inryukan.mibotiquin.data.local.dao.CodigoMedicamentoDao
import com.inryukan.mibotiquin.data.local.dao.MedicamentoDao
import com.inryukan.mibotiquin.data.local.dao.RetiroBoletaDao
import com.inryukan.mibotiquin.data.local.entity.CodigoMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity

@Database(
    entities = [
        MedicamentoEntity::class,
        RetiroBoletaEntity::class,
        CodigoMedicamentoEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicamentoDao(): MedicamentoDao
    abstract fun retiroDao(): RetiroBoletaDao
    abstract fun codigoMedicamentoDao(): CodigoMedicamentoDao

    companion object {

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `codigos_medicamento` (" +
                        "`codigoBarrasValor` TEXT NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`formatoOrdinal` INTEGER, " +
                        "PRIMARY KEY(`codigoBarrasValor`), " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_codigos_medicamento_medicamentoId` " +
                        "ON `codigos_medicamento` (`medicamentoId`)"
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "mibotiquin.db"
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
    }
}
