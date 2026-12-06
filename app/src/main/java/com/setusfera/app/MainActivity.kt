package com.setusfera.app

import android.os.Bundle
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.setusfera.app.extraction.DynamicPageWebView
import com.setusfera.app.crawl.CrawlWorkManager
import com.setusfera.app.data.CrawlJobStatus
import com.setusfera.app.data.CrawlQueueEntity
import com.setusfera.app.crawl.CrawlExportFormatter
import com.setusfera.app.data.ExtractionRunEntity
import com.setusfera.app.data.SelectorProfileEntity
import com.setusfera.app.data.SetuSferaDatabase
import com.setusfera.app.extraction.HistoryExportFormatter
import com.setusfera.app.extraction.HtmlExtractor
import com.setusfera.app.extraction.HttpPageFetcher
import com.setusfera.app.extraction.UrlPolicy
import com.setusfera.app.extraction.StructuredHtmlExtractor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.json.JSONTokener
import java.text.DateFormat
import java.util.Date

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
    val context = LocalContext.current
    val database = remember { SetuSferaDatabase.get(context) }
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
            1 -> ExtractionScreen(Modifier.fillMaxSize().padding(padding), database)
            2 -> CrawlScreen(Modifier.fillMaxSize().padding(padding), database)
            3 -> DataScreen(Modifier.fillMaxSize().padding(padding), database)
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
        gridItems(modules) { module ->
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
private fun ExtractionScreen(modifier: Modifier = Modifier, database: SetuSferaDatabase) {
    var url by rememberSaveable { mutableStateOf("") }
    var selector by rememberSaveable { mutableStateOf("title") }
    var structuredMode by rememberSaveable { mutableStateOf(false) }
    var structuredDefinitions by rememberSaveable { mutableStateOf("title | h1\nlinks | article a | text\nurls | article a | attribute | href") }
    var structuredResults by remember { mutableStateOf<Map<String, List<String>>>(emptyMap()) }
    var profileName by rememberSaveable { mutableStateOf("") }
    var extractionMode by rememberSaveable { mutableStateOf("text") }
    var attributeName by rememberSaveable { mutableStateOf("href") }
    var regexPattern by rememberSaveable { mutableStateOf("") }
    var regexReplacement by rememberSaveable { mutableStateOf("") }
    var extracted by remember { mutableStateOf<List<String>>(emptyList()) }
    var pageTitle by remember { mutableStateOf("") }
    var message by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    var renderMode by rememberSaveable { mutableStateOf("static") }
    var renderedUrl by rememberSaveable { mutableStateOf<String?>(null) }
    var dynamicPageReady by remember { mutableStateOf(false) }
    var dynamicWebView by remember { mutableStateOf<WebView?>(null) }
    val profiles by database.selectorProfileDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val exportJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(com.setusfera.app.extraction.ExportFormatter.json(extracted)) } }.onFailure { message = it.message } }
    }
    val exportJsonl = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-ndjson")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(com.setusfera.app.extraction.ExportFormatter.jsonl(extracted)) } }.onFailure { message = it.message } }
    }
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(com.setusfera.app.extraction.ExportFormatter.csv(extracted)) } }.onFailure { message = it.message } }
    }
    val exportXml = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/xml")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(com.setusfera.app.extraction.ExportFormatter.xml(extracted)) } }.onFailure { message = it.message } }
    }

    suspend fun processPageHtml(html: String, sourceUrl: String, statusCode: Int, dynamic: Boolean) {
        require(html.length <= 2 * 1024 * 1024) { context.getString(R.string.dynamic_dom_too_large) }
        val title = withContext(Dispatchers.Default) { HtmlExtractor.pageTitle(html) }
        val structured = if (structuredMode) withContext(Dispatchers.Default) {
            StructuredHtmlExtractor.extractFromDefinitions(html, structuredDefinitions)
        } else emptyMap()
        val values = if (structuredMode) structured.values.flatten() else withContext(Dispatchers.Default) {
            HtmlExtractor.extractValues(html, selector, extractionMode, attributeName, regexPattern, regexReplacement)
        }
        val structuredJson = if (structuredMode) JSONObject().apply {
            structured.forEach { (field, items) -> put(field, JSONArray(items)) }
        }.toString() else null
        val savedSelector = if (structuredMode) structuredDefinitions.trim() else selector.trim()
        withContext(Dispatchers.IO) {
            database.extractionRunDao().insert(
                ExtractionRunEntity(
                    sourceUrl = sourceUrl, pageTitle = title, selector = savedSelector,
                    httpStatus = statusCode, resultsJson = JSONArray(values).toString(),
                    structuredResultsJson = structuredJson,
                    extractionType = if (structuredMode) "structured" else "simple"
                )
            )
        }
        pageTitle = title
        extracted = values
        structuredResults = structured
        message = when {
            dynamic -> context.getString(R.string.dynamic_extract_success, values.size)
            values.isEmpty() -> context.getString(R.string.extract_no_matches)
            else -> context.getString(R.string.extract_success, values.size, statusCode)
        }
    }


    Column(modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(stringResource(R.string.extract_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.extract_workflow_intro), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(value = url, onValueChange = { url = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.extract_url_label)) },
            placeholder = { Text("https://example.com") }, singleLine = true)
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.FilterChip(selected = renderMode == "static",
                onClick = { renderMode = "static"; dynamicWebView = null },
                label = { Text(stringResource(R.string.render_mode_static)) })
            androidx.compose.material3.FilterChip(selected = renderMode == "dynamic",
                onClick = { renderMode = "dynamic" },
                label = { Text(stringResource(R.string.render_mode_dynamic)) })
        }
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.FilterChip(selected = !structuredMode,
                onClick = { structuredMode = false }, label = { Text(stringResource(R.string.extract_single_mode)) })
            androidx.compose.material3.FilterChip(selected = structuredMode,
                onClick = { structuredMode = true }, label = { Text(stringResource(R.string.extract_structured_mode)) })
        }
        if (structuredMode) {
            OutlinedTextField(value = structuredDefinitions, onValueChange = { structuredDefinitions = it },
                modifier = Modifier.fillMaxWidth(), minLines = 5, label = { Text(stringResource(R.string.structured_definitions_label)) },
                supportingText = { Text(stringResource(R.string.structured_definitions_help)) })
        } else {
            OutlinedTextField(value = selector, onValueChange = { selector = it },
                modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.extract_selector_label)) },
                supportingText = { Text(stringResource(R.string.extract_selector_help)) }, singleLine = true)
        }
        Text(stringResource(R.string.extract_mode_label), style = MaterialTheme.typography.labelLarge)
        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            androidx.compose.material3.FilterChip(
                selected = extractionMode == "text",
                onClick = { extractionMode = "text" },
                label = { Text(stringResource(R.string.extract_mode_text)) }
            )
            androidx.compose.material3.FilterChip(
                selected = extractionMode == "attribute",
                onClick = { extractionMode = "attribute" },
                label = { Text(stringResource(R.string.extract_mode_attribute)) }
            )
        }
        if (extractionMode == "attribute") {
            OutlinedTextField(value = attributeName, onValueChange = { attributeName = it },
                modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.extract_attribute_label)) }, singleLine = true)
        }
        OutlinedTextField(value = regexPattern, onValueChange = { regexPattern = it },
            modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.extract_regex_label)) },
            supportingText = { Text(stringResource(R.string.extract_regex_help)) }, singleLine = true)
        if (regexPattern.isNotEmpty()) {
            OutlinedTextField(value = regexReplacement, onValueChange = { regexReplacement = it },
                modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.extract_replacement_label)) }, singleLine = true)
        }
        val extractionInputValid = if (structuredMode) structuredDefinitions.isNotBlank() else selector.isNotBlank()
    if (renderMode == "static") {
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
            structuredResults = emptyMap()
            scope.launch {
                try {
                    val page = withContext(Dispatchers.IO) { HttpPageFetcher().fetch(validated.getOrThrow()) }
                    processPageHtml(page.html, page.finalUrl, page.statusCode, dynamic = false)
                } catch (error: Exception) {
                    message = error.message ?: context.getString(R.string.extract_failed)
                } finally { loading = false }
            }
        }, enabled = !loading && url.isNotBlank() && extractionInputValid, modifier = Modifier.fillMaxWidth()) {
            if (loading) CircularProgressIndicator() else Text(stringResource(R.string.extract_run_button))
        }
    } else {
        Button(onClick = {
            val validated = UrlPolicy.normalizeAndValidate(url)
            if (validated.isFailure) {
                message = validated.exceptionOrNull()?.message ?: "Invalid URL."
                renderedUrl = null
                return@Button
            }
            renderedUrl = validated.getOrThrow()
            dynamicPageReady = false
            dynamicWebView = null
            message = context.getString(R.string.dynamic_render_starting)
            extracted = emptyList()
            structuredResults = emptyMap()
        }, enabled = !loading && url.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.dynamic_render_button))
        }
        renderedUrl?.let { activeUrl ->
            DynamicPageWebView(
                url = activeUrl,
                modifier = Modifier.fillMaxWidth().height(320.dp),
                onWebViewReady = { dynamicWebView = it },
                onPageFinished = {
                    dynamicPageReady = true
                    message = context.getString(R.string.dynamic_page_loaded)
                },
                onPageError = { detail ->
                    dynamicPageReady = false
                    message = context.getString(R.string.dynamic_page_failed, detail)
                }
            )
            Button(onClick = {
                val view = dynamicWebView
                if (view == null) {
                    message = context.getString(R.string.dynamic_page_not_ready)
                    return@Button
                }
                loading = true
                message = null
                view.evaluateJavascript("(function(){return document.documentElement ? document.documentElement.outerHTML : '';})()") { encoded ->
                    scope.launch {
                        try {
                            val html = JSONObject().put("value", JSONTokener(encoded).nextValue()).getString("value")
                            require(html.isNotBlank()) { context.getString(R.string.dynamic_page_empty) }
                            processPageHtml(html, activeUrl, statusCode = 0, dynamic = true)
                        } catch (error: Exception) {
                            message = error.message ?: context.getString(R.string.extract_failed)
                        } finally { loading = false }
                    }
                }
            }, enabled = dynamicPageReady && !loading && extractionInputValid, modifier = Modifier.fillMaxWidth()) {
                if (loading) CircularProgressIndicator() else Text(stringResource(R.string.dynamic_extract_button))
            }
        }
    }

        OutlinedTextField(value = profileName, onValueChange = { profileName = it },
            modifier = Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.profile_name_label)) },
            singleLine = true)
        Button(onClick = {
            scope.launch {
                database.selectorProfileDao().save(
                    SelectorProfileEntity(name = profileName.trim(), selector = selector.trim(),
                        structuredDefinitions = if (structuredMode) structuredDefinitions.trim() else null)
                )
                profileName = ""
                message = context.getString(R.string.profile_saved)
            }
        }, enabled = profileName.isNotBlank() && (if (structuredMode) structuredDefinitions.isNotBlank() else selector.isNotBlank()), modifier = Modifier.fillMaxWidth()) {
            Text(stringResource(R.string.profile_save))
        }
        if (profiles.isNotEmpty()) {
            Text(stringResource(R.string.profile_list_title), style = MaterialTheme.typography.titleMedium)
            profiles.forEach { profile ->
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = {
                        selector = profile.selector
                        structuredMode = profile.structuredDefinitions != null
                        profile.structuredDefinitions?.let { structuredDefinitions = it }
                        profileName = profile.name
                    }, modifier = Modifier.weight(1f)) {
                        Text("${profile.name} — ${profile.selector}")
                    }
                    TextButton(onClick = {
                        scope.launch { database.selectorProfileDao().deleteById(profile.id) }
                    }) { Text(stringResource(R.string.profile_delete)) }
                }
            }
        }
        message?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        if (extracted.isNotEmpty()) {
            Text(stringResource(R.string.export_title), style = MaterialTheme.typography.titleMedium)
            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                TextButton(onClick = { exportJson.launch("setusfera-export.json") }) { Text("JSON") }
                TextButton(onClick = { exportJsonl.launch("setusfera-export.jsonl") }) { Text("JSONL") }
                TextButton(onClick = { exportCsv.launch("setusfera-export.csv") }) { Text("CSV") }
                TextButton(onClick = { exportXml.launch("setusfera-export.xml") }) { Text("XML") }
            }
        }
        if (pageTitle.isNotBlank()) Text(pageTitle, style = MaterialTheme.typography.titleLarge)
        if (structuredResults.isNotEmpty()) {
            Text(stringResource(R.string.structured_results_title), style = MaterialTheme.typography.titleMedium)
            structuredResults.forEach { (field, values) ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(field, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        values.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
                        if (values.isEmpty()) Text(stringResource(R.string.structured_no_values), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        extracted.forEachIndexed { index, value ->
            Card(Modifier.fillMaxWidth()) { Text("${index + 1}. $value", Modifier.padding(14.dp)) }
        }
        Text(stringResource(R.string.extract_local_notice), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}


@Composable
private fun CrawlScreen(modifier: Modifier = Modifier, database: SetuSferaDatabase) {
    var startUrl by rememberSaveable { mutableStateOf("") }
    var maxDepth by rememberSaveable { mutableStateOf("2") }
    var maxPages by rememberSaveable { mutableStateOf("50") }
    var delayMs by rememberSaveable { mutableStateOf("1500") }
    var message by remember { mutableStateOf<String?>(null) }
    var creating by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val jobs by database.crawlJobDao().observeJobs().collectAsState(initial = emptyList())
    var selectedJobId by rememberSaveable { mutableStateOf<String?>(null) }
    val queueItems by database.crawlJobDao().observeQueue(selectedJobId ?: "").collectAsState(initial = emptyList())
    val exportCrawlCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(CrawlExportFormatter.csv(queueItems))
                } ?: error("Unable to open the selected export destination.")
            }.onFailure { message = it.message ?: context.getString(R.string.crawl_export_failed) }
        }
    }
    val exportCrawlJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use {
                    it.write(CrawlExportFormatter.json(queueItems))
                } ?: error("Unable to open the selected export destination.")
            }.onFailure { message = it.message ?: context.getString(R.string.crawl_export_failed) }
        }
    }

    Column(
        modifier.verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(R.string.crawl_title), style = MaterialTheme.typography.headlineMedium)
        Text(stringResource(R.string.crawl_setup_intro), style = MaterialTheme.typography.bodyMedium)
        OutlinedTextField(
            value = startUrl, onValueChange = { startUrl = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.crawl_start_url)) },
            placeholder = { Text("https://example.com") }
        )
        OutlinedTextField(
            value = maxDepth, onValueChange = { maxDepth = it.filter(Char::isDigit).take(2) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.crawl_max_depth)) }
        )
        OutlinedTextField(
            value = maxPages, onValueChange = { maxPages = it.filter(Char::isDigit).take(3) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.crawl_max_pages)) }
        )
        OutlinedTextField(
            value = delayMs, onValueChange = { delayMs = it.filter(Char::isDigit).take(5) },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            label = { Text(stringResource(R.string.crawl_delay)) }
        )
        Button(
            onClick = {
                creating = true
                message = null
                scope.launch {
                    runCatching {
                        CrawlWorkManager.createAndStart(
                            context = context,
                            database = database,
                            startUrl = startUrl,
                            maxDepth = maxDepth.toInt(),
                            maxPages = maxPages.toInt(),
                            requestDelayMs = delayMs.toLong()
                        )
                    }.onSuccess { message = context.getString(R.string.crawl_created) }
                        .onFailure { message = it.message ?: context.getString(R.string.crawl_create_failed) }
                    creating = false
                }
            },
            enabled = !creating && startUrl.isNotBlank() &&
                (maxDepth.toIntOrNull()?.let { it in 0..10 } == true) &&
                (maxPages.toIntOrNull()?.let { it in 1..500 } == true) &&
                (delayMs.toLongOrNull()?.let { it in 500L..30_000L } == true),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (creating) CircularProgressIndicator() else Text(stringResource(R.string.crawl_start))
        }
        Text(stringResource(R.string.crawl_safety_notice), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        message?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
        Text(stringResource(R.string.crawl_jobs_title), style = MaterialTheme.typography.titleLarge)
        if (jobs.isEmpty()) {
            Text(stringResource(R.string.crawl_jobs_empty), style = MaterialTheme.typography.bodyMedium)
        } else {
            jobs.forEach { job ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(job.startUrl, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("${job.status} · ${job.pagesVisited}/${job.maxPages} · ${job.pagesFailed} failed",
                            style = MaterialTheme.typography.bodyMedium)
                        Text("Depth ${job.maxDepth} · delay ${job.requestDelayMs} ms · ${job.allowedHost}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        TextButton(onClick = { selectedJobId = job.jobId }) {
                            Text(if (selectedJobId == job.jobId) stringResource(R.string.crawl_results_selected) else stringResource(R.string.crawl_view_results))
                        }
                        androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (job.status == CrawlJobStatus.QUEUED || job.status == CrawlJobStatus.RUNNING) {
                                TextButton(onClick = {
                                    scope.launch { CrawlWorkManager.pause(context, database, job.jobId) }
                                }) { Text(stringResource(R.string.crawl_pause)) }
                            }
                            if (job.status == CrawlJobStatus.PAUSED || job.status == CrawlJobStatus.FAILED) {
                                TextButton(onClick = {
                                    scope.launch { CrawlWorkManager.resume(context, database, job.jobId) }
                                }) { Text(stringResource(R.string.crawl_resume)) }
                            }
                            if (job.status != CrawlJobStatus.COMPLETED && job.status != CrawlJobStatus.CANCELLED) {
                                TextButton(onClick = {
                                    scope.launch { CrawlWorkManager.cancel(context, database, job.jobId) }
                                }) { Text(stringResource(R.string.crawl_cancel)) }
                            }
                        }
                    }
                }
            }
        }
        selectedJobId?.let { jobId ->
            Text(stringResource(R.string.crawl_results_title), style = MaterialTheme.typography.titleLarge)
            Text(stringResource(R.string.crawl_results_count, queueItems.size), style = MaterialTheme.typography.labelMedium)
            if (queueItems.isNotEmpty()) {
                androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { exportCrawlJson.launch("setusfera-crawl-$jobId.json") }) { Text("JSON") }
                    TextButton(onClick = { exportCrawlCsv.launch("setusfera-crawl-$jobId.csv") }) { Text("CSV") }
                }
                queueItems.forEach { item ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.pageTitle?.takeIf { it.isNotBlank() } ?: item.url,
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(item.url, style = MaterialTheme.typography.bodySmall)
                            Text(stringResource(R.string.crawl_result_meta, item.status, item.depth,
                                item.httpStatus?.toString() ?: "—", item.linksDiscovered),
                                style = MaterialTheme.typography.labelSmall)
                            item.errorMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error) }
                        }
                    }
                }
            } else {
                Text(stringResource(R.string.crawl_results_empty), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun DataScreen(modifier: Modifier = Modifier, database: SetuSferaDatabase) {
    val runs by database.extractionRunDao().observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val exportJson = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(HistoryExportFormatter.json(runs)) } } }
    }
    val exportJsonl = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/x-ndjson")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(HistoryExportFormatter.jsonl(runs)) } } }
    }
    val exportCsv = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(HistoryExportFormatter.csv(runs)) } } }
    }
    val exportXml = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/xml")) { uri ->
        if (uri != null) scope.launch { runCatching { context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(HistoryExportFormatter.xml(runs)) } } }
    }
    Column(modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(stringResource(R.string.data_title), style = MaterialTheme.typography.headlineMedium)
        if (runs.isEmpty()) {
            Text(stringResource(R.string.history_empty), style = MaterialTheme.typography.bodyMedium)
        } else {
            Text(stringResource(R.string.history_saved_count, runs.size), style = MaterialTheme.typography.labelLarge)
            Text(stringResource(R.string.history_export_title), style = MaterialTheme.typography.titleSmall)
            androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = { exportJson.launch("setusfera-history.json") }) { Text("JSON") }
                TextButton(onClick = { exportJsonl.launch("setusfera-history.jsonl") }) { Text("JSONL") }
                TextButton(onClick = { exportCsv.launch("setusfera-history.csv") }) { Text("CSV") }
                TextButton(onClick = { exportXml.launch("setusfera-history.xml") }) { Text("XML") }
            }
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(runs, key = { it.id }) { run ->
                    val values = remember(run.id, run.resultsJson) {
                        runCatching {
                            val array = JSONArray(run.resultsJson)
                            (0 until array.length()).map { array.optString(it) }
                        }.getOrDefault(emptyList())
                    }
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(run.pageTitle.ifBlank { run.sourceUrl }, style = MaterialTheme.typography.titleMedium)
                            Text(run.sourceUrl, style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (run.extractionType == "structured") "Fields: ${run.selector.lines().count { it.isNotBlank() && !it.trim().startsWith("#") }}" else "CSS: ${run.selector}", style = MaterialTheme.typography.labelMedium)
                            run.structuredResultsJson?.let { raw ->
                                runCatching { JSONObject(raw) }.getOrNull()?.let { obj ->
                                    for (key in obj.keys()) {
                                        val array = obj.optJSONArray(key) ?: JSONArray()
                                        Text("$key: " + (0 until array.length()).joinToString(", ") { array.optString(it) }, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                            Text(if (run.httpStatus == 0) stringResource(R.string.history_dynamic_status, values.size)
                                else stringResource(R.string.history_status, run.httpStatus, values.size),
                                style = MaterialTheme.typography.labelSmall)
                            Text(DateFormat.getDateTimeInstance().format(Date(run.createdAt)),
                                style = MaterialTheme.typography.labelSmall)
                            values.take(5).forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
                            if (values.size > 5) Text("+ ${values.size - 5} more", style = MaterialTheme.typography.bodySmall)
                            TextButton(onClick = { scope.launch { database.extractionRunDao().deleteById(run.id) } }) {
                                Text("Delete record")
                            }
                        }
                    }
                }
            }
        }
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
