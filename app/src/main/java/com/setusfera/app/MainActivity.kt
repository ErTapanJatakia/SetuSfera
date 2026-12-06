package com.setusfera.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.setusfera.app.extraction.HtmlExtractor
import com.setusfera.app.extraction.HttpPageFetcher
import com.setusfera.app.extraction.UrlPolicy
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { SetuSferaApp() } }
    }
}

private data class Destination(val label: Int, val symbol: String, val title: Int, val description: Int)

private val destinations = listOf(
    Destination(R.string.nav_home, "⌂", R.string.home_title, R.string.home_description),
    Destination(R.string.nav_extract, "↗", R.string.extract_title, R.string.extract_description),
    Destination(R.string.nav_crawl, "◎", R.string.crawl_title, R.string.crawl_description),
    Destination(R.string.nav_data, "▤", R.string.data_title, R.string.data_description),
    Destination(R.string.nav_settings, "⚙", R.string.settings_title, R.string.settings_description)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetuSferaApp() {
    var selectedDestination by rememberSaveable { mutableIntStateOf(0) }
    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column {
                    Text(stringResource(R.string.app_name), fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.app_tagline), style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            })
        },
        bottomBar = {
            NavigationBar {
                destinations.forEachIndexed { index, destination ->
                    NavigationBarItem(selected = selectedDestination == index,
                        onClick = { selectedDestination = index },
                        icon = { Text(destination.symbol) },
                        label = { Text(stringResource(destination.label)) })
                }
            }
        }
    ) { padding ->
        val destination = destinations[selectedDestination]
        when (selectedDestination) {
            0 -> HomeScreen(Modifier.fillMaxSize().padding(padding))
            1 -> ExtractionScreen(Modifier.fillMaxSize().padding(padding))
            else -> ModuleScreen(stringResource(destination.title), stringResource(destination.description),
                Modifier.fillMaxSize().padding(padding))
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    val modules = listOf(
        ModuleCard(R.string.extract_title, R.string.extract_description),
        ModuleCard(R.string.crawl_title, R.string.crawl_description),
        ModuleCard(R.string.data_title, R.string.data_description),
        ModuleCard(R.string.settings_title, R.string.settings_description)
    )
    LazyVerticalGrid(columns = GridCells.Adaptive(minSize = 260.dp), modifier = modifier,
        contentPadding = PaddingValues(20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.home_title), style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.home_description), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
        items(modules) { module ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(module.title), style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold)
                    Text(stringResource(module.description), style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.foundation_status_title), style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold)
                    Text(stringResource(R.string.foundation_status_body), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ExtractionScreen(modifier: Modifier = Modifier) {
    var url by rememberSaveable { mutableStateOf("") }
    var selector by rememberSaveable { mutableStateOf("title") }
    var extracted by remember { mutableStateOf<List<String>>(emptyList()) }
    var pageTitle by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.extract_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.extract_workflow_intro), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.extract_url_label)) },
            placeholder = { Text("https://example.com") }, singleLine = true)
        OutlinedTextField(value = selector, onValueChange = { selector = it },
            modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.extract_selector_label)) },
            supportingText = { Text(stringResource(R.string.extract_selector_help)) }, singleLine = true)
        Button(onClick = {
            val validated = UrlPolicy.normalizeAndValidate(url)
            if (validated.isFailure) {
                message = validated.exceptionOrNull()?.message ?: "Invalid URL."
                extracted = emptyList()
                return@Button
            }
            loading = true
            message = null
            extracted = emptyList()
            scope.launch {
                try {
                    val page = withContext(Dispatchers.IO) { HttpPageFetcher().fetch(validated.getOrThrow()) }
                    val values = withContext(Dispatchers.Default) { HtmlExtractor.extractText(page.html, selector) }
                    pageTitle = HtmlExtractor.pageTitle(page.html)
                    extracted = values
                    message = if (values.isEmpty()) context.getString(R.string.extract_no_matches)
                    else context.getString(R.string.extract_success, values.size, page.statusCode)
                } catch (error: Exception) {
                    message = error.message ?: context.getString(R.string.extract_failed)
                } finally { loading = false }
            }
        }, enabled = !loading && url.isNotBlank() && selector.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            if (loading) CircularProgressIndicator() else Text(stringResource(R.string.extract_run_button))
        }
        message?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        if (pageTitle.isNotBlank()) Text(pageTitle, style = MaterialTheme.typography.titleLarge)
        extracted.forEachIndexed { index, value ->
            Card(Modifier.fillMaxWidth()) { Text("${index + 1}. $value", Modifier.padding(14.dp)) }
        }
        Text(stringResource(R.string.extract_local_notice), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private data class ModuleCard(val title: Int, val description: Int)

@Composable
private fun ModuleScreen(title: String, description: String, modifier: Modifier = Modifier) {
    Column(modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        Text(description, style = MaterialTheme.typography.bodyLarge)
        Text(stringResource(R.string.module_implementation_notice), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
