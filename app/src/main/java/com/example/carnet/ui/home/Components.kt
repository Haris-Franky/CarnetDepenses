package com.example.carnet.ui.home

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.carnet.data.TransactionEntity
import com.example.carnet.data.TransactionType
import com.example.carnet.ui.theme.finance
import com.example.carnet.ui.util.animatedAmount
import com.example.carnet.ui.util.formatAriary
import com.example.carnet.ui.util.formatDate
import com.example.carnet.ui.util.formatSigned
import kotlinx.coroutines.launch

/* ───────────── Carte Solde (pleine largeur) ───────────── */

@Composable
fun BalanceCard(balance: Long, modifier: Modifier = Modifier) {
    val finance = MaterialTheme.finance
    val negative = balance < 0

    // Solde négatif : le dégradé s'efface en douceur et le montant passe en rouge.
    val heroAlpha by animateFloatAsState(if (negative) 0f else 1f, tween(400), label = "heroAlpha")
    val contentColor by animateColorAsState(
        if (negative) finance.expense else finance.onHero, tween(400), label = "heroContent"
    )
    val shown = animatedAmount(balance)

    Box(
        modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(finance.expenseContainer)
    ) {
        Box(
            Modifier
                .matchParentSize()
                .alpha(heroAlpha)
                .background(finance.heroBrush)
                .drawBehind {
                    // Deux disques translucides pour donner de la profondeur au dégradé.
                    drawCircle(
                        Color.White.copy(alpha = 0.10f),
                        radius = size.minDimension * 0.9f,
                        center = Offset(size.width, 0f)
                    )
                    drawCircle(
                        Color.White.copy(alpha = 0.06f),
                        radius = size.minDimension * 0.6f,
                        center = Offset(size.width * 0.85f, size.height)
                    )
                }
        )
        Column(Modifier.padding(24.dp)) {
            Text(
                "Solde",
                style = MaterialTheme.typography.labelLarge,
                color = contentColor.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                formatAriary(shown),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor
            )
        }
    }
}

/* ───────────── Cartes Entrées / Dépenses ───────────── */

@Composable
fun StatCard(title: String, amount: Long, isIncome: Boolean, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DirectionBadge(isIncome, size = 32.dp)
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                formatAriary(animatedAmount(amount)),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/** Pastille teintée avec une flèche : ↑ pour une entrée, ↓ pour une dépense. */
@Composable
private fun DirectionBadge(isIncome: Boolean, size: Dp, modifier: Modifier = Modifier) {
    val finance = MaterialTheme.finance
    Box(
        modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(if (isIncome) finance.incomeContainer else finance.expenseContainer)
            .clearAndSetSemantics {},   // le sens est déjà porté par le signe du montant
        contentAlignment = Alignment.Center
    ) {
        Text(
            if (isIncome) "↑" else "↓",
            color = if (isIncome) finance.income else finance.expense,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.45f).sp
        )
    }
}

/* ───────────── Ligne de transaction ───────────── */

@Composable
fun TransactionRow(transaction: TransactionEntity, modifier: Modifier = Modifier) {
    val finance = MaterialTheme.finance
    val isIncome = transaction.type == TransactionType.INCOME

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp
    ) {
        Row(
            Modifier
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .semantics(mergeDescendants = true) {},   // TalkBack lit la ligne d'une traite
            verticalAlignment = Alignment.CenterVertically
        ) {
            DirectionBadge(isIncome, size = 44.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    transaction.label,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    formatDate(transaction.date),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                formatSigned(transaction.amount, isIncome),
                color = if (isIncome) finance.income else finance.expense,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/* ───────────── Liste vide ───────────── */

@Composable
fun EmptyState(modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "Ar",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "Aucune transaction pour l'instant",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Appuyez sur + pour ajouter votre première transaction.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

/* ───────────── Formulaire (bottom sheet) ───────────── */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewTransactionSheet(
    form: FormState,
    onDismiss: () -> Unit,
    onTypeChange: (TransactionType) -> Unit,
    onAmountChange: (String) -> Unit,
    onLabelChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // On laisse la feuille se refermer en glissant avant de vider l'état.
    fun closeThen(action: () -> Unit) {
        scope.launch { sheetState.hide() }.invokeOnCompletion { action() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Nouvelle transaction",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            TypeSelector(selected = form.type, onSelect = onTypeChange)

            OutlinedTextField(
                value = form.amount,
                onValueChange = onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Montant") },
                suffix = { Text("Ar") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            OutlinedTextField(
                value = form.label,
                onValueChange = onLabelChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Libellé") },
                singleLine = true,
                shape = MaterialTheme.shapes.medium
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = { closeThen(onDismiss) }, Modifier.height(52.dp)) {
                    Text("Annuler")
                }
                Button(
                    onClick = { closeThen(onSave) },
                    enabled = form.isValid,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Enregistrer", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/** Sélecteur Entrée / Dépense : le segment actif change de couleur en fondu. */
@Composable
private fun TypeSelector(selected: TransactionType, onSelect: (TransactionType) -> Unit) {
    val finance = MaterialTheme.finance
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(4.dp)
    ) {
        listOf(
            TransactionType.INCOME to "Entrée",
            TransactionType.EXPENSE to "Dépense"
        ).forEach { (type, label) ->
            val isSelected = type == selected
            val background by animateColorAsState(
                if (isSelected) MaterialTheme.colorScheme.surface else Color.Transparent,
                tween(200), label = "segmentBackground"
            )
            val textColor by animateColorAsState(
                when {
                    !isSelected -> MaterialTheme.colorScheme.onSurfaceVariant
                    type == TransactionType.INCOME -> finance.income
                    else -> finance.expense
                },
                tween(200), label = "segmentText"
            )
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(background)
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = { onSelect(type) }
                    )
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(label, color = textColor, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
