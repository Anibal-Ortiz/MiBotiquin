package com.inryukan.mibotiquin.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.inryukan.mibotiquin.data.local.dao.CodigoMedicamentoDao
import com.inryukan.mibotiquin.data.local.dao.MedicamentoDao
import com.inryukan.mibotiquin.data.local.dao.RecetaDao
import com.inryukan.mibotiquin.data.local.dao.RecetaMedicamentoDao
import com.inryukan.mibotiquin.data.local.dao.RetiroBoletaDao
import com.inryukan.mibotiquin.data.local.entity.CodigoMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.MedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaEntity
import com.inryukan.mibotiquin.data.local.entity.RecetaMedicamentoEntity
import com.inryukan.mibotiquin.data.local.entity.RetiroBoletaEntity

@Database(
    entities = [
        MedicamentoEntity::class,
        RetiroBoletaEntity::class,
        CodigoMedicamentoEntity::class,
        RecetaEntity::class,
        RecetaMedicamentoEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicamentoDao(): MedicamentoDao
    abstract fun retiroDao(): RetiroBoletaDao
    abstract fun codigoMedicamentoDao(): CodigoMedicamentoDao
    abstract fun recetaDao(): RecetaDao
    abstract fun recetaMedicamentoDao(): RecetaMedicamentoDao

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

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE `medicamentos_new` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombreComercial` TEXT NOT NULL, " +
                        "`dosisPresentacion` TEXT NOT NULL, " +
                        "`cicloDias` INTEGER NOT NULL, " +
                        "`diaCorteSeguro` INTEGER, " +
                        "`activo` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "INSERT INTO `medicamentos_new` " +
                        "(`id`, `nombreComercial`, `dosisPresentacion`, `cicloDias`, `diaCorteSeguro`, `activo`) " +
                        "SELECT `id`, `nombreComercial`, `dosisPresentacion`, `cicloDias`, `diaCorteSeguro`, `activo` " +
                        "FROM `medicamentos`"
                )
                db.execSQL(
                    "CREATE TABLE `retiros_boleta_new` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`fechaRetiroMillis` INTEGER NOT NULL, " +
                        "`proximoRetiroMillis` INTEGER NOT NULL, " +
                        "`farmaciaNombre` TEXT, " +
                        "`codigoBarrasValor` TEXT, " +
                        "`codigoBarrasFormato` INTEGER, " +
                        "`rutaImagenBoleta` TEXT)"
                )
                db.execSQL(
                    "INSERT INTO `retiros_boleta_new` " +
                        "(`id`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta`) " +
                        "SELECT `id`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta` " +
                        "FROM `retiros_boleta`"
                )
                db.execSQL(
                    "CREATE TABLE `codigos_medicamento_new` (" +
                        "`codigoBarrasValor` TEXT NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`formatoOrdinal` INTEGER, " +
                        "PRIMARY KEY(`codigoBarrasValor`))"
                )
                db.execSQL(
                    "INSERT INTO `codigos_medicamento_new` " +
                        "(`codigoBarrasValor`, `medicamentoId`, `formatoOrdinal`) " +
                        "SELECT `codigoBarrasValor`, `medicamentoId`, `formatoOrdinal` " +
                        "FROM `codigos_medicamento`"
                )
                db.execSQL("DROP TABLE `retiros_boleta`")
                db.execSQL("DROP TABLE `codigos_medicamento`")
                db.execSQL("DROP TABLE `medicamentos`")
                db.execSQL("ALTER TABLE `medicamentos_new` RENAME TO `medicamentos`")
                db.execSQL(
                    "CREATE TABLE `retiros_boleta` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`fechaRetiroMillis` INTEGER NOT NULL, " +
                        "`proximoRetiroMillis` INTEGER NOT NULL, " +
                        "`farmaciaNombre` TEXT, " +
                        "`codigoBarrasValor` TEXT, " +
                        "`codigoBarrasFormato` INTEGER, " +
                        "`rutaImagenBoleta` TEXT, " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "INSERT INTO `retiros_boleta` " +
                        "(`id`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta`) " +
                        "SELECT `id`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta` " +
                        "FROM `retiros_boleta_new`"
                )
                db.execSQL("DROP TABLE `retiros_boleta_new`")
                db.execSQL(
                    "CREATE TABLE `codigos_medicamento` (" +
                        "`codigoBarrasValor` TEXT NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`formatoOrdinal` INTEGER, " +
                        "PRIMARY KEY(`codigoBarrasValor`), " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "INSERT INTO `codigos_medicamento` " +
                        "(`codigoBarrasValor`, `medicamentoId`, `formatoOrdinal`) " +
                        "SELECT `codigoBarrasValor`, `medicamentoId`, `formatoOrdinal` " +
                        "FROM `codigos_medicamento_new`"
                )
                db.execSQL("DROP TABLE `codigos_medicamento_new`")
                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_medicamentoId` " +
                        "ON `retiros_boleta` (`medicamentoId`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_fechaRetiroMillis` " +
                        "ON `retiros_boleta` (`fechaRetiroMillis`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_codigos_medicamento_medicamentoId` " +
                        "ON `codigos_medicamento` (`medicamentoId`)"
                )
            }
        }

        /**
         * Introduces recetas. Existing retiros are deleted on purpose, per product decision.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE `recetas` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`fechaEmisionMillis` INTEGER NOT NULL, " +
                        "`notas` TEXT, " +
                        "`activa` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE TABLE `receta_medicamento` (" +
                        "`recetaId` INTEGER NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`recetaId`, `medicamentoId`), " +
                        "FOREIGN KEY(`recetaId`) REFERENCES `recetas`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX `index_receta_medicamento_medicamentoId` " +
                        "ON `receta_medicamento` (`medicamentoId`)"
                )
                db.execSQL("DROP TABLE `retiros_boleta`")
                db.execSQL(
                    "CREATE TABLE `retiros_boleta` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`recetaId` INTEGER NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`fechaRetiroMillis` INTEGER NOT NULL, " +
                        "`proximoRetiroMillis` INTEGER NOT NULL, " +
                        "`farmaciaNombre` TEXT, " +
                        "`codigoBarrasValor` TEXT, " +
                        "`codigoBarrasFormato` INTEGER, " +
                        "`rutaImagenBoleta` TEXT, " +
                        "FOREIGN KEY(`recetaId`) REFERENCES `recetas`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_recetaId` " +
                        "ON `retiros_boleta` (`recetaId`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_medicamentoId` " +
                        "ON `retiros_boleta` (`medicamentoId`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_fechaRetiroMillis` " +
                        "ON `retiros_boleta` (`fechaRetiroMillis`)"
                )
            }
        }

        /** Removes diaCorteSeguro and adds coverage fields (boxes / daily units). */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE `medicamentos_new` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`nombreComercial` TEXT NOT NULL, " +
                        "`dosisPresentacion` TEXT NOT NULL, " +
                        "`cicloDias` INTEGER NOT NULL, " +
                        "`activo` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "INSERT INTO `medicamentos_new` " +
                        "(`id`, `nombreComercial`, `dosisPresentacion`, `cicloDias`, `activo`) " +
                        "SELECT `id`, `nombreComercial`, `dosisPresentacion`, `cicloDias`, `activo` " +
                        "FROM `medicamentos`"
                )

                db.execSQL(
                    "CREATE TABLE `retiros_boleta_temp` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`recetaId` INTEGER NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`fechaRetiroMillis` INTEGER NOT NULL, " +
                        "`proximoRetiroMillis` INTEGER NOT NULL, " +
                        "`farmaciaNombre` TEXT, " +
                        "`codigoBarrasValor` TEXT, " +
                        "`codigoBarrasFormato` INTEGER, " +
                        "`rutaImagenBoleta` TEXT, " +
                        "`cantidadCajas` INTEGER NOT NULL DEFAULT 1, " +
                        "`comprimidosDiarios` INTEGER NOT NULL DEFAULT 1)"
                )
                db.execSQL(
                    "INSERT INTO `retiros_boleta_temp` " +
                        "(`id`, `recetaId`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta`) " +
                        "SELECT `id`, `recetaId`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta` " +
                        "FROM `retiros_boleta`"
                )
                db.execSQL(
                    "CREATE TABLE `codigos_medicamento_temp` (" +
                        "`codigoBarrasValor` TEXT NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`formatoOrdinal` INTEGER, " +
                        "PRIMARY KEY(`codigoBarrasValor`))"
                )
                db.execSQL(
                    "INSERT INTO `codigos_medicamento_temp` " +
                        "(`codigoBarrasValor`, `medicamentoId`, `formatoOrdinal`) " +
                        "SELECT `codigoBarrasValor`, `medicamentoId`, `formatoOrdinal` " +
                        "FROM `codigos_medicamento`"
                )
                db.execSQL(
                    "CREATE TABLE `receta_medicamento_temp` (" +
                        "`recetaId` INTEGER NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`recetaId`, `medicamentoId`))"
                )
                db.execSQL(
                    "INSERT INTO `receta_medicamento_temp` " +
                        "(`recetaId`, `medicamentoId`, `orden`) " +
                        "SELECT `recetaId`, `medicamentoId`, `orden` FROM `receta_medicamento`"
                )

                db.execSQL("DROP TABLE `retiros_boleta`")
                db.execSQL("DROP TABLE `codigos_medicamento`")
                db.execSQL("DROP TABLE `receta_medicamento`")
                db.execSQL("DROP TABLE `medicamentos`")
                db.execSQL("ALTER TABLE `medicamentos_new` RENAME TO `medicamentos`")

                db.execSQL(
                    "CREATE TABLE `retiros_boleta` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`recetaId` INTEGER NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`fechaRetiroMillis` INTEGER NOT NULL, " +
                        "`proximoRetiroMillis` INTEGER NOT NULL, " +
                        "`farmaciaNombre` TEXT, " +
                        "`codigoBarrasValor` TEXT, " +
                        "`codigoBarrasFormato` INTEGER, " +
                        "`rutaImagenBoleta` TEXT, " +
                        "`cantidadCajas` INTEGER NOT NULL DEFAULT 1, " +
                        "`comprimidosDiarios` INTEGER NOT NULL DEFAULT 1, " +
                        "FOREIGN KEY(`recetaId`) REFERENCES `recetas`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "INSERT INTO `retiros_boleta` " +
                        "(`id`, `recetaId`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta`, " +
                        "`cantidadCajas`, `comprimidosDiarios`) " +
                        "SELECT `id`, `recetaId`, `medicamentoId`, `fechaRetiroMillis`, `proximoRetiroMillis`, " +
                        "`farmaciaNombre`, `codigoBarrasValor`, `codigoBarrasFormato`, `rutaImagenBoleta`, " +
                        "`cantidadCajas`, `comprimidosDiarios` FROM `retiros_boleta_temp`"
                )
                db.execSQL("DROP TABLE `retiros_boleta_temp`")

                db.execSQL(
                    "CREATE TABLE `codigos_medicamento` (" +
                        "`codigoBarrasValor` TEXT NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`formatoOrdinal` INTEGER, " +
                        "PRIMARY KEY(`codigoBarrasValor`), " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "INSERT INTO `codigos_medicamento` " +
                        "(`codigoBarrasValor`, `medicamentoId`, `formatoOrdinal`) " +
                        "SELECT `codigoBarrasValor`, `medicamentoId`, `formatoOrdinal` " +
                        "FROM `codigos_medicamento_temp`"
                )
                db.execSQL("DROP TABLE `codigos_medicamento_temp`")

                db.execSQL(
                    "CREATE TABLE `receta_medicamento` (" +
                        "`recetaId` INTEGER NOT NULL, " +
                        "`medicamentoId` INTEGER NOT NULL, " +
                        "`orden` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`recetaId`, `medicamentoId`), " +
                        "FOREIGN KEY(`recetaId`) REFERENCES `recetas`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE, " +
                        "FOREIGN KEY(`medicamentoId`) REFERENCES `medicamentos`(`id`) " +
                        "ON UPDATE NO ACTION ON DELETE CASCADE)"
                )
                db.execSQL(
                    "INSERT INTO `receta_medicamento` " +
                        "(`recetaId`, `medicamentoId`, `orden`) " +
                        "SELECT `recetaId`, `medicamentoId`, `orden` FROM `receta_medicamento_temp`"
                )
                db.execSQL("DROP TABLE `receta_medicamento_temp`")

                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_recetaId` " +
                        "ON `retiros_boleta` (`recetaId`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_medicamentoId` " +
                        "ON `retiros_boleta` (`medicamentoId`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_retiros_boleta_fechaRetiroMillis` " +
                        "ON `retiros_boleta` (`fechaRetiroMillis`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_codigos_medicamento_medicamentoId` " +
                        "ON `codigos_medicamento` (`medicamentoId`)"
                )
                db.execSQL(
                    "CREATE INDEX `index_receta_medicamento_medicamentoId` " +
                        "ON `receta_medicamento` (`medicamentoId`)"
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
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5).build().also { instance = it }
        }
    }
}
