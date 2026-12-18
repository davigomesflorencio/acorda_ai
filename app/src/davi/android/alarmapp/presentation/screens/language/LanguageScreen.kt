package davi.android.alarmapp.presentation.screens.language

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.wear.compose.foundation.lazy.ScalingLazyColumn
import androidx.wear.compose.foundation.lazy.rememberScalingLazyListState
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.RadioButton
import androidx.wear.compose.material3.ScreenScaffold
import androidx.wear.compose.material3.Text
import davi.android.alarmapp.R
import davi.android.alarmapp.presentation.viewmodel.LanguageViewModel

// Language names stay in their own language, so anyone can find theirs
private val languages = listOf("en" to "English", "es" to "Español", "pt-BR" to "Português (Brasil)")

@Composable
fun LanguageScreen(viewModel: LanguageViewModel) {
    val state = rememberScalingLazyListState()
    val selected by viewModel.language.collectAsState()
    val options = listOf("" to stringResource(R.string.language_system)) + languages

    ScreenScaffold(scrollState = state) { contentPadding ->
        ScalingLazyColumn(
            state = state,
            modifier = Modifier
                .fillMaxSize()
                .selectableGroup(),
            contentPadding = contentPadding,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Text(
                    text = stringResource(R.string.language),
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                )
            }
            options.forEach { (tag, name) ->
                item {
                    RadioButton(
                        selected = selected == tag,
                        onSelect = { viewModel.select(tag) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text(name) }
                    )
                }
            }
        }
    }
}
