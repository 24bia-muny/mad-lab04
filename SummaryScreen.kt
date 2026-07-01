package tz.ac.suza.cupcutcake.ui.Screen



import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import tz.ac.suza.cupcutcake.data.OrderUiState

@Composable
fun SummaryScreen(
    orderState: OrderUiState,
    onSendButtonClicked: (String, String) -> Unit,
    onCancelButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val summaryText = "Quantity: ${orderState.quantity}\n" +
            "Flavor: ${orderState.flavor}\n" +
            "Pickup Date: ${orderState.date}\n" +
            "Total Price: $${orderState.price}"

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("ORDER SUMMARY", style = MaterialTheme.typography.titleMedium)
        Text("Quantity: ${orderState.quantity}")
        Text("Flavor: ${orderState.flavor}")
        Text("Pickup Date: ${orderState.date}")
        Text("Total Pay: $${orderState.price}", style = MaterialTheme.typography.titleLarge)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { onSendButtonClicked("New Cupcake Order", summaryText) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Send Order")
        }
        OutlinedButton(onClick = onCancelButtonClicked, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel Order")
        }
    }
}
