package com.example.carnet.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.carnet.data.TransactionEntity
import com.example.carnet.data.TransactionRepository
import com.example.carnet.data.TransactionType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val balance: Long = 0,
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val transactions: List<TransactionEntity> = emptyList()
)

data class FormState(
    val visible: Boolean = false,
    val type: TransactionType = TransactionType.EXPENSE,
    val amount: String = "",
    val label: String = ""
) {
    val isValid: Boolean
        get() = (amount.toLongOrNull() ?: 0L) > 0L && label.isNotBlank()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val repository: TransactionRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeLatest(),
        repository.observeTotal(TransactionType.INCOME),
        repository.observeTotal(TransactionType.EXPENSE)
    ) { latest, income, expense ->
        HomeUiState(
            balance = income - expense,
            totalIncome = income,
            totalExpense = expense,
            transactions = latest
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    private val _form = MutableStateFlow(FormState())
    val form: StateFlow<FormState> = _form.asStateFlow()

    fun onAddClick() {
        _form.value = FormState(visible = true)
    }

    fun onDismiss() {
        _form.value = FormState()
    }

    fun onTypeChange(type: TransactionType) {
        _form.update { it.copy(type = type) }
    }

    fun onAmountChange(value: String) {
        _form.update { it.copy(amount = value.filter(Char::isDigit).take(12)) }
    }

    fun onLabelChange(value: String) {
        _form.update { it.copy(label = value) }
    }

    fun onSave() {
        val f = _form.value
        if (!f.isValid) return
        viewModelScope.launch {
            repository.add(
                TransactionEntity(
                    type = f.type,
                    amount = f.amount.toLong(),
                    label = f.label.trim(),
                    date = System.currentTimeMillis()
                )
            )
            _form.value = FormState()
        }
    }

}

