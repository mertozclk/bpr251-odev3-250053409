package com.mertozcelik.kitapligim.ekranlar

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mertozcelik.kitapligim.KitapViewModel
import com.mertozcelik.kitapligim.veri.KitapKaydi

private val TURLER = listOf("Tümü", "Roman", "Bilim Kurgu", "Tarih", "Bilim", "Kişisel Gelişim", "Diğer")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeEkrani(
    viewModel: KitapViewModel,
    onKitapTiklandi: (Int) -> Unit,
    onEkleTiklandi: () -> Unit,
    onKitapBulTiklandi: () -> Unit
) {
    val kitaplar by viewModel.filtrelenmisKitaplar.collectAsStateWithLifecycle()
    val seciliTur by viewModel.seciliTur.collectAsStateWithLifecycle()

    val toplamOkunan = kitaplar.sumOf { it.okunanSayfa }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kitaplığım") },
                actions = {
                    TextButton(onClick = onKitapBulTiklandi) {
                        Text("Kitap Bul")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onEkleTiklandi) {
                Text("+", style = MaterialTheme.typography.headlineSmall)
            }
        }
    ) { icBosluk ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
                .padding(horizontal = 16.dp)
        ) {
            // Tür filtreleri
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TURLER.forEach { tur ->
                    FilterChip(
                        selected = seciliTur == tur,
                        onClick = { viewModel.turSec(tur) },
                        label = { Text(tur) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Özet satırı
            Text(
                text = "${kitaplar.size} kitap • $toplamOkunan sayfa okundu",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Liste veya boş durum
            if (kitaplar.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Bu türde henüz kitap yok.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(kitaplar, key = { it.id }) { kitap ->
                        KitapKarti(
                            kitap = kitap,
                            onTiklandi = { onKitapTiklandi(kitap.id) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Ödev kimlik satırı
            Text(
                text = "BPR251 Ödev 3 | Mert Özçelik | 250053409",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun KitapKarti(
    kitap: KitapKaydi,
    onTiklandi: () -> Unit
) {
    val ilerleme = if (kitap.sayfaSayisi > 0) {
        kitap.okunanSayfa.toFloat() / kitap.sayfaSayisi.toFloat()
    } else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onTiklandi() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = kitap.ad,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "${kitap.yazar} • ${kitap.tur}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ilerleme },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${kitap.okunanSayfa} / ${kitap.sayfaSayisi} sayfa",
                    style = MaterialTheme.typography.labelMedium
                )
                kitap.puan?.let { puan ->
                    Text(
                        text = "★ $puan / 5",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}