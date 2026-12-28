package com.calcsphere.app.logic

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

object CalculatorEngine {
    private val number = Regex("\\d+(?:[.,]\\d*)?|[.,]\\d+")

    fun countValues(expression: String): Int = number.findAll(expression).count()

    fun hasOperation(expression: String): Boolean = countValues(expression) > 1 || '%' in expression

    fun evaluate(expression: String): BigDecimal {
        val normalized = expression
            .replace('×', '*')
            .replace('÷', '/')
            .replace('−', '-')
            .replace(",", ".")
        if (normalized.isBlank()) throw IllegalArgumentException("Escribe una operación")
        return Parser(normalized).parse()
    }

    fun convertUnit(
        value: BigDecimal,
        fromFactor: BigDecimal,
        toFactor: BigDecimal,
        fromOffset: BigDecimal = BigDecimal.ZERO,
        toOffset: BigDecimal = BigDecimal.ZERO
    ): BigDecimal {
        require(fromFactor.signum() != 0 && toFactor.signum() != 0)
        val baseValue = value.add(fromOffset).multiply(fromFactor)
        return baseValue.divide(toFactor, MathContext(16)).subtract(toOffset)
    }

    fun addVat(base: BigDecimal, percentage: BigDecimal): BigDecimal =
        base.multiply(BigDecimal.ONE.add(percentage.divide(BigDecimal(100), MathContext(20))))

    fun removeVat(total: BigDecimal, percentage: BigDecimal): BigDecimal =
        total.divide(BigDecimal.ONE.add(percentage.divide(BigDecimal(100), MathContext(20))), MathContext(20))

    private class Parser(private val input: String) {
        private var position = 0

        fun parse(): BigDecimal {
            val result = parseExpression()
            skipWhitespace()
            if (position != input.length) fail("Carácter inesperado")
            return result
        }

        private fun parseExpression(): BigDecimal {
            var value = parseTerm()
            while (true) {
                skipWhitespace()
                value = when (peek()) {
                    '+' -> { position++; value.add(parseTerm()) }
                    '-' -> { position++; value.subtract(parseTerm()) }
                    else -> return value
                }
            }
        }

        private fun parseTerm(): BigDecimal {
            var value = parseUnary()
            while (true) {
                skipWhitespace()
                value = when (peek()) {
                    '*' -> { position++; value.multiply(parseUnary()) }
                    '/' -> {
                        position++
                        val divisor = parseUnary()
                        if (divisor.signum() == 0) throw ArithmeticException("No se puede dividir entre cero")
                        value.divide(divisor, MathContext.DECIMAL128)
                    }
                    else -> return value
                }
            }
        }

        private fun parseUnary(): BigDecimal {
            skipWhitespace()
            if (peek() == '+') {
                position++
                return parseUnary()
            }
            if (peek() == '-') {
                position++
                return parseUnary().negate()
            }
            return parsePostfix()
        }

        private fun parsePostfix(): BigDecimal {
            var value = parsePrimary()
            while (true) {
                skipWhitespace()
                if (peek() != '%') return value
                position++
                value = value.divide(BigDecimal(100), MathContext.DECIMAL128)
            }
        }

        private fun parsePrimary(): BigDecimal {
            skipWhitespace()
            if (peek() == '(') {
                position++
                val value = parseExpression()
                skipWhitespace()
                if (peek() != ')') fail("Falta cerrar el paréntesis")
                position++
                return value
            }
            val start = position
            var dots = 0
            while (position < input.length &&
                (input[position].isDigit() || (input[position] == '.' && dots++ == 0))
            ) {
                position++
            }
            if (start == position) fail("Se esperaba un número")
            return runCatching { BigDecimal(input.substring(start, position)) }
                .getOrElse { fail("Número no válido") }
        }

        private fun peek(): Char? = input.getOrNull(position)

        private fun skipWhitespace() {
            while (position < input.length && input[position].isWhitespace()) position++
        }

        private fun fail(message: String): Nothing {
            throw IllegalArgumentException("$message en la posición ${position + 1}")
        }
    }
}

object NumberFormatter {
    fun format(value: BigDecimal, decimals: Int, grouping: Boolean, scientific: Boolean): String {
        val rounded = value.round(MathContext(maxOf(1, decimals + 1 + value.precision())))
        if (scientific && rounded.abs() >= BigDecimal("1000000000000")) {
            return rounded.stripTrailingZeros().toEngineeringString()
        }
        val plain = rounded.setScale(decimals, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString()
        val normalized = if (plain == "0") "0" else plain
        if (!grouping) return normalized
        val negative = normalized.startsWith("-")
        val unsigned = normalized.removePrefix("-")
        val pieces = unsigned.split(".", limit = 2)
        val grouped = pieces[0].reversed().chunked(3).joinToString(",").reversed()
        return (if (negative) "-" else "") + grouped +
            if (pieces.size == 2) ".${pieces[1]}" else ""
    }
}
