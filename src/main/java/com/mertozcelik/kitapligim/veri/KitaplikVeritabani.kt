package com.mertozcelik.kitapligim.veri

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [KitapKaydi::class],
    version = 1,
    exportSchema = false
)
abstract class KitaplikVeritabani : RoomDatabase() {
    abstract fun kitapDao(): KitapDao
}

object VeritabaniSaglayici {
    @Volatile
    private var ornek: KitaplikVeritabani? = null

    fun al(context: Context): KitaplikVeritabani {
        return ornek ?: synchronized(this) {
            ornek ?: Room.databaseBuilder<KitaplikVeritabani>(
                context = context.applicationContext,
                name = "kitapligim.db"
            )
                .setDriver(AndroidSQLiteDriver())
                .build()
                .also { ornek = it }
        }
    }
}