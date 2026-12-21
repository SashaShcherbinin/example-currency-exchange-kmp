package feature.home.presentation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import base.compose.navigation.LocalNavigator
import base.compose.view.ErrorView
import base.compose.view.LoadingView
import feature.home.domain.entity.ExchangeRates
import feature.home.domain.entity.Rate
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel = koinViewModel()) {
    val state by viewModel.state.collectAsState()
    Scaffold(
        topBar = {
            val navigator = LocalNavigator.current
            TopAppBar(
                title = { Text("Exchange rates") },
                navigationIcon = {
                    TextButton(onClick = { navigator.popBackStack() }) { Text("Back") }
                },
            )
        },
    ) { padding ->
        val modifier = Modifier.padding(padding)
        when (val current = state) {
            HomeState.Loading -> LoadingView(modifier)
            is HomeState.Error -> ErrorView(
                message = current.message,
                retryButtonName = "Retry",
                onRetryClicked = { viewModel.process(HomeIntent.Load) },
                modifier = modifier,
            )

            is HomeState.Content -> RatesList(current.exchangeRates, modifier)
        }
    }
}

@Composable
private fun RatesList(exchangeRates: ExchangeRates, modifier: Modifier) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            Text(
                text = "1 ${exchangeRates.base} on ${exchangeRates.date}",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(16.dp),
            )
        }
        items(exchangeRates.rates, key = { it.currency }) { rate ->
            RateRow(rate)
            HorizontalDivider()
        }
    }
}

@Composable
private fun RateRow(rate: Rate) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = rate.currency,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = rate.value.toString(),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
}
