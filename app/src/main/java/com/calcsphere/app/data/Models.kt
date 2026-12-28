package com.calcsphere.app.data

import java.math.BigDecimal

enum class ToolId(val title: String, val subtitle: String, val symbol: String, val keywords: String) {
    CALCULATOR("Calculadora", "Operaciones rápidas", "⌁", "sumar restar multiplicar dividir totales"),
    CURRENCY("Divisas", "Tasas del día", "$", "moneda cambio dólar euro peso"),
    VAT("IVA", "Añadir o quitar impuesto", "%", "impuesto porcentaje precio"),
    HEX("Hexadecimal", "Bases y programación", "#", "binario decimal octal base programador"),
    UNITS("Unidades", "Conversores cotidianos", "↔", "conversión longitud masa área volumen tiempo"),
    SETTINGS("Ajustes", "Personaliza CalcSphere", "⚙", "inicio formato pantalla tema preferencias"),
    ABOUT("Acerca de", "Información y licencia", "ⓘ", "información licencia compartir MIT");

    companion object {
        fun fromStorage(value: String): ToolId =
            entries.firstOrNull { it.name == value } ?: CALCULATOR
    }
}

data class HistoryItem(
    val id: Long,
    val tool: ToolId,
    val expression: String,
    val result: String,
    val createdAt: Long = System.currentTimeMillis(),
    val title: String = "",
    val pinned: Boolean = false
)

data class UnitDefinition(
    val id: String,
    val name: String,
    val symbol: String,
    val factor: BigDecimal,
    val offset: BigDecimal = BigDecimal.ZERO
)

data class UnitCategory(
    val id: String,
    val name: String,
    val units: List<UnitDefinition>
)

private fun unit(id: String, name: String, symbol: String, factor: String, offset: String = "0") =
    UnitDefinition(id, name, symbol, BigDecimal(factor), BigDecimal(offset))

object UnitCatalog {
    val categories = listOf(
        UnitCategory("area", "Área", listOf(
            unit("mm2", "Milímetro cuadrado", "mm²", "0.000001"),
            unit("cm2", "Centímetro cuadrado", "cm²", "0.0001"),
            unit("m2", "Metro cuadrado", "m²", "1"),
            unit("ha", "Hectárea", "ha", "10000"),
            unit("km2", "Kilómetro cuadrado", "km²", "1000000"),
            unit("in2", "Pulgada cuadrada", "in²", "0.00064516"),
            unit("ft2", "Pie cuadrado", "ft²", "0.09290304"),
            unit("ac", "Acre", "ac", "4046.8564224")
        )),
        UnitCategory("volume", "Volumen", listOf(
            unit("ml", "Mililitro", "mL", "0.001"),
            unit("l", "Litro", "L", "1"),
            unit("m3", "Metro cúbico", "m³", "1000"),
            unit("tsp", "Cucharadita", "tsp", "0.00492892159375"),
            unit("tbsp", "Cucharada", "tbsp", "0.01478676478125"),
            unit("floz", "Onza líquida", "fl oz", "0.0295735295625"),
            unit("cup", "Taza", "cup", "0.2365882365"),
            unit("gal", "Galón estadounidense", "gal", "3.785411784")
        )),
        UnitCategory("mass", "Masa", listOf(
            unit("mg", "Miligramo", "mg", "0.000001"),
            unit("g", "Gramo", "g", "0.001"),
            unit("kg", "Kilogramo", "kg", "1"),
            unit("t", "Tonelada", "t", "1000"),
            unit("oz", "Onza", "oz", "0.028349523125"),
            unit("lb", "Libra", "lb", "0.45359237"),
            unit("st", "Stone", "st", "6.35029318")
        )),
        UnitCategory("length", "Longitud", listOf(
            unit("mm", "Milímetro", "mm", "0.001"),
            unit("cm", "Centímetro", "cm", "0.01"),
            unit("m", "Metro", "m", "1"),
            unit("km", "Kilómetro", "km", "1000"),
            unit("in", "Pulgada", "in", "0.0254"),
            unit("ft", "Pie", "ft", "0.3048"),
            unit("yd", "Yarda", "yd", "0.9144"),
            unit("mi", "Milla", "mi", "1609.344"),
            unit("nmi", "Milla náutica", "nmi", "1852")
        )),
        UnitCategory("time", "Tiempo", listOf(
            unit("ms", "Milisegundo", "ms", "0.001"),
            unit("s", "Segundo", "s", "1"),
            unit("min", "Minuto", "min", "60"),
            unit("h", "Hora", "h", "3600"),
            unit("d", "Día", "d", "86400"),
            unit("week", "Semana", "sem", "604800"),
            unit("year", "Año", "año", "31557600")
        )),
        UnitCategory("temperature", "Temperatura", listOf(
            unit("c", "Celsius", "°C", "1"),
            unit("k", "Kelvin", "K", "1", "-273.15"),
            unit("f", "Fahrenheit", "°F", "0.5555555555555556", "-32")
        )),
        UnitCategory("force", "Fuerza", listOf(
            unit("n", "Newton", "N", "1"),
            unit("kn", "Kilonewton", "kN", "1000"),
            unit("dyn", "Dina", "dyn", "0.00001"),
            unit("lbf", "Libra-fuerza", "lbf", "4.4482216152605"),
            unit("kgf", "Kilogramo-fuerza", "kgf", "9.80665")
        )),
        UnitCategory("energy", "Energía", listOf(
            unit("j", "Julio", "J", "1"),
            unit("kj", "Kilojulio", "kJ", "1000"),
            unit("cal", "Caloría", "cal", "4.184"),
            unit("kcal", "Kilocaloría", "kcal", "4184"),
            unit("wh", "Vatio-hora", "Wh", "3600"),
            unit("kwh", "Kilovatio-hora", "kWh", "3600000"),
            unit("btu", "BTU", "BTU", "1055.05585262")
        )),
        UnitCategory("power", "Potencia", listOf(
            unit("w", "Vatio", "W", "1"),
            unit("kw", "Kilovatio", "kW", "1000"),
            unit("mw", "Megavatio", "MW", "1000000"),
            unit("hp", "Caballo de fuerza", "hp", "745.6998715823"),
            unit("btuh", "BTU por hora", "BTU/h", "0.2930710701722")
        )),
        UnitCategory("pressure", "Presión", listOf(
            unit("pa", "Pascal", "Pa", "1"),
            unit("kpa", "Kilopascal", "kPa", "1000"),
            unit("mpa", "Megapascal", "MPa", "1000000"),
            unit("bar", "Bar", "bar", "100000"),
            unit("atm", "Atmósfera", "atm", "101325"),
            unit("psi", "Libra por pulgada²", "psi", "6894.757293168"),
            unit("torr", "Torr", "Torr", "133.3223684211")
        )),
        UnitCategory("speed", "Velocidad", listOf(
            unit("msv", "Metro por segundo", "m/s", "1"),
            unit("kmh", "Kilómetro por hora", "km/h", "0.2777777777777778"),
            unit("mph", "Milla por hora", "mph", "0.44704"),
            unit("knot", "Nudo", "kn", "0.5144444444444444"),
            unit("fts", "Pie por segundo", "ft/s", "0.3048")
        )),
        UnitCategory("data", "Tamaño de datos", listOf(
            unit("bit", "Bit", "bit", "0.125"),
            unit("byte", "Byte", "B", "1"),
            unit("kb", "Kilobyte", "KB", "1000"),
            unit("mb", "Megabyte", "MB", "1000000"),
            unit("gb", "Gigabyte", "GB", "1000000000"),
            unit("tb", "Terabyte", "TB", "1000000000000"),
            unit("kib", "Kibibyte", "KiB", "1024"),
            unit("mib", "Mebibyte", "MiB", "1048576"),
            unit("gib", "Gibibyte", "GiB", "1073741824")
        ))
    )
}
