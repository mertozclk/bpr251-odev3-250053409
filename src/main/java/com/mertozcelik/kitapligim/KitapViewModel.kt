package com.mertozcelik.kitapligim

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mertozcelik.kitapligim.ag.AgIstemcisi
import com.mertozcelik.kitapligim.ag.AramaDurumu
import com.mertozcelik.kitapligim.ag.KitapSonucu
import com.mertozcelik.kitapligim.veri.AyarDeposu
import com.mertozcelik.kitapligim.veri.KitapKaydi
import com.mertozcelik.kitapligim.veri.VeritabaniSaglayici
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class KitapViewModel(application: Application) : AndroidViewModel(application) {

    private val kitapDao = VeritabaniSaglayici.al(application).kitapDao()
    private val ayarDeposu = AyarDeposu(application)

    val seciliTur: StateFlow<String> = ayarDeposu.seciliTur
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AyarDeposu.VARSAYILAN_TUR
        )

    val tumKitaplar: StateFlow<List<KitapKaydi>> = kitapDao.tumKitaplar()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val filtrelenmisKitaplar: StateFlow<List<KitapKaydi>> = combine(
        kitapDao.tumKitaplar(),
        ayarDeposu.seciliTur
    ) { kitaplar, tur ->
        if (tur == AyarDeposu.VARSAYILAN_TUR) {
            kitaplar
        } else {
            kitaplar.filter { it.tur == tur }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _aramaDurumu = MutableStateFlow<AramaDurumu>(AramaDurumu.Bekliyor)
    val aramaDurumu: StateFlow<AramaDurumu> = _aramaDurumu.asStateFlow()

    private var sonAramaSorgusu: String = ""

    init {
        viewModelScope.launch {
            if (kitapDao.kitapSayisi() == 0) {
                ornekKitaplariEkle()
            }
        }
    }

    private suspend fun ornekKitaplariEkle() {
        val ornekler = listOf(
            KitapKaydi(ad = "Kürk Mantolu Madonna", yazar = "Sabahattin Ali", tur = "Roman", sayfaSayisi = 160, okunanSayfa = 160, puan = 5),
            KitapKaydi(ad = "Suç ve Ceza", yazar = "Fyodor Dostoyevski", tur = "Roman", sayfaSayisi = 687, okunanSayfa = 250, puan = 5),
            KitapKaydi(ad = "1984", yazar = "George Orwell", tur = "Bilim Kurgu", sayfaSayisi = 352, okunanSayfa = 352, puan = 5),
            KitapKaydi(ad = "Dune", yazar = "Frank Herbert", tur = "Bilim Kurgu", sayfaSayisi = 712, okunanSayfa = 120, puan = 4),
            KitapKaydi(ad = "Nutuk", yazar = "Mustafa Kemal Atatürk", tur = "Tarih", sayfaSayisi = 640, okunanSayfa = 300, puan = 5),
            KitapKaydi(ad = "Sapiens", yazar = "Yuval Noah Harari", tur = "Bilim", sayfaSayisi = 412, okunanSayfa = 412, puan = 4),
            KitapKaydi(ad = "Atomik Alışkanlıklar", yazar = "James Clear", tur = "Kişisel Gelişim", sayfaSayisi = 320, okunanSayfa = 80, puan = 4),
            KitapKaydi(ad = "İnce Memed 1", yazar = "Yaşar Kemal", tur = "Roman", sayfaSayisi = 436, okunanSayfa = 0, puan = null)
        )
        ornekler.forEach { kitapDao.ekle(it) }
    }

    fun turSec(tur: String) {
        viewModelScope.launch {
            ayarDeposu.seciliTurKaydet(tur)
        }
    }

    fun kitapEkle(ad: String, yazar: String, tur: String, sayfaSayisi: Int) {
        viewModelScope.launch {
            val yeniKitap = KitapKaydi(
                ad = ad.trim(),
                yazar = yazar.trim(),
                tur = tur,
                sayfaSayisi = sayfaSayisi,
                okunanSayfa = 0,
                puan = null,
                openLibraryAnahtari = null
            )
            kitapDao.ekle(yeniKitap)
        }
    }

    fun openLibrarydenEkle(sonuc: KitapSonucu, sayfaSayisi: Int) {
        viewModelScope.launch {
            val mevcut = kitapDao.anahtaraGoreBul(sonuc.key)
            if (mevcut != null) return@launch

            val yazarMetni = if (sonuc.yazarlar.isNullOrEmpty()) {
                "Yazar bilinmiyor"
            } else {
                sonuc.yazarlar.joinToString(", ")
            }

            val yeniKitap = KitapKaydi(
                ad = sonuc.title,
                yazar = yazarMetni,
                tur = "Diğer",
                sayfaSayisi = sayfaSayisi,
                okunanSayfa = 0,
                puan = null,
                openLibraryAnahtari = sonuc.key
            )
            kitapDao.ekle(yeniKitap)
        }
    }

    fun sayfaGuncelle(kitap: KitapKaydi, yeniOkunanSayfa: Int) {
        viewModelScope.launch {
            val sinirliSayfa = yeniOkunanSayfa.coerceIn(0, kitap.sayfaSayisi)
            kitapDao.guncelle(kitap.copy(okunanSayfa = sinirliSayfa))
        }
    }

    fun puanGuncelle(kitap: KitapKaydi, yeniPuan: Int?) {
        viewModelScope.launch {
            kitapDao.guncelle(kitap.copy(puan = yeniPuan))
        }
    }

    fun kitapSil(kitap: KitapKaydi) {
        viewModelScope.launch {
            kitapDao.sil(kitap)
        }
    }

    fun kitapAra(sorgu: String) {
        val temizSorgu = sorgu.trim()
        if (temizSorgu.length < 2) return

        sonAramaSorgusu = temizSorgu
        _aramaDurumu.value = AramaDurumu.Yukleniyor

        viewModelScope.launch {
            try {
                val yanit = AgIstemcisi.servis.kitapAra(temizSorgu)
                _aramaDurumu.value = AramaDurumu.Basarili(yanit.docs)
            } catch (e: IOException) {
                _aramaDurumu.value = AramaDurumu.Hata("Bağlantı kurulamadı")
            } catch (e: HttpException) {
                _aramaDurumu.value = AramaDurumu.Hata("İstek hatalı (kod ${e.code()})")
            } catch (e: SerializationException) {
                _aramaDurumu.value = AramaDurumu.Hata("Beklenmeyen yanıt")
            } catch (e: Exception) {
                _aramaDurumu.value = AramaDurumu.Hata("Bir hata oluştu: ${e.localizedMessage ?: "Bilinmeyen hata"}")
            }
        }
    }

    fun tekrarDene() {
        if (sonAramaSorgusu.length >= 2) {
            kitapAra(sonAramaSorgusu)
        }
    }
}