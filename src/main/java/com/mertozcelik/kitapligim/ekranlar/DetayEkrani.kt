package com.mertozcelik.kitapligim.ekranlar

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mertozcelik.kitapligim.KitapViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetayEkrani(
    kitapId: Int,
    viewModel: KitapViewModel,
    onGeri: () -> Unit
) {
    val tumKitaplar by viewModel.tumKitaplar.collectAsStateWithLifecycle()
    val kitap = tumKitaplar.find { it.id == kitapId }
    val context = LocalContext.current

    var silOnayGoster by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kitap Detayı") },
                navigationIcon = {
                    TextButton(onClick = onGeri) { Text("Geri") }
                }
            )
        }
    ) { icBosluk ->
        if (kitap == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(icBosluk),
                contentAlignment = Alignment.Center
            ) {
                Text("Kitap bulunamadı", style = MaterialTheme.typography.titleMedium)
            }
            return@Scaffold
        }

        var sayfaGirdisi by remember(kitap.okunanSayfa) {
            mutableStateOf(kitap.okunanSayfa.toString())
        }
        val girilenSayfa = sayfaGirdisi.toIntOrNull()
        val sayfaHatali = girilenSayfa == null || girilenSayfa !in 0..kitap.sayfaSayisi

        val ilerleme = if (kitap.sayfaSayisi > 0) {
            kitap.okunanSayfa.toFloat() / kitap.sayfaSayisi.toFloat()
        } else 0f

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = kitap.ad,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Yazar: ${kitap.yazar}",
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = "Tür: ${kitap.tur}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LinearProgressIndicator(
                progress = { ilerleme },
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "İlerleme: ${kitap.okunanSayfa} / ${kitap.sayfaSayisi} sayfa",
                style = MaterialTheme.typography.labelLarge
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Sayfa güncelleme
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = sayfaGirdisi,
                    onValueChange = { sayfaGirdisi = it.filter { c -> c.isDigit() } },
                    label = { Text("Okunan sayfa (0-${kitap.sayfaSayisi})") },
                    isError = sayfaHatali,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        if (!sayfaHatali && girilenSayfa != null) {
                            viewModel.sayfaGuncelle(kitap, girilenSayfa)
                        }
                    },
                    enabled = !sayfaHatali
                ) {
                    Text("Güncelle")
                }
            }

            // Puan seçimi
            Text("Puan:", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { yildiz ->
                    FilterChip(
                        selected = kitap.puan == yildiz,
                        onClick = {
                            val yeniPuan = if (kitap.puan == yildiz) null else yildiz
                            viewModel.puanGuncelle(kitap, yeniPuan)
                        },
                        label = { Text("★ $yildiz") }
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Paylaş ve Sil düğmeleri
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val metin = "${kitap.ad} (${kitap.yazar}) - ${kitap.okunanSayfa}/${kitap.sayfaSayisi} sayfa okundu."
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, metin)
                        }
                        context.startActivity(Intent.createChooser(intent, "Kitabı Paylaş"))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Paylaş")
                }

                Button(
                    onClick = { silOnayGoster = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Sil")
                }
            }
        }

        if (silOnayGoster) {
            AlertDialog(
                onDismissRequest = { silOnayGoster = false },
                title = { Text("Kitabı Sil") },
                text = { Text("«${kitap.ad}» kitaplığınızdan silinsin mi?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            silOnayGoster = false
                            viewModel.kitapSil(kitap)
                            onGeri()
                        }
                    ) {
                        Text("Sil", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { silOnayGoster = false }) {
                        Text("Vazgeç")
                    }
                }
            )
        }
    }
}