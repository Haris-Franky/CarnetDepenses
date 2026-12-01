package com.example.carnet.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.carnet.data.TransactionType

@Composable
fun HomeRoute(
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val form by viewModel.form.collectAsStateWithLifecycle()

    HomeScreen(
        state = state,
        form = form,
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
    onSave: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Carnet de dépenses") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter une transaction"
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SummaryCard(
                title = "Solde",
                amount = state.balance,
                tone = if (state.balance < 0) Tone.Expense else Tone.Neutral,
                modifier = Modifier.fillMaxWidth(),
                emphasized = true
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryCard(
                    title = "Entrées",
                    amount = state.totalIncome,
                    tone = Tone.Income,
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Dépenses",
                    amount = state.totalExpense,
                    tone = Tone.Expense,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                text = "Dernières transactions",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (state.transactions.isEmpty()) {
                EmptyState()
            } else {
                LazyColumn {
                    items(state.transactions, key = { it.id }) { transaction ->
                        TransactionRow(transaction)
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (form.visible) {
        NewTransactionDialog(
            form = form,
            onDismiss = onDismiss,
            onTypeChange = onTypeChange,
            onAmountChange = onAmountChange,
            onLabelChange = onLabelChange,
            onSave = onSave
        )
    }
}