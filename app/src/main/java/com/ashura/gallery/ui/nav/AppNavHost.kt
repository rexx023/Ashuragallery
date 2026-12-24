package com.ashura.gallery.ui.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ashura.gallery.AshuraGalleryApp
import com.ashura.gallery.ui.about.AboutScreen
import com.ashura.gallery.ui.albums.AlbumsDetail
import com.ashura.gallery.ui.albums.AlbumsScreen
import com.ashura.gallery.ui.fav.FavoritesScreen
import com.ashura.gallery.ui.gallery.GalleryScreen
import com.ashura.gallery.ui.gallery.GalleryViewModel
import com.ashura.gallery.ui.viewer.ViewerScreen
import com.ashura.gallery.ui.viewer.ViewerViewModel

@Composable
fun AppNavHost() {
    val nav = rememberNavController()
    val app = LocalContext.current.applicationContext as AshuraGalleryApp

    NavHost(navController = nav, startDestination = "gallery") {
        composable("gallery") {
            val vm: GalleryViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return GalleryViewModel(app) as T
                }
            })
            GalleryScreen(
                vm = vm,
                onOpen = { id -> nav.navigate("viewer/$id/0") },
                onAlbums = { nav.navigate("albums") },
                onFavorites = { nav.navigate("favorites") },
                onAbout = { nav.navigate("about") }
            )
        }
        composable("albums") {
            AlbumsScreen(
                repo = app.repository,
                onBack = { nav.popBackStack() },
                onOpen = { bucketId -> nav.navigate("album/$bucketId") }
            )
        }
        composable(
            route = "album/{bucketId}",
            arguments = listOf(navArgument("bucketId") { type = NavType.LongType })
        ) { backStack ->
            val bucketId = backStack.arguments?.getLong("bucketId") ?: 0L
            AlbumsDetail(
                app = app,
                bucketId = bucketId,
                onBack = { nav.popBackStack() },
                onOpen = { id -> nav.navigate("viewer/$id/$bucketId") }
            )
        }
        composable("favorites") {
            FavoritesScreen(
                app = app,
                onBack = { nav.popBackStack() },
                onOpen = { id -> nav.navigate("viewer/$id/0") }
            )
        }
        composable(
            route = "viewer/{id}/{bucket}",
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("bucket") { type = NavType.LongType }
            )
        ) {
            val vm: ViewerViewModel = viewModel(factory = object : ViewModelProvider.Factory {
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras
                ): T {
                    @Suppress("UNCHECKED_CAST")
                    return ViewerViewModel(app, extras.createSavedStateHandle()) as T
                }
            })
            val startId = it.arguments?.getLong("id") ?: 0L
            ViewerScreen(vm = vm, startId = startId, onBack = { nav.popBackStack() })
        }
        composable("about") {
            AboutScreen(onBack = { nav.popBackStack() })
        }
    }
}
