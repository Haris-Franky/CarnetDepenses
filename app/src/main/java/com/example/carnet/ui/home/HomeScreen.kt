package com.example.carnet.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.carnet.data.TransactionType
import androidx.compose.material3.TextButton

@Composable
fun HomeRoute(viewModel: HomeViewModel = hiltViewModel(),isDark: Boolean,
              onToggleTheme: () -> Unit,) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        form = form,
        isDark = isDark,
        onToggleTheme = onToggleTheme,
        onAddClick = viewModel::onAddClick,
        onDismiss = viewModel::onDismiss,
        onTypeChange = viewModel::onTypeChange,
        onAmountChange = viewModel::onAmountChange,
        onLabelChange = viewModel::onLabelChange,
        onSave = viewModel::onSave
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    form: FormState,
    onAddClick: () -> Unit,
    onDismiss: () -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onSave: () -> Unit,
    isDark: Boolean,
    onToggleTheme: () -> Unit,
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(

                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Petit logo « Ar », clin d'œil à l'icône de marque du modèle.
                        Box(
                            Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Ar",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text("Carnet de dépenses", fontWeight = FontWeight.Bold)
                    }
                },
                actions = {
                    TextButton(onClick = onToggleTheme) {
                        Text(if (isDark) "Clair" else "Sombre")
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                shape = RoundedCornerShape(20.dp),
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter une transaction")
            }
        }
    ) { padding ->
        // Tout l'écran défile dans une seule liste : les cartes remontent avec les transactions.
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item(key = "balance") {
                BalanceCard(balance = state.balance)
            }
            item(key = "stats") {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatCard("Entrées", state.totalIncome, isIncome = true, modifier = Modifier.weight(1f))
                    StatCard("Dépenses", state.totalExpense, isIncome = false, modifier = Modifier.weight(1f))
                }
            }
            item(key = "title") {
                Text(
                    "Dernières transactions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 14.dp, bottom = 2.dp)
                )
            }
            if (state.transactions.isEmpty()) {
                item(key = "empty") { EmptyState() }
            } else {
                items(state.transactions, key = { it.id }) { transaction ->
                    // Une nouvelle ligne apparaît en fondu, les autres glissent pour lui faire place.
                    // (animateItem() : Compose Foundation 1.7+ ; sinon animateItemPlacement())
                    TransactionRow(transaction, Modifier.animateItem())
                }
            }
        }
    }

    if (form.visible) {
        NewTransactionSheet(form, onDismiss, onTypeChange, onAmountChange, onLabelChange, onSave)
    }
}
