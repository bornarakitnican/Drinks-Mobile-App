package com.example.piceapp

import android.annotation.SuppressLint
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.piceapp.data.DrinksRepository
import com.example.piceapp.model.CategoryType
import kotlinx.coroutines.launch


@SuppressLint("UnrememberedMutableState")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onOpenCategory: (CategoryType) -> Unit,
) {
    val items = CategoryType.values().toList()

    var showCategoryDialog by remember { mutableStateOf(false) }
    var showForm by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf<CategoryType?>(null) }

    // form state
    var name by remember { mutableStateOf("") }
    var volume by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    val isValid by derivedStateOf {
        name.isNotBlank() && volume.isNotBlank() && price.toDoubleOrNull() != null
    }

    val repo = DrinksRepository()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "πтко",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCategoryDialog = true },
                containerColor = MaterialTheme.colorScheme.secondary,
                contentColor = MaterialTheme.colorScheme.onSecondary
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Dodaj piće")
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { pad ->

        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Kategorije pića",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(items) { cat ->
                    CategoryCard(
                        category = cat,
                        onClick = { onOpenCategory(cat) }
                    )
                }
            }
        }

        // ---- Dialog: odabir kategorije ----
        if (showCategoryDialog) {
            AlertDialog(
                onDismissRequest = { showCategoryDialog = false },
                title = { Text("Odaberi kategoriju") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        CategoryType.values().forEach { cat ->
                            ElevatedCard(
                                onClick = {
                                    selectedCategory = cat
                                    showCategoryDialog = false
                                    showForm = true
                                },
                                colors = CardDefaults.elevatedCardColors(
                                    containerColor = when (cat) {
                                        CategoryType.SOKOVI -> MaterialTheme.colorScheme.primaryContainer
                                        CategoryType.PIVA -> MaterialTheme.colorScheme.secondaryContainer
                                        CategoryType.VINA -> MaterialTheme.colorScheme.tertiaryContainer
                                        CategoryType.ALKOHOLNA -> MaterialTheme.colorScheme.errorContainer
                                    }
                                ),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Text(
                                    text = cat.title,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = when (cat) {
                                        CategoryType.SOKOVI -> MaterialTheme.colorScheme.onPrimaryContainer
                                        CategoryType.PIVA -> MaterialTheme.colorScheme.onSecondaryContainer
                                        CategoryType.VINA -> MaterialTheme.colorScheme.onTertiaryContainer
                                        CategoryType.ALKOHOLNA -> MaterialTheme.colorScheme.onErrorContainer
                                    }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showCategoryDialog = false }) { Text("Zatvori") }
                }
            )
        }

        // ---- forma za novo piće ----
        if (showForm && selectedCategory != null) {
            AlertDialog(
                onDismissRequest = { showForm = false },
                title = { Text("Novo piće – ${selectedCategory!!.title}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Naziv") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = volume,
                            onValueChange = { volume = it },
                            label = { Text("Volumen (npr. 1 L / 0,5 L)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = price,
                            onValueChange = { price = it },
                            label = { Text("Cijena (€)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions.Default.copy(
                                keyboardType = KeyboardType.Number
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val cat = selectedCategory!!
                            val priceVal = price.toDoubleOrNull() ?: return@TextButton
                            scope.launch {
                                val res = repo.addDrink(cat, name.trim(), volume.trim(), priceVal)
                                val msg = res.fold(
                                    onSuccess = { "Piće dodano u ${cat.title}" },
                                    onFailure = { "Greška: ${it.message ?: "Neuspjelo spremanje"}" }
                                )
                                snackbarHostState.showSnackbar(msg)
                                // reset form
                                name = ""; volume = ""; price = ""
                                showForm = false
                            }
                        },
                        enabled = isValid
                    ) { Text("Spremi") }
                },
                dismissButton = {
                    TextButton(onClick = { showForm = false }) { Text("Odustani") }
                }
            )
        }
    }
}

@Composable
private fun CategoryCard(
    category: CategoryType,
    onClick: () -> Unit
) {
    val bg = when (category) {
        CategoryType.SOKOVI -> MaterialTheme.colorScheme.primaryContainer
        CategoryType.PIVA -> MaterialTheme.colorScheme.secondaryContainer
        CategoryType.VINA -> MaterialTheme.colorScheme.tertiaryContainer
        CategoryType.ALKOHOLNA -> MaterialTheme.colorScheme.errorContainer
    }
    val fg = when (category) {
        CategoryType.SOKOVI -> MaterialTheme.colorScheme.onPrimaryContainer
        CategoryType.PIVA -> MaterialTheme.colorScheme.onSecondaryContainer
        CategoryType.VINA -> MaterialTheme.colorScheme.onTertiaryContainer
        CategoryType.ALKOHOLNA -> MaterialTheme.colorScheme.onErrorContainer
    }

    ElevatedCard(
        onClick = onClick,
        colors = CardDefaults.elevatedCardColors(containerColor = bg),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(category.title, style = MaterialTheme.typography.titleLarge, color = fg)
            Icon(Icons.Filled.ArrowForward, contentDescription = "Otvori", tint = fg)
        }
    }
}
