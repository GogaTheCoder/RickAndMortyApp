package com.rickandmortyapp.presentation


import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*             // Column, Row, Box, Spacer, padding, etc.
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material3.*
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton

import androidx.compose.runtime.*                     // Composable, remember, mutableStateOf, getValue, setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import coil.compose.SubcomposeAsyncImage
import coil.compose.SubcomposeAsyncImageContent
import com.rickandmortyapp.data.local.entity.CharacterEntity


@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun CharactersScreen(
    onOpenDetails: (Int) -> Unit,
    viewModel: CharactersViewModel = hiltViewModel()
) {
    val items = viewModel.characters.collectAsLazyPagingItems()
    val isRefreshing = items.loadState.refresh is LoadState.Loading
    val pullState = rememberPullRefreshState(
        refreshing = isRefreshing,
        onRefresh = { items.refresh() }
    )
    val nameText = remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text("Rick & Morty") })
                OutlinedTextField(
                    value = nameText.value,
                    onValueChange = { q ->
                        nameText.value = q
                        viewModel.updateName(q)
                    },
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    placeholder = { Text("Поиск по имени…") },
                    singleLine = true
                )
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { viewModel.updateStatus("Alive") }) { Text("Alive") }
                    TextButton(onClick = { viewModel.updateStatus("Dead") }) { Text("Dead") }
                    TextButton(onClick = { viewModel.updateStatus(null) }) { Text("All") }
                }

                // ---- Species dropdown ----
                val speciesOptions = listOf("All", "Human", "Alien", "Robot", "Humanoid", "Mytholog")
                var speciesExpanded by remember { mutableStateOf(false) }
                var speciesSelected by remember { mutableStateOf("All") }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    // Кнопка-«якорь»
                    OutlinedButton(
                        onClick = { speciesExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Species: $speciesSelected")
                    }

                    DropdownMenu(
                        expanded = speciesExpanded,
                        onDismissRequest = { speciesExpanded = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        speciesOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    speciesSelected = option
                                    speciesExpanded = false
                                    viewModel.updateSpecies(if (option == "All") null else option)
                                }
                            )
                        }
                    }
                }

                Divider(Modifier.padding(top = 4.dp))


            }
        }
    ) { padding ->

        val refreshState = items.loadState.refresh
        if (refreshState is LoadState.Error && items.itemCount == 0) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text("Не удалось загрузить список")
                Spacer(Modifier.height(8.dp))
                Button(onClick = { items.retry() }) {
                    Text("Повторить")
                }
            }
            return@Scaffold  // ⬅️ выходим из контента, Box/список не рисуем
        }

        Box(
            Modifier.padding(padding).fillMaxSize().pullRefresh(pullState)
        ) {
            LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize()) {
                items(
                    count = items.itemCount,
                    key = { index -> items[index]?.id ?: index }
                ) { index ->
                    items[index]?.let { character ->
                        CharacterCard(character) { onOpenDetails(character.id) }  // ✅ переход
                    }
                }
                item {
                    when (items.loadState.append) {
                        is LoadState.Loading -> CircularProgressIndicator(Modifier.padding(16.dp))
                        is LoadState.Error   -> TextButton(onClick = { items.retry() }) { Text("Повторить") }
                        else -> {}
                    }
                }
            }

            PullRefreshIndicator(
                refreshing = isRefreshing,
                state = pullState,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 8.dp)
            )

            if (!isRefreshing && items.itemCount == 0) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Ничего не найдено")
                }
            }
        }
    }
}

@Composable
fun CharacterCard(
    character: CharacterEntity,
    onClick: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onClick(character.id) },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Column(Modifier.padding(8.dp)) {

            SubcomposeAsyncImage(
                model = character.image,
                contentDescription = character.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                when (painter.state) {
                    is coil.compose.AsyncImagePainter.State.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                    is coil.compose.AsyncImagePainter.State.Error -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.BrokenImage, contentDescription = "no image")
                        }
                    }
                    else -> SubcomposeAsyncImageContent()
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(character.name, style = MaterialTheme.typography.titleMedium)
            Text("${character.species ?: ""} ${character.status ?: ""}")
        }
    }
}

