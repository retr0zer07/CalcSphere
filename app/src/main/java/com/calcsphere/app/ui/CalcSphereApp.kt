package com.calcsphere.app.ui

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.calcsphere.app.BuildConfig
import com.calcsphere.app.data.AppPreferences
import com.calcsphere.app.data.HistoryItem
import com.calcsphere.app.data.ToolId
import com.calcsphere.app.data.UnitCatalog
import com.calcsphere.app.data.UnitCategory
import com.calcsphere.app.data.UnitDefinition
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
    ToolId.UNITS,
    ToolId.HISTORY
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
    var search by remember { mutableStateOf("") }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val history = remember { mutableStateListOf<HistoryItem>().apply { addAll(preferences.history()) } }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun record(tool: ToolId, expression: String, result: String) {
        if (expression.isBlank() || result.isBlank()) return
        history.add(0, HistoryItem(System.currentTimeMillis(), tool, expression, result))
        preferences.saveHistory(history)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.widthIn(max = 320.dp).fillMaxHeight()) {
                AppDrawer(
                    currentTool = currentTool,
                    search = search,
                    onToolSelected = {
                        currentTool = it
                        search = ""
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                Column {
                    TopAppBar(
                        title = { Text(currentTool.title, fontWeight = FontWeight.Bold) },
                        navigationIcon = {
                            TextButton(onClick = {
                                scope.launch {
                                    if (drawerState.isClosed) drawerState.open() else drawerState.close()
                                }
                            }) {
                                Text("≡", fontSize = 25.sp)
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        singleLine = true,
                        placeholder = { Text("Buscar herramienta…") },
                        leadingIcon = { Text("⌕", fontSize = 22.sp) },
                        trailingIcon = {
                            if (search.isNotBlank()) TextButton(onClick = { search = "" }) { Text("×") }
                        }
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(padding)) {
                if (search.isNotBlank()) {
                    SearchResults(search) {
                        currentTool = it
                        search = ""
                    }
                } else {
                    when (currentTool) {
                        ToolId.CALCULATOR -> CalculatorScreen(
                            preferences = preferences,
                            onRecord = ::record,
                            onMessage = { scope.launch { snackbar.showSnackbar(it) } }
                        )
                        ToolId.CURRENCY -> CurrencyScreen(preferences, ::record)
                        ToolId.VAT -> VatScreen(preferences, ::record)
                        ToolId.HEX -> HexScreen(::record)
                        ToolId.UNITS -> UnitsScreen(preferences, ::record)
                        ToolId.HISTORY -> HistoryScreen(history) {
                            history.clear()
                            preferences.saveHistory(history)
                        }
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
private fun AppDrawer(currentTool: ToolId, search: String, onToolSelected: (ToolId) -> Unit) {
    Column(Modifier.padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(12.dp)) {
            Box(
                Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) { Text("±", color = MaterialTheme.colorScheme.onPrimary, fontSize = 23.sp, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("CalcSphere", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Una esfera de herramientas", style = MaterialTheme.typography.bodySmall)
            }
        }
        HorizontalDivider()
        Spacer(Modifier.height(8.dp))
        mainTools
            .filter { it.title.contains(search, true) || it.keywords.contains(search, true) }
            .forEach { tool ->
                NavigationDrawerItem(
                    label = { Text(tool.title) },
                    selected = currentTool == tool,
                    onClick = { onToolSelected(tool) },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
            }
        Spacer(Modifier.weight(1f))
        listOf(ToolId.SETTINGS, ToolId.ABOUT).forEach { tool ->
            NavigationDrawerItem(
                label = { Text(tool.title) },
                selected = currentTool == tool,
                onClick = { onToolSelected(tool) },
                modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
            )
        }
    }
}

@Composable
private fun SearchResults(query: String, onSelect: (ToolId) -> Unit) {
    val results = ToolId.entries.filter {
        it.title.contains(query, true) || it.keywords.contains(query, true)
    }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (results.isEmpty()) {
            item { Text("No hay herramientas que coincidan con \"$query\".", Modifier.padding(8.dp)) }
        }
        items(results) { tool ->
            OutlinedCard(onClick = { onSelect(tool) }, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(tool.title, fontWeight = FontWeight.Bold)
                    Text(tool.keywords, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun CalculatorScreen(
    preferences: AppPreferences,
    onRecord: (ToolId, String, String) -> Unit,
    onMessage: (String) -> Unit
) {
    var expression by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var total by remember { mutableStateOf(BigDecimal.ZERO) }
    var totalCount by remember { mutableStateOf(0) }
    val preview = remember(expression) {
        runCatching { CalculatorEngine.evaluate(expression) }.getOrNull()
    }

    fun append(value: String) {
        error = null
        expression = when (value) {
            "±" -> if (expression.startsWith("-")) expression.drop(1) else if (expression.isNotBlank()) "-($expression)" else "-"
            "%" -> if (expression.isNotEmpty()) "$expression%" else expression
            else -> expression + value
        }
    }

    fun clear() {
        expression = ""
        error = null
    }

    fun calculate() {
        if (expression.isBlank()) return
        runCatching { CalculatorEngine.evaluate(expression) }
            .onSuccess {
                val formatted = format(it, preferences)
                onRecord(ToolId.CALCULATOR, expression, formatted)
                expression = formatted.replace(",", "")
                error = null
            }
            .onFailure { error = it.message ?: "Operación no válida" }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ElevatedCard(Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.End) {
                Text(expression.ifBlank { "0" }, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                Spacer(Modifier.height(8.dp))
                Text(
                    preview?.let { format(it, preferences) } ?: error ?: "",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.End,
                    color = error?.let { MaterialTheme.colorScheme.error } ?: MaterialTheme.colorScheme.primary
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedCard(Modifier.weight(1f)) {
                Column(Modifier.padding(14.dp)) {
                    Text("SUMATORIA", style = MaterialTheme.typography.labelMedium)
                    Text(format(total, preferences), fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                    Text("$totalCount valores", style = MaterialTheme.typography.bodySmall)
                }
            }
            FilledTonalButton(
                onClick = {
                    runCatching {
                        val value = preview ?: CalculatorEngine.evaluate(expression)
                        total = total.add(value)
                        totalCount++
                        expression = ""
                    }.onFailure { onMessage("Introduce un valor válido para la sumatoria") }
                },
                modifier = Modifier.height(78.dp)
            ) { Text("Σ\nAñadir") }
            TextButton(
                onClick = { total = BigDecimal.ZERO; totalCount = 0 },
                modifier = Modifier.height(78.dp)
            ) { Text("Vaciar") }
        }
        val keys = listOf(
            "C", "()", "⌫", "÷",
            "7", "8", "9", "×",
            "4", "5", "6", "−",
            "1", "2", "3", "+",
            "±", "0", ".", "="
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxWidth().height(350.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            userScrollEnabled = false
        ) {
            items(keys) { key ->
                val operator = key in setOf("÷", "×", "−", "+")
                Button(
                    onClick = {
                        when (key) {
                            "C" -> clear()
                            "⌫" -> expression = expression.dropLast(1)
                            "()" -> expression += if (expression.count { it == '(' } > expression.count { it == ')' }) ")" else "("
                            "=" -> calculate()
                            else -> append(key)
                        }
                    },
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.height(62.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = when {
                            key == "=" -> MaterialTheme.colorScheme.primary
                            operator -> MaterialTheme.colorScheme.primaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                        contentColor = when {
                            key == "=" -> MaterialTheme.colorScheme.onPrimary
                            operator -> MaterialTheme.colorScheme.onPrimaryContainer
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                ) { Text(key, fontSize = 21.sp, fontWeight = if (operator || key == "=") FontWeight.Bold else FontWeight.Medium) }
            }
        }
    }
}

@Composable
private fun CurrencyScreen(
    preferences: AppPreferences,
    onRecord: (ToolId, String, String) -> Unit
) {
    var amount by remember { mutableStateOf("1") }
    var rate by remember { mutableStateOf(preferences.exchangeRate.toPlainString()) }
    var source by remember { mutableStateOf(preferences.sourceCurrency) }
    var target by remember { mutableStateOf(preferences.targetCurrency) }
    val currencies = listOf("USD", "EUR", "MXN", "COP", "ARS", "CLP", "PEN", "GBP", "JPY", "BRL", "CAD")

    val amountValue = amount.toBigDecimalOrNull()
    val rateValue = rate.toBigDecimalOrNull()
    val result = if (amountValue != null && rateValue != null && rateValue > BigDecimal.ZERO) amountValue.multiply(rateValue) else null

    ToolPage("Conversión de divisas", "Tasa manual sin conexión. Guarda el valor del proveedor que prefieras.") {
        NumericField(amount, "Importe en $source") { amount = it }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownField(currencies, source, "Desde", Modifier.weight(1f)) { source = it }
            TextButton(onClick = { val old = source; source = target; target = old }) { Text("⇄") }
            DropdownField(currencies, target, "Hacia", Modifier.weight(1f)) { target = it }
        }
        NumericField(rate, "1 $source equivale a $target") {
            rate = it
            it.toBigDecimalOrNull()
                ?.takeIf { value -> value > BigDecimal.ZERO }
                ?.let { value -> preferences.exchangeRate = value }
        }
        ResultCard(result?.let { format(it, preferences) + " $target" } ?: "Tasa no válida")
        Button(
            onClick = {
                preferences.sourceCurrency = source
                preferences.targetCurrency = target
                result?.let { onRecord(ToolId.CURRENCY, "$amount $source × $rate", "${format(it, preferences)} $target") }
            },
            modifier = Modifier.fillMaxWidth()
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
            modifier = Modifier.fillMaxWidth()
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
            modifier = Modifier.fillMaxWidth()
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

    fun setCategory(next: UnitCategory) {
        category = next
        from = next.units.first()
        to = next.units.getOrElse(1) { next.units.first() }
    }

    val result = amount.toBigDecimalOrNull()?.let {
        CalculatorEngine.convertUnit(it, from.factor, to.factor, from.offset, to.offset)
    }
    ToolPage("Conversor de unidades", category.name) {
        DropdownField(UnitCatalog.categories, category, "Categoría", itemLabel = { it.name }) { setCategory(it) }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            DropdownField(category.units, from, "Desde", Modifier.weight(1f), { "${it.name} (${it.symbol})" }) { from = it }
            TextButton(onClick = { val old = from; from = to; to = old }) { Text("⇄") }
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
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar conversión") }
    }
}

@Composable
private fun HistoryScreen(history: List<HistoryItem>, onClear: () -> Unit) {
    if (history.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Historial vacío", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Los cálculos guardados aparecerán aquí.", textAlign = TextAlign.Center)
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
                OutlinedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item.tool.title, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                            Text(
                                DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(item.createdAt)),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(item.expression, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(item.result, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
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
            mainTools.filter { it != ToolId.HISTORY },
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
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Violeta", "Verde", "Naranja", "Azul").forEachIndexed { index, label ->
                FilterButton(label, accent == index, Modifier.weight(1f)) {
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
            "CalcSphere es una calculadora Android rápida, privada y modular. El historial, las preferencias y las tasas configuradas permanecen en tu dispositivo; no se envían datos a servidores.",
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
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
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
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done)
    )
}

@Composable
private fun ResultCard(result: String, label: String = "Resultado") {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(20.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(result, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun BaseResult(base: String, value: String) {
    OutlinedCard(Modifier.fillMaxWidth()) {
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
        Button(onClick = onClick, modifier = modifier) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick, modifier = modifier) { Text(label) }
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
            trailingIcon = { Text("▾") }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            items.forEach { item ->
                DropdownMenuItem(
                    text = { Text(itemLabel(item)) },
                    onClick = {
                        onSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun format(value: BigDecimal, preferences: AppPreferences): String =
    NumberFormatter.format(value, preferences.decimalPlaces, preferences.grouping, preferences.scientific)
