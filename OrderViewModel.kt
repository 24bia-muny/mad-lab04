package tz.ac.suza.cupcutcake.viewModel

import androidx.lifecycle.ViewModel
import com.example.cupcakeapp.data.OrderUiState
import kotlinx.flow.MutableStateFlow
import kotlinx.flow.StateFlow
import kotlinx.flow.asStateFlow
import kotlinx.flow.update

class OrderViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(OrderUiState())
    val uiState: StateFlow<OrderUiState> = _uiState.asStateFlow()

    private val PRICE_PER_CUPCAKE = 2.0

    fun setQuantity(quantity: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                quantity = quantity,
                price = quantity * PRICE_PER_CUPCAKE
            )
        }
    }

    fun setFlavor(desiredFlavor: String) {
        _uiState.update { it.copy(flavor = desiredFlavor) }
    }

    fun setDate(pickupDate: String) {
        _uiState.update { it.copy(date = pickupDate) }
    }

    fun resetOrder() {
        _uiState.value = OrderUiState(isDarkTheme = _uiState.value.isDarkTheme)
    }

    fun toggleTheme(isDark: Boolean) {
        _uiState.update { it.copy(isDarkTheme = isDark) }
    }
}
