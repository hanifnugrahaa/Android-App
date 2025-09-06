//SelectAcScreen.kt
package com.hanifnugraha.smartremoteac.ui.screens.selectac
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
import com.hanifnugraha.smartremoteac.viewmodel.SelectAcViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectAcScreen(
    navController: NavController,
    viewModel: SelectAcViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val filteredBrands by viewModel.filteredBrands.collectAsState()

    val onBrandSelected = { brandName: String ->
        navController.navigate("remote_test/$brandName")
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pilih AC") },
                navigationIcon = {

                    IconButton(onClick = { navController.popBackStack() }) { // <-- Ganti dengan ini
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        // Box sbg kontainer utama untuk menumpuk konten dan scroller
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val listState = rememberLazyListState()
            val scope = rememberCoroutineScope()
            val alphabet = listOf("#") + ('A'..'Z').map { it.toString() }

            // Semua konten yang bisa di-scroll
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    placeholder = { Text("Pilih merek") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search Icon"
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = TextFieldDefaults.colors(
                        // Atur warna background
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        // Hilangkan garis tepi agar terlihat bersih
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent
                    )
                )

                // LazyColumn  menampung SEMUA item yang bisa di-scroll
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxWidth()
                        // Beri ruang di kanan agar tidak tertutup scroller
                        .padding(end = 18.dp)
                ) {
                    // Header Merek Populer
                    item {
                        Text(
                            text = "Merek populer",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }
                    // Grid Merek Populer
                    item {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(3),
                            modifier = Modifier.height(240.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.popularBrands) { brandName ->
                                Button(
                                    onClick = { onBrandSelected(brandName) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                ) {
                                    Text(brandName)
                                }
                            }
                        }
                    }

                    // Header Semua Merek
                    item {
                        Text(
                            text = "Semua",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 24.dp, bottom = 8.dp)
                        )
                    }
                    // Daftar Semua Merek
                    itemsIndexed(filteredBrands) { index, brandName ->
                        Text(
                            text = brandName,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onBrandSelected(brandName) }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }

            // Alphabet Scroller
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(horizontal = 4.dp) // Beri sedikit padding horizontal
                    .align(Alignment.BottomEnd), // Menempel di kanan tengah
                verticalArrangement = Arrangement.Bottom, // Pusatkan secara vertikal
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                alphabet.forEach { letter ->
                    Text(
                        text = letter,
                        fontSize = 12.sp,
                        modifier = Modifier
                            .padding(vertical = 1.dp) // Beri sedikit padding vertikal
                            .clickable {
                                scope.launch {
                                    // Cari indeks item pertama yang cocok dengan huruf
                                    val index = if (letter == "#") {
                                        // Cari item pertama yang diawali angka
                                        filteredBrands.indexOfFirst { it.isNotEmpty() && it.first().isDigit() }
                                    } else {
                                        // Cari item pertama yang diawali huruf yang dipilih
                                        filteredBrands.indexOfFirst {
                                            it.startsWith(letter, ignoreCase = true)
                                        }
                                    }

                                    // Jika ditemukan, scroll ke posisi tersebut
                                    // +1 untuk melewati header "Semua"
                                    if (index != -1) {
                                        listState.animateScrollToItem(index + 1)
                                    }

                                }
                            }
                    )
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun SelectAcScreenPreview() {
    SmartRemoteACTheme {
        SelectAcScreen(navController = rememberNavController())
    }
}