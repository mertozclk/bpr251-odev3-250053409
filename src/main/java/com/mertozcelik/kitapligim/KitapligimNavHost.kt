package com.mertozcelik.kitapligim

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mertozcelik.kitapligim.ekranlar.DetayEkrani
import com.mertozcelik.kitapligim.ekranlar.EkleEkrani
import com.mertozcelik.kitapligim.ekranlar.KitapBulEkrani
import com.mertozcelik.kitapligim.ekranlar.ListeEkrani

@Composable
fun KitapligimNavHost(
    viewModel: KitapViewModel = viewModel()
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = ListeRota
    ) {
        composable<ListeRota> {
            ListeEkrani(
                viewModel = viewModel,
                onKitapTiklandi = { kitapId ->
                    navController.navigate(DetayRota(kitapId))
                },
                onEkleTiklandi = {
                    navController.navigate(EkleRota)
                },
                onKitapBulTiklandi = {
                    navController.navigate(KitapBulRota)
                }
            )
        }

        composable<DetayRota> { backStackEntry ->
            val rota = backStackEntry.toRoute<DetayRota>()
            DetayEkrani(
                kitapId = rota.kitapId,
                viewModel = viewModel,
                onGeri = { navController.popBackStack() }
            )
        }

        composable<EkleRota> {
            EkleEkrani(
                viewModel = viewModel,
                onGeri = { navController.popBackStack() }
            )
        }

        composable<KitapBulRota> {
            KitapBulEkrani(
                viewModel = viewModel,
                onGeri = { navController.popBackStack() }
            )
        }
    }
}