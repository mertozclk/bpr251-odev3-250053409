package com.mertozcelik.kitapligim.ekranlar

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mertozcelik.kitapligim.KitapViewModel

private val EKLE_TURLERI = listOf("Roman", "Bilim Kurgu", "Tarih", "Bilim", "Kişisel Gelişim", "Diğer")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkleEkrani(
    viewModel: KitapViewModel,
    onGeri: () -> Unit
) {
    var ad by remember { mutableStateOf("") }
    var yazar by remember { mutableStateOf("") }
    var sayfaGirdisi by remember { mutableStateOf("") }
    var seciliTur by remember { mutableStateOf(EKLE_TURLERI.first()) }
    var denendi by remember { mutableStateOf(false) }

    val sayfa = sayfaGirdisi.toIntOrNull()
    val sayfaHatali = sayfa == null || sayfa !in 1..5000
    val adHatali = ad.isBlank()
    val yazarHatali = yazar.isBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Yeni Kitap Ekle") },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = ad,
                onValueChange = { ad = it },
                label = { Text("Kitap Adı") },
                isError = denendi && adHatali,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = yazar,
                onValueChange = { yazar = it },
                label = { Text("Yazar") },
                isError = denendi && yazarHatali,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = sayfaGirdisi,
                onValueChange = { sayfaGirdisi = it.filter { c -> c.isDigit() } },
                label = { Text("Sayfa Sayısı (1-5000)") },
                isError = denendi && sayfaHatali,
                supportingText = {
                    if (denendi && sayfaHatali) {
                        Text("1 ile 5000 arasında bir sayı girin")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Tür Seçin:")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EKLE_TURLERI.forEach { tur ->
                    FilterChip(
                        selected = seciliTur == tur,
                        onClick = { seciliTur = tur },
                        label = { Text(tur) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    denendi = true
                    if (!adHatali && !yazarHatali && !sayfaHatali && sayfa != null) {
                        viewModel.kitapEkle(ad, yazar, seciliTur, sayfa)
                        onGeri()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Kaydet")
            }
        }
    }
}