package com.rickandmortyapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.rickandmortyapp.presentation.CharactersScreen
import com.rickandmortyapp.presentation.CharacterDetailsScreen   // ✅ нужно добавить
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val nav = rememberNavController()
            NavHost(navController = nav, startDestination = "list") {
                composable("list") {
                    CharactersScreen(
                        onOpenDetails = { id -> nav.navigate("details/$id") }
                    )
                }
                composable(
                    route = "details/{id}",
                    arguments = listOf(navArgument("id") { type = NavType.IntType })
                ) {
                    val id = it.arguments!!.getInt("id")
                    CharacterDetailsScreen(
                        characterId = id,
                        onBack = { nav.popBackStack() }
                    )
                }
            }
        }
    }
}

