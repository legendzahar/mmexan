package com.memories.widget.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.memories.widget.ui.crop.CropScreen
import com.memories.widget.ui.editor.EditorScreen
import com.memories.widget.ui.home.HomeScreen
import com.memories.widget.ui.saved.SavedScreen
import com.memories.widget.ui.settings.SettingsScreen
import com.memories.widget.ui.viewer.PhotoViewerScreen

data class OpenRequest(val photoId: Long)

@Composable
fun AppNav(openRequest: MutableState<OpenRequest?>) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onCreate = { navController.navigate("editor/0") },
                onEdit = { navController.navigate("editor/$it") },
                onOpenPhoto = { navController.navigate("viewer/$it") },
                onSettings = { navController.navigate("settings") }
            )
        }
        composable("settings") {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = "editor/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            EditorScreen(
                configId = entry.arguments?.getLong("id") ?: 0L,
                onBack = { navController.popBackStack() },
                onCrop = { widgetId, photoId -> navController.navigate("crop/$widgetId/$photoId") },
                onOpenPhoto = { navController.navigate("viewer/$it") },
                onSaved = { id ->
                    navController.navigate("saved/$id") {
                        popUpTo("home")
                    }
                }
            )
        }
        composable(
            route = "saved/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            SavedScreen(
                configId = id,
                onDone = { navController.popBackStack("home", inclusive = false) },
                onEdit = { navController.navigate("editor/$id") }
            )
        }
        composable(
            route = "crop/{widgetId}/{photoId}",
            arguments = listOf(
                navArgument("widgetId") { type = NavType.LongType },
                navArgument("photoId") { type = NavType.LongType }
            )
        ) { entry ->
            CropScreen(
                widgetId = entry.arguments?.getLong("widgetId") ?: 0L,
                photoId = entry.arguments?.getLong("photoId") ?: 0L,
                onDone = { navController.popBackStack() }
            )
        }
        composable(
            route = "viewer/{photoId}",
            arguments = listOf(navArgument("photoId") { type = NavType.LongType })
        ) { entry ->
            PhotoViewerScreen(
                photoId = entry.arguments?.getLong("photoId") ?: 0L,
                onClose = { navController.popBackStack() }
            )
        }
    }

    LaunchedEffect(openRequest.value) {
        val request = openRequest.value ?: return@LaunchedEffect
        openRequest.value = null
        navController.navigate("viewer/${request.photoId}") { launchSingleTop = true }
    }
}
