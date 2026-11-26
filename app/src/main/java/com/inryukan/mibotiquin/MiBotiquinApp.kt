package com.inryukan.mibotiquin

import android.app.Application
import com.google.android.gms.ads.MobileAds
import com.inryukan.mibotiquin.data.backup.BackupManager
import com.inryukan.mibotiquin.data.local.AppDatabase
import com.inryukan.mibotiquin.data.predictor.MedicamentoPredictorRepository
import com.inryukan.mibotiquin.data.preferences.UserPreferencesDataStore
import com.inryukan.mibotiquin.data.repository.BotiquinRepositoryImpl
import com.inryukan.mibotiquin.domain.AlarmScheduler
import com.inryukan.mibotiquin.domain.BoletaAnalyzer
import com.inryukan.mibotiquin.domain.Notificaciones

class MiBotiquinApp : Application() {

    val database by lazy { AppDatabase.get(this) }
    val repository by lazy { BotiquinRepositoryImpl(database) }
    val preferences by lazy { UserPreferencesDataStore(this) }
    val predictor by lazy { MedicamentoPredictorRepository(this) }
    val boletaAnalyzer by lazy { BoletaAnalyzer(this) }
    val alarmScheduler by lazy { AlarmScheduler(this, repository) }
    val backupManager by lazy { BackupManager(this, repository) }

    override fun onCreate() {
        super.onCreate()
        Notificaciones.crearCanales(this)
        MobileAds.initialize(this) {}
    }
}
