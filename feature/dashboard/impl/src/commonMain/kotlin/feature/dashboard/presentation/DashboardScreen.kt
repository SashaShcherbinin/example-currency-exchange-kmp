@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package feature.dashboard.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import base.compose.navigation.LocalNavigator
import base.compose.view.ErrorView
import base.compose.view.LoadingView
import feature.home.domain.navigation.NavHome
import kmp.money.formatMoney
import org.koin.compose.viewmodel.koinViewModel

private val SellColor = Color(0xFFD32F2F)
private val ReceiveColor = Color(0xFF388E3C)

@Composable
fun DashboardScreen(viewModel: DashboardViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.event.collect { event ->
            when (event) {
                is DashboardEvent.ShowMessage -> message = event.message
            }
        }
    }

    message?.let { text ->
        AlertDialog(
            onDismissRequest = { message = null },
            confirmButton = { Button(onClick = { message = null }) { Text("OK") } },
            text = { Text(text) },
        )
    }

    Screen(state = state, processor = viewModel::process)
}

@Composable
private fun Screen(
    state: DashboardState,
    processor: (DashboardIntent) -> Unit,
) {
    val navigator = LocalNavigator.current
    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.primary,
                ),
                title = { Text("Currency converter") },
                actions = {
                    TextButton(onClick = { navigator.navigate(NavHome) }) { Text("Rates") }
                },
            )
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val contentState = state.contentState) {
            ContentState.Loading -> LoadingView(modifier)
            is ContentState.Error -> ErrorView(
                message = contentState.message,
                retryButtonName = "Retry",
                onRetryClicked = { processor(DashboardIntent.Retry) },
                modifier = modifier,
            )

            ContentState.Content -> Content(state, processor, modifier)
        }
    }
}

@Composable
private fun Content(
    state: DashboardState,
    processor: (DashboardIntent) -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        SectionTitle("MY BALANCES")
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.accountList.forEach { account ->
                SuggestionChip(
                    onClick = { processor(DashboardIntent.ChangeFromCurrency(account.currency)) },
                    label = { Text(account.amount.formatMoney(account.currency)) },
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("CURRENCY EXCHANGE")

        ExchangeRow(color = SellColor, arrow = "↑", title = "Sell") {
            OutlinedTextField(
                value = state.amountText,
                onValueChange = { processor(DashboardIntent.ChangeAmount(it)) },
                placeholder = { Text("0.00", textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()) },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(textAlign = TextAlign.End),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.widthIn(max = 160.dp),
            )
            CurrencySelector(
                currency = state.fromCurrency.orEmpty(),
                currencyList = state.fromCurrencyList,
                onSelected = { processor(DashboardIntent.ChangeFromCurrency(it)) },
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(modifier = Modifier.weight(1f))
            TextButton(onClick = { processor(DashboardIntent.SwapCurrencies) }) { Text("⇅ Swap") }
        }

        ExchangeRow(color = ReceiveColor, arrow = "↓", title = "Receive") {
            Text(
                text = if (state.toAmount > 0) "+" + state.toAmount.formatMoney() else "0.00",
                style = MaterialTheme.typography.bodyLarge,
                color = if (state.toAmount > 0) ReceiveColor else MaterialTheme.colorScheme.onBackground,
            )
            CurrencySelector(
                currency = state.toCurrency.orEmpty(),
                currencyList = state.toCurrencyList,
                onSelected = { processor(DashboardIntent.ChangeToCurrency(it)) },
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Commission fee: " + state.commission.formatMoney(state.fromCurrency.orEmpty()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "The first 5 conversions are free, then 0.7% is charged. Rates update every 5 seconds.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { processor(DashboardIntent.Exchange) },
            enabled = !state.isExchanging,
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (state.isExchanging) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Submit")
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(bottom = 8.dp),
    )
}

@Composable
private fun ExchangeRow(
    color: Color,
    arrow: String,
    title: String,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = arrow, color = Color.White, style = MaterialTheme.typography.titleMedium)
        }
        Spacer(Modifier.width(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
private fun CurrencySelector(
    currency: String,
    currencyList: List<String>,
    onSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }) {
            Text("$currency ▾")
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            currencyList.forEach { item ->
                DropdownMenuItem(
                    text = { Text(item) },
                    onClick = {
                        expanded = false
                        onSelected(item)
                    },
                )
            }
        }
    }
}
