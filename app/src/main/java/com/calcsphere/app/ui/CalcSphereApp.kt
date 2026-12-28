package com.calcsphere.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.CurrencyExchange
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Percent
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.calcsphere.app.BuildConfig
import com.calcsphere.app.data.AppPreferences
import com.calcsphere.app.data.ExchangeRateService
import com.calcsphere.app.data.HistoryItem
import com.calcsphere.app.data.ToolId
import com.calcsphere.app.data.UnitCatalog
import com.calcsphere.app.data.UnitCategory
import com.calcsphere.app.logic.CalculatorEngine
import com.calcsphere.app.logic.NumberFormatter
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.math.BigInteger
import java.text.DateFormat
import java.util.Date

private val mainTools = listOf(
    ToolId.CALCULATOR,
    ToolId.CURRENCY,
    ToolId.VAT,
    ToolId.HEX,
    ToolId.UNITS
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalcSphereApp(
    preferences: AppPreferences,
    onThemeChanged: (Boolean) -> Unit,
    onAccentChanged: (Int) -> Unit,
    onKeepScreenOnChanged: (Boolean) -> Unit
) {
    var currentTool by remember { mutableStateOf(preferences.startTool) }
    var showingHistory by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val histories = remember {
        mutableStateMapOf<ToolId, List<HistoryItem>>().apply {
            mainTools.forEach { put(it, preferences.history(it)) }
        }
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun record(tool: ToolId, expression: String, result: String) {
        if (expression.isBlank() || result.isBlank()) return
        val updated = listOf(HistoryItem(System.currentTimeMillis(), tool, expression, result)) +
            histories[tool].orEmpty()
        val limited = updated.take(100)
        histories[tool] = limited
        preferences.saveHistory(tool, limited)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.widthIn(max = 320.dp).fillMaxHeight()) {
                AppDrawer(
                    currentTool = currentTool,
                    onToolSelected = {
                        currentTool = it
                        showingHistory = false
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Text("CalcSphere", fontWeight = FontWeight.ExtraBold)
                        },
                        navigationIcon = {
                            IconButton(onClick = {
                                if (showingHistory) {
                                    showingHistory = false
                                } else {
                                    scope.launch {
                                        if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                    }
                                }
                            }) {
                                Icon(
                                    if (showingHistory) Icons.Outlined.Close else Icons.Outlined.Menu,
                                    contentDescription = if (showingHistory) "Cerrar historial" else "Abrir menú"
                                )
                            }
                        },
                        actions = {
                            if (currentTool in mainTools && !showingHistory) {
                                IconButton(
                                    onClick = { showingHistory = true }
                                ) {
                                    Icon(
                                        Icons.Outlined.History,
                                        contentDescription = "Historial"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (showingHistory && currentTool in mainTools) {
                    HistoryScreen(currentTool, histories[currentTool].orEmpty()) {
                        histories[currentTool] = emptyList()
                        preferences.saveHistory(currentTool, emptyList())
                    }
                } else {
                    when (currentTool) {
                        ToolId.CALCULATOR -> CalculatorScreen(
                            preferences = preferences,
                            onRecord = ::record
                        )
                        ToolId.CURRENCY -> CurrencyScreen(
                            preferences,
                            ::record,
                            onMessage = { scope.launch { snackbar.showSnackbar(it) } }
                        )
                        ToolId.VAT -> VatScreen(preferences, ::record)
                        ToolId.HEX -> HexScreen(::record)
                        ToolId.UNITS -> UnitsScreen(preferences, ::record)
                        ToolId.SETTINGS -> SettingsScreen(
                            preferences,
                            onThemeChanged,
                            onAccentChanged,
                            onKeepScreenOnChanged
                        )
                        ToolId.ABOUT -> AboutScreen()
                    }
                }
            }
        }
    }
}

@Composable
private fun AppDrawer(currentTool: ToolId, onToolSelected: (ToolId) -> Unit) {
    Column(Modifier.padding(horizontal = 12.dp, vertical = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Box(
                Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) { Text("±", color = MaterialTheme.colorScheme.onPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("CalcSphere", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold)
                Text("Calcula todo en un lugar", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        mainTools.forEach { tool ->
            NavigationDrawerItem(
                label = {
                    Column {
                        Text(tool.title, fontWeight = FontWeight.SemiBold)
                        Text(tool.subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                },
                icon = { Icon(toolIcon(tool), contentDescription = null) },
                selected = currentTool == tool,
                onClick = { onToolSelected(tool) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                shape = RoundedCornerShape(18.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        listOf(ToolId.SETTINGS, ToolId.ABOUT).forEach { tool ->
            NavigationDrawerItem(
                label = { Text(tool.title) },
                icon = { Icon(toolIcon(tool), contentDescription = null) },
                selected = currentTool == tool,
                onClick = { onToolSelected(tool) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding),
                shape = RoundedCornerShape(18.dp)
            )
        }
    }
}

private fun toolIcon(tool: ToolId): ImageVector = when (tool) {
    ToolId.CALCULATOR -> Icons.Outlined.Straighten
    ToolId.CURRENCY -> Icons.Outlined.CurrencyExchange
    ToolId.VAT -> Icons.Outlined.Percent
    ToolId.HEX -> Icons.Outlined.Code
    ToolId.UNITS -> Icons.Outlined.SwapHoriz
    ToolId.SETTINGS -> Icons.Outlined.Settings
    ToolId.ABOUT -> Icons.Outlined.Info
}

@Composable
private fun CalculatorScreen(
    preferences: AppPreferences,
    onRecord: (ToolId, String, String) -> Unit
) {
    var expression by remember { mutableStateOf(TextFieldValue("")) }
    var error by remember { mutableStateOf<String?>(null) }
    val preview = remember(expression.text) {
        runCatching { CalculatorEngine.evaluate(expression.text) }.getOrNull()
    }
    val operators = listOf('+', '−', '×', '÷')

    fun replaceSelection(newValue: String) {
        val range = expression.selection
        val start = minOf(range.start, expression.text.length)
        val end = minOf(range.end, expression.text.length)
        val text = expression.text.replaceRange(start, end, newValue)
        expression = TextFieldValue(text, TextRange(start + newValue.length))
    }

    fun append(value: String) {
        error = null
        val text = expression.text
        when (value) {
            "±" -> {
                val updated = if (text.startsWith("-")) text.drop(1) else if (text.isNotBlank()) "-($text)" else "-"
                expression = TextFieldValue(updated, TextRange(updated.length))
            }
            "%" -> if (text.isNotEmpty()) replaceSelection(value)
            in operators.map(Char::toString) -> {
                val cursor = expression.selection.end.coerceIn(0, text.length)
                if (cursor == 0) {
                    if (value == "−") replaceSelection(value)
                } else if (text[cursor - 1] in operators) {
                    expression = TextFieldValue(
                        text.substring(0, cursor - 1) + value + text.substring(cursor),
                        TextRange(cursor)
                    )
                } else {
                    replaceSelection(value)
                }
            }
            "." -> {
                val cursor = expression.selection.end.coerceIn(0, text.length)
                val currentNumber = text.take(cursor).takeLastWhile { it.isDigit() || it == '.' }
                if ('.' !in currentNumber) replaceSelection(value)
            }
            else -> replaceSelection(value)
        }
    }

    fun clear() {
        expression = TextFieldValue("")
        error = null
    }

    fun calculate() {
        if (expression.text.isBlank()) return
        runCatching { CalculatorEngine.evaluate(expression.text) }
            .onSuccess {
                val formatted = format(it, preferences)
                onRecord(ToolId.CALCULATOR, expression.text, formatted)
                val result = formatted.replace(",", "")
                expression = TextFieldValue(result, TextRange(result.length))
                error = null
            }
            .onFailure { error = it.message ?: "Operación no válida" }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val keypadHeight = (maxHeight * 0.59f).coerceIn(300.dp, 430.dp)
        Column(
            Modifier.fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 18.dp)
        ) {
            Column(
                Modifier.weight(1f).fillMaxWidth().padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Bottom
            ) {
                OutlinedTextField(
                    value = expression,
                    onValueChange = {
                        expression = it
                        error = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = MaterialTheme.typography.titleLarge.copy(textAlign = TextAlign.End),
                    singleLine = true,
                    placeholder = { Text("0", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.background,
                        unfocusedContainerColor = MaterialTheme.colorScheme.background,
                        focusedIndicatorColor = MaterialTheme.colorScheme.primary.copy(alpha = 0f),
                        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline.copy(alpha = 0f)
                    )
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    preview?.let { format(it, preferences) } ?: error ?: "",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.End,
                    color = error?.let { MaterialTheme.colorScheme.error } ?: MaterialTheme.colorScheme.onSurface
                )
            }
            val onKey: (String) -> Unit = { key ->
                when (key) {
                    "AC" -> clear()
                    "⌫" -> {
                        val range = expression.selection
                        if (!range.collapsed) {
                            replaceSelection("")
                        } else if (range.end > 0) {
                            val end = range.end
                            expression = TextFieldValue(
                                expression.text.removeRange(end - 1, end),
                                TextRange(end - 1)
                            )
                        }
                    }
                    "=" -> calculate()
                    else -> append(key)
                }
            }
            Column(
                Modifier.fillMaxWidth().height(keypadHeight),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CalculatorKeyRow(listOf("AC", "%", "⌫", "÷"), Modifier.weight(1f), onKey)
                CalculatorKeyRow(listOf("7", "8", "9", "×"), Modifier.weight(1f), onKey)
                CalculatorKeyRow(listOf("4", "5", "6", "−"), Modifier.weight(1f), onKey)
                CalculatorKeyRow(listOf("1", "2", "3", "+"), Modifier.weight(1f), onKey)
                CalculatorKeyRow(listOf("0", ".", "="), Modifier.weight(1f), onKey, zeroWide = true)
            }
        }
    }
}

@Composable
private fun CalculatorKeyRow(
    keys: List<String>,
    modifier: Modifier,
    onKey: (String) -> Unit,
    zeroWide: Boolean = false
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        keys.forEach { key ->
            CalculatorKey(
                key = key,
                onClick = { onKey(key) },
                modifier = Modifier.weight(if (zeroWide && key == "0") 2.1f else 1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun CalculatorKey(key: String, onClick: () -> Unit, modifier: Modifier) {
    val operator = key in setOf("÷", "×", "−", "+")
    val utility = key in setOf("AC", "%", "⌫")
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(25.dp),
        modifier = modifier,
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                key == "=" -> MaterialTheme.colorScheme.primary
                operator -> MaterialTheme.colorScheme.primaryContainer
                utility -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.surface
            },
            contentColor = when {
                key == "=" -> MaterialTheme.colorScheme.onPrimary
                operator -> MaterialTheme.colorScheme.onPrimaryContainer
                else -> MaterialTheme.colorScheme.onSurface
            }
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp)
    ) {
        if (key == "⌫") {
            Icon(Icons.AutoMirrored.Outlined.Backspace, contentDescription = "Borrar último carácter")
        } else {
            Text(key, fontSize = 23.sp, fontWeight = if (operator || key == "=") FontWeight.SemiBold else FontWeight.Medium)
        }
    }
}

@Composable
private fun CurrencyScreen(
    preferences: AppPreferences,
    onRecord: (ToolId, String, String) -> Unit,
    onMessage: (String) -> Unit
) {
    var amount by remember { mutableStateOf("1") }
    var source by remember { mutableStateOf(preferences.sourceCurrency) }
    var target by remember { mutableStateOf(preferences.targetCurrency) }
    var rates by remember { mutableStateOf<Map<String, BigDecimal>>(emptyMap()) }
    var rateDate by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    var refresh by remember { mutableStateOf(0) }
    val currencies = listOf(
        "AUD", "BRL", "CAD", "CHF", "CNY", "CZK", "DKK", "EUR", "GBP",
        "HKD", "HUF", "IDR", "ILS", "INR", "ISK", "JPY", "KRW", "MXN", "MYR",
        "NOK", "NZD", "PHP", "PLN", "RON", "SEK", "SGD", "THB", "TRY", "USD", "ZAR"
    )

    LaunchedEffect(source, refresh) {
        loading = true
        runCatching { ExchangeRateService.latest(source) }
            .onSuccess {
                rates = it.rates
                rateDate = it.date
                loading = false
                preferences.sourceCurrency = source
            }
            .onFailure {
                loading = false
                onMessage("Sin conexión. No se pudieron actualizar las tasas.")
            }
    }

    val amountValue = amount.toBigDecimalOrNull()
    val rateValue = rates[target]
    val result = if (amountValue != null && rateValue != null && rateValue > BigDecimal.ZERO) amountValue.multiply(rateValue) else null

    ToolPage("Conversión de divisas", "Tasas del día consultadas al abrir o actualizar la pantalla.") {
        NumericField(amount, "Importe en $source") { amount = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownField(currencies, source, "Desde", Modifier.weight(1f)) { source = it }
            FilledTonalButton(
                onClick = { val old = source; source = target; target = old },
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) { Icon(Icons.Outlined.SwapHoriz, contentDescription = "Intercambiar monedas") }
            DropdownField(currencies, target, "Hacia", Modifier.weight(1f)) { target = it }
        }
        if (loading) {
            Text("Buscando tasas actualizadas…")
        } else {
            InfoRow("1 $source", rateValue?.let { "${format(it, preferences)} $target" } ?: "Tasa no disponible")
            InfoRow("Fecha de referencia", rateDate.ifBlank { "Sin datos" })
        }
        ResultCard(result?.let { format(it, preferences) + " $target" } ?: "Esperando tasa")
        OutlinedButton(onClick = { refresh++ }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Outlined.Refresh, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(if (loading) "Actualizando…" else "Actualizar tasas del día")
        }
        Button(
            onClick = {
                preferences.sourceCurrency = source
                preferences.targetCurrency = target
                rateValue?.let { preferences.exchangeRate = it }
                result?.let { onRecord(ToolId.CURRENCY, "$amount $source → $target", "${format(it, preferences)} $target") }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp)
        ) { Text("Guardar en historial") }
    }
}

@Composable
private fun VatScreen(
    preferences: AppPreferences,
    onRecord: (ToolId, String, String) -> Unit
) {
    var amountText by remember { mutableStateOf("100") }
    var vatText by remember { mutableStateOf("16") }
    var removing by remember { mutableStateOf(false) }
    val amount = amountText.toBigDecimalOrNull()
    val vat = vatText.toBigDecimalOrNull()
    val result = if (amount != null && vat != null && vat >= BigDecimal.ZERO) {
        if (removing) CalculatorEngine.removeVat(amount, vat) else CalculatorEngine.addVat(amount, vat)
    } else null
    val tax = result?.let { if (removing) amount?.subtract(it) else it.subtract(amount) }

    ToolPage("Calculadora de IVA", "Suma o desglosa impuestos de forma rápida.") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterButton("Añadir IVA", !removing, Modifier.weight(1f)) { removing = false }
            FilterButton("Quitar IVA", removing, Modifier.weight(1f)) { removing = true }
        }
        NumericField(amountText, if (removing) "Precio con IVA" else "Precio sin IVA") { amountText = it }
        NumericField(vatText, "Porcentaje de IVA") { vatText = it }
        ResultCard(result?.let { format(it, preferences) } ?: "Datos no válidos", if (removing) "Base imponible" else "Precio final")
        InfoRow("Importe del IVA", tax?.let { format(it, preferences) } ?: "—")
        Button(
            onClick = {
                result?.let {
                    val detail = if (removing) "sin IVA" else "con ${vatText}% IVA"
                    onRecord(ToolId.VAT, "$amountText $detail", format(it, preferences))
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp)
        ) { Text("Guardar cálculo") }
    }
}

@Composable
private fun HexScreen(onRecord: (ToolId, String, String) -> Unit) {
    var value by remember { mutableStateOf("255") }
    var base by remember { mutableStateOf(10) }
    var error by remember { mutableStateOf<String?>(null) }
    val integer = runCatching { BigInteger(value, base) }.getOrNull()

    ToolPage("Conversor de bases", "Números enteros positivos o negativos entre bases 2, 8, 10 y 16.") {
        OutlinedTextField(
            value = value,
            onValueChange = { value = it.uppercase(); error = null },
            label = { Text("Número") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(2 to "BIN", 8 to "OCT", 10 to "DEC", 16 to "HEX").forEach { (candidate, label) ->
                FilterButton(label, base == candidate, Modifier.weight(1f)) { base = candidate }
            }
        }
        if (integer == null) {
            Text("El valor no pertenece a la base $base", color = MaterialTheme.colorScheme.error)
        } else {
            BaseResult("BIN", integer.toString(2).uppercase())
            BaseResult("OCT", integer.toString(8).uppercase())
            BaseResult("DEC", integer.toString(10))
            BaseResult("HEX", integer.toString(16).uppercase())
        }
        Button(
            onClick = {
                integer?.let {
                    onRecord(ToolId.HEX, "$value (base $base)", it.toString(16).uppercase() + " HEX")
                }
                error = if (integer == null) "Revisa el número" else null
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp)
        ) { Text("Guardar conversión") }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
    }
}

@Composable
private fun UnitsScreen(
    preferences: AppPreferences,
    onRecord: (ToolId, String, String) -> Unit
) {
    var category by remember { mutableStateOf(UnitCatalog.categories[3]) }
    var from by remember { mutableStateOf(category.units[0]) }
    var to by remember { mutableStateOf(category.units[2]) }
    var amount by remember { mutableStateOf("1") }
    var categorySearch by remember { mutableStateOf("") }
    val matchingCategories = UnitCatalog.categories.filter {
        it.name.contains(categorySearch, true) ||
            it.units.any { unit -> unit.name.contains(categorySearch, true) || unit.symbol.contains(categorySearch, true) }
    }

    fun setCategory(next: UnitCategory) {
        category = next
        from = next.units.first()
        to = next.units.getOrElse(1) { next.units.first() }
    }

    val result = amount.toBigDecimalOrNull()?.let {
        CalculatorEngine.convertUnit(it, from.factor, to.factor, from.offset, to.offset)
    }
    ToolPage("Conversor de unidades", category.name) {
        OutlinedTextField(
            value = categorySearch,
            onValueChange = { categorySearch = it },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            singleLine = true,
            label = { Text("Buscar categoría o unidad") },
            placeholder = { Text("Área, masa, energía…") }
        )
        if (matchingCategories.isEmpty()) {
            Text("No se encontró esa categoría.", color = MaterialTheme.colorScheme.error)
        } else {
            DropdownField(
                matchingCategories,
                category,
                "Categoría (${matchingCategories.size})",
                itemLabel = { it.name }
            ) { setCategory(it) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            DropdownField(category.units, from, "Desde", Modifier.weight(1f), { "${it.name} (${it.symbol})" }) { from = it }
            FilledTonalButton(
                onClick = { val old = from; from = to; to = old },
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                contentPadding = PaddingValues(0.dp)
            ) { Icon(Icons.Outlined.SwapHoriz, contentDescription = "Intercambiar unidades") }
            DropdownField(category.units, to, "Hacia", Modifier.weight(1f), { "${it.name} (${it.symbol})" }) { to = it }
        }
        NumericField(amount, "Valor en ${from.symbol}") { amount = it }
        ResultCard(result?.let { "${format(it, preferences)} ${to.symbol}" } ?: "Valor no válido")
        Button(
            onClick = {
                result?.let {
                    onRecord(ToolId.UNITS, "$amount ${from.symbol}", "${format(it, preferences)} ${to.symbol}")
                }
            },
            modifier = Modifier.fillMaxWidth().height(54.dp),
            shape = RoundedCornerShape(18.dp)
        ) { Text("Guardar conversión") }
    }
}

@Composable
private fun HistoryScreen(tool: ToolId, history: List<HistoryItem>, onClear: () -> Unit) {
    if (history.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Sin historial en ${tool.title}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Este historial solo guarda operaciones de ${tool.title}.", textAlign = TextAlign.Center)
        }
        return
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.End
        ) { TextButton(onClick = onClear) { Text("Borrar historial") } }
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(history, key = { it.id }) { item ->
                val calculatorValues = Regex("[+−×÷]").split(item.expression)
                    .filter { it.isNotBlank() }
                val valueCount = if (tool == ToolId.CALCULATOR) calculatorValues.size else 1
                Card(
                    Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                if (tool == ToolId.CALCULATOR) "$valueCount valores" else tool.title,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(item.createdAt)),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("${item.expression} = ${item.result}", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                        if (tool == ToolId.CALCULATOR) {
                            Text(
                                "$valueCount valores: ${calculatorValues.joinToString(" + ")}",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    preferences: AppPreferences,
    onThemeChanged: (Boolean) -> Unit,
    onAccentChanged: (Int) -> Unit,
    onKeepScreenOnChanged: (Boolean) -> Unit
) {
    var startTool by remember { mutableStateOf(preferences.startTool) }
    var decimals by remember { mutableStateOf(preferences.decimalPlaces) }
    var grouping by remember { mutableStateOf(preferences.grouping) }
    var scientific by remember { mutableStateOf(preferences.scientific) }
    var keepScreen by remember { mutableStateOf(preferences.keepScreenOn) }
    var dark by remember { mutableStateOf(preferences.darkTheme) }
    var accent by remember { mutableStateOf(preferences.accentColor) }

    ToolPage("Personalización", "Los cambios se guardan automáticamente en este dispositivo.") {
        SectionTitle("Al abrir CalcSphere")
        DropdownField(
            mainTools,
            startTool,
            "Calculadora inicial",
            itemLabel = { it.title }
        ) {
            startTool = it
            preferences.startTool = it
        }
        SectionTitle("Formato numérico")
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Máximo de decimales", Modifier.weight(1f))
            Text(decimals.toString(), fontWeight = FontWeight.Bold)
        }
        Slider(
            value = decimals.toFloat(),
            onValueChange = {
                decimals = it.toInt()
                preferences.decimalPlaces = decimals
            },
            valueRange = 0f..12f,
            steps = 11
        )
        SettingSwitch("Separador de miles", grouping) {
            grouping = it
            preferences.grouping = it
        }
        SettingSwitch("Notación científica para valores grandes", scientific) {
            scientific = it
            preferences.scientific = it
        }
        SectionTitle("Pantalla y color")
        SettingSwitch("Mantener la pantalla encendida", keepScreen) {
            keepScreen = it
            preferences.keepScreenOn = it
            onKeepScreenOnChanged(it)
        }
        SettingSwitch("Tema oscuro", dark) {
            dark = it
            preferences.darkTheme = it
            onThemeChanged(it)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            listOf("Violeta", "Azul", "Bosque", "Crema").forEachIndexed { index, label ->
                PaletteOption(label, accent == index) {
                    accent = index
                    preferences.accentColor = index
                    onAccentChanged(index)
                }
            }
        }
    }
}

@Composable
private fun AboutScreen() {
    val context = LocalContext.current
    ToolPage("CalcSphere", "Calcula, convierte y controla tus resultados desde una sola app.") {
        Text(
            "CalcSphere es una calculadora Android rápida, privada y modular. El historial y las preferencias permanecen en tu dispositivo. Al consultar divisas solo se solicita la moneda base al proveedor de tasas; nunca se envía el importe.",
            style = MaterialTheme.typography.bodyLarge
        )
        InfoRow("Versión", BuildConfig.VERSION_NAME)
        InfoRow("Plataforma", "Android 7.0 o posterior")
        InfoRow("Licencia", "MIT — código abierto")
        OutlinedCard(Modifier.fillMaxWidth()) {
            Text(
                "Puedes usar, copiar, modificar, fusionar, publicar, distribuir, sublicenciar y vender copias del software según los términos de la licencia MIT incluida en el repositorio.",
                Modifier.padding(16.dp)
            )
        }
        Button(
            onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Descubre CalcSphere")
                    putExtra(Intent.EXTRA_TEXT, "CalcSphere: calculadora, conversor de unidades, divisas, IVA y hexadecimal. Código: https://github.com/retr0zer07/CalcSphere")
                }
                context.startActivity(Intent.createChooser(send, "Compartir CalcSphere"))
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Compartir la app") }
        Text(
            "Hecho por retr0zer07. Sin anuncios ni servicios de rastreo.",
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun ToolPage(title: String, subtitle: String, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        content()
    }
}

@Composable
private fun NumericField(value: String, label: String, onValue: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onValue,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done)
    )
}

@Composable
private fun ResultCard(result: String, label: String = "Resultado") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(result, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun BaseResult(base: String, value: String) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(base, Modifier.width(48.dp), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Text(value, Modifier.weight(1f), fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onChecked: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun FilterButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick, modifier = modifier.height(46.dp), shape = RoundedCornerShape(16.dp)) { Text(label) }
    } else {
        FilledTonalButton(onClick = onClick, modifier = modifier.height(46.dp), shape = RoundedCornerShape(16.dp)) { Text(label) }
    }
}

@Composable
private fun DropdownField(
    items: List<String>,
    selected: String,
    label: String,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {
    GenericDropdownField(items, selected, label, modifier, { it }, onSelected)
}

@Composable
private fun <T> DropdownField(
    items: List<T>,
    selected: T,
    label: String,
    modifier: Modifier = Modifier,
    itemLabel: (T) -> String,
    onSelected: (T) -> Unit
) {
    GenericDropdownField(items, selected, label, modifier, itemLabel, onSelected)
}

@Composable
private fun <T> GenericDropdownField(
    items: List<T>,
    selected: T,
    label: String,
    modifier: Modifier = Modifier,
    itemLabel: (T) -> String,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = itemLabel(selected),
            onValueChange = {},
            label = { Text(label) },
            readOnly = true,
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
            shape = RoundedCornerShape(20.dp),
            trailingIcon = { Text("▾") }
        )
        if (expanded) {
            Dialog(onDismissRequest = { expanded = false }) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 560.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, Modifier.weight(1f), fontWeight = FontWeight.Bold)
                            IconButton(onClick = { expanded = false }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Cerrar")
                            }
                        }
                        HorizontalDivider()
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 480.dp),
                            contentPadding = PaddingValues(vertical = 6.dp)
                        ) {
                            items(items) { item ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onSelected(item)
                                            expanded = false
                                        }
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        itemLabel(item),
                                        modifier = Modifier.weight(1f),
                                        fontWeight = if (item == selected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (item == selected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                    if (item == selected) Text("✓", color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PaletteOption(label: String, selected: Boolean, onClick: () -> Unit) {
    val swatch = when (label) {
        "Violeta" -> androidx.compose.ui.graphics.Color(0xFF7656D8)
        "Azul" -> androidx.compose.ui.graphics.Color(0xFF2F6FD6)
        "Bosque" -> androidx.compose.ui.graphics.Color(0xFF27775A)
        else -> androidx.compose.ui.graphics.Color(0xFFD4A779)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(6.dp)
    ) {
        Box(
            Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(swatch)
                .padding(if (selected) 4.dp else 0.dp)
        ) {
            if (selected) {
                Box(Modifier.fillMaxSize().clip(CircleShape).background(MaterialTheme.colorScheme.surface))
                Box(Modifier.fillMaxSize().padding(6.dp).clip(CircleShape).background(swatch))
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
    }
}

private fun format(value: BigDecimal, preferences: AppPreferences): String =
    NumberFormatter.format(value, preferences.decimalPlaces, preferences.grouping, preferences.scientific)
