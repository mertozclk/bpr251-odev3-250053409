package com.mertozcelik.kitapligim.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mertozcelik.kitapligim.KitapViewModel
import com.mertozcelik.kitapligim.ag.AramaDurumu
import com.mertozcelik.kitapligim.ag.KitapSonucu

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitapBulEkrani(
    viewModel: KitapViewModel,
    onGeri: () -> Unit
) {
    val aramaDurumu by viewModel.aramaDurumu.collectAsStateWithLifecycle()
    val tumKitaplar by viewModel.tumKitaplar.collectAsStateWithLifecycle()
    val kayitliAnahtarlar = remember(tumKitaplar) {
        tumKitaplar.mapNotNull { it.openLibraryAnahtari }.toSet()
    }

    var sorgu by remember { mutableStateOf("") }
    var secilenSonuc by remember { mutableStateOf<KitapSonucu?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kitap Bul") },
                navigationIcon = {
                    TextButton(onClick = onGeri) { Text("Geri") }
                }
            )
        }
    ) { icBosluk ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = sorgu,
                    onValueChange = { sorgu = it },
                    label = { Text("Kitap veya yazar ara") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { viewModel.kitapAra(sorgu) },
                    enabled = sorgu.trim().length >= 2
                ) {
                    Text("Ara")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (val durum = aramaDurumu) {
                is AramaDurumu.Bekliyor -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Aramak için en az 2 karakter yazıp Ara'ya basın.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                is AramaDurumu.Yukleniyor -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is AramaDurumu.Hata -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = durum.mesaj,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(onClick = { viewModel.tekrarDene() }) {
                                Text("Tekrar dene")
                            }
                        }
                    }
                }

                is AramaDurumu.Basarili -> {
                    if (durum.sonuclar.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Sonuç bulunamadı")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(durum.sonuclar, key = { it.key }) { sonuc ->
                                val kitapliktaVar = sonuc.key in kayitliAnahtarlar
                                SonucKarti(
                                    sonuc = sonuc,
                                    kitapliktaVar = kitapliktaVar,
                                    onEkleTiklandi = { secilenSonuc = sonuc }
                                )
                            }
                        }
                    }
                }
            }
        }

        secilenSonuc?.let { sonuc ->
            SayfaSayisiDialog(
                kitapAdi = sonuc.title,
                onVazgec = { secilenSonuc = null },
                onKaydet = { sayfaSayisi ->
                    viewModel.openLibrarydenEkle(sonuc, sayfaSayisi)
                    secilenSonuc = null
                }
            )
        }
    }
}

@Composable
private fun SonucKarti(
    sonuc: KitapSonucu,
    kitapliktaVar: Boolean,
    onEkleTiklandi: () -> Unit
) {
    val yazarMetni = if (sonuc.yazarlar.isNullOrEmpty()) {
        "Yazar bilinmiyor"
    } else {
        sonuc.yazarlar.joinToString(", ")
    }
    val yilMetni = sonuc.ilkYayinYili?.toString() ?: "Yıl bilinmiyor"

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = sonuc.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = yazarMetni,
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = yilMetni,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (kitapliktaVar) {
                Text(
                    text = "Kitaplığında",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Button(onClick = onEkleTiklandi) {
                    Text("Kitaplığa ekle")
                }
            }
        }
    }
}

@Composable
private fun SayfaSayisiDialog(
    kitapAdi: String,
    onVazgec: () -> Unit,
    onKaydet: (Int) -> Unit
) {
    var sayfaGirdisi by remember { mutableStateOf("") }
    var denendi by remember { mutableStateOf(false) }

    val sayfa = sayfaGirdisi.toIntOrNull()
    val hatali = sayfa == null || sayfa !in 1..5000

    AlertDialog(
        onDismissRequest = onVazgec,
        title = { Text("Kitaplığa Ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = kitapAdi, style = MaterialTheme.typography.bodyMedium)
                OutlinedTextField(
                    value = sayfaGirdisi,
                    onValueChange = { sayfaGirdisi = it.filter { c -> c.isDigit() } },
                    label = { Text("Sayfa Sayısı (1-5000)") },
                    isError = denendi && hatali,
                    supportingText = {
                        if (denendi && hatali) {
                            Text("1 ile 5000 arasında bir sayı girin")
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    denendi = true
                    if (!hatali && sayfa != null) {
                        onKaydet(sayfa)
                    }
                }
            ) {
                Text("Ekle")
            }
        },
        dismissButton = {
            TextButton(onClick = onVazgec) {
                Text("Vazgeç")
            }
        }
    )
}