package com.rickandmortyapp.presentation

import androidx.compose.foundation.layout.*            // Box, Column, padding, fillMaxSize, height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*                   // Scaffold, TopAppBar, Text, Button, Icon, IconButton, CircularProgressIndicator, MaterialTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.runtime.*                     // Composable, LaunchedEffect, collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.hilt.navigation.compose.hiltViewModel
import com.rickandmortyapp.data.local.entity.CharacterEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailsScreen(
    characterId: Int,
    onBack: () -> Unit,
    vm: CharacterDetailsViewModel = hiltViewModel()
) {
    val item by vm.character.collectAsState()

    LaunchedEffect(characterId) { vm.refresh() } // первичная подгрузка

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item?.name ?: "Персонаж") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                },
                actions = {
                    IconButton(onClick = { vm.refresh() }) { Icon(Icons.Default.Refresh, contentDescription = "Refresh") }
                }
            )
        }
    ) { pad ->
        Box(Modifier.padding(pad).fillMaxSize()) {
            when {
                vm.isLoading && item == null -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                vm.error != null && item == null -> Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Не удалось загрузить")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = vm::refresh) { Text("Повторить") }
                }
                item != null -> DetailsContent(item!!)
                else -> Text("Нет данных", Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun DetailsContent(c: CharacterEntity) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp)) {
        AsyncImage(
            model = c.image,
            contentDescription = c.name,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f)
        )
        Spacer(Modifier.height(12.dp))
        Text(c.name, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Status: ${c.status ?: "-"}")
        Text("Species: ${c.species ?: "-"}")
    }
}
