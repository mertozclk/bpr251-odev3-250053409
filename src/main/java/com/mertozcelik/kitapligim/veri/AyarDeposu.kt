package com.mertozcelik.kitapligim.veri

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.ayarlarDataStore: DataStore<Preferences> by preferencesDataStore(name = "ayarlar")

class AyarDeposu(private val context: Context) {

    companion object {
        private val SECILI_TUR_ANAHTARI = stringPreferencesKey("secili_tur")
        const val VARSAYILAN_TUR = "Tümü"
    }

    val seciliTur: Flow<String> = context.ayarlarDataStore.data.map { tercihler ->
        tercihler[SECILI_TUR_ANAHTARI] ?: VARSAYILAN_TUR
    }

    suspend fun seciliTurKaydet(tur: String) {
        context.ayarlarDataStore.edit { tercihler ->
            tercihler[SECILI_TUR_ANAHTARI] = tur
        }
    }
}