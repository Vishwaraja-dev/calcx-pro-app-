package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.api.GeminiService
import com.example.data.*
import com.example.math.MathEvaluator
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

enum class CalculatorMode(val title: String) {
    BASIC("Basic"),
    SCIENTIFIC("Scientific"),
    ENGINEERING("Engineering"),
    STATISTICS("Statistics"),
    FINANCIAL("Financial"),
    UNIT_CONVERTER("Converter"),
    ALGEBRA("Algebra"),
    CALCULUS("Calculus"),
    GRAPH("Graphing"),
    AI_SOLVER("AI Math Solver")
}

enum class NumberBase { HEX, DEC, OCT, BIN }

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CalculatorDatabase.getDatabase(application)
    private val repository = CalculatorRepository(db.historyDao())

    // App Global States
    val currentMode = MutableStateFlow(CalculatorMode.BASIC)
    val isDarkMode = MutableStateFlow(true) // Futuristic Dark by default

    // Calculation History Flow
    val historyList = repository.allHistory.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val favoritesList = repository.favorites.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Mode States
    // 1 & 2. Basic / Scientific
    val basicExpression = MutableStateFlow("")
    val basicResult = MutableStateFlow("0")
    private var memoryValue = 0.0

    // 3. Engineering
    val engBase = MutableStateFlow(NumberBase.DEC)
    val engExpression = MutableStateFlow("")
    val engResultHex = MutableStateFlow("0")
    val engResultDec = MutableStateFlow("0")
    val engResultOct = MutableStateFlow("0")
    val engResultBin = MutableStateFlow("0")

    // 4. Statistics
    val statInput = MutableStateFlow("")
    val statNumbers = MutableStateFlow<List<Double>>(emptyList())
    val statResults = MutableStateFlow<Map<String, String>>(emptyMap())

    // 5. Financial
    val finMode = MutableStateFlow("EMI") // EMI, SIP, Compound, Simple, GST
    // - EMI Form
    val emiPrincipal = MutableStateFlow("100000")
    val emiRate = MutableStateFlow("8.5")
    val emiTenure = MutableStateFlow("12") // in months
    val emiResult = MutableStateFlow<Map<String, String>>(emptyMap())
    // - SIP Form
    val sipMonthly = MutableStateFlow("5000")
    val sipRate = MutableStateFlow("12.0")
    val sipYears = MutableStateFlow("10")
    val sipResult = MutableStateFlow<Map<String, String>>(emptyMap())
    // - Simple / Compound
    val interestPrincipal = MutableStateFlow("10000")
    val interestRate = MutableStateFlow("6.0")
    val interestTime = MutableStateFlow("5") // in years
    val interestResult = MutableStateFlow<Map<String, String>>(emptyMap())
    // - GST
    val gstAmount = MutableStateFlow("1000")
    val gstRate = MutableStateFlow("18") // percent
    val gstResult = MutableStateFlow<Map<String, String>>(emptyMap())

    // 6. Unit Converter
    val unitCategory = MutableStateFlow("Length") // Length, Weight, Temp, Area, Volume
    val unitFrom = MutableStateFlow("")
    val unitTo = MutableStateFlow("")
    val unitInputValue = MutableStateFlow("1")
    val unitOutputValue = MutableStateFlow("0")

    // 7. Advanced Algebra
    val algebraType = MutableStateFlow("Quadratic") // Quadratic, Linear, Matrix
    // - Quadratic Form: ax^2 + bx + c = 0
    val quadA = MutableStateFlow("1")
    val quadB = MutableStateFlow("-5")
    val quadC = MutableStateFlow("6")
    val quadResult = MutableStateFlow("")
    // - Linear Form: ax + b = c
    val linA = MutableStateFlow("2")
    val linB = MutableStateFlow("4")
    val linC = MutableStateFlow("10")
    val linResult = MutableStateFlow("")
    // - Matrix Input (2x2 or 3x3)
    val matrixSize = MutableStateFlow(2) // 2 or 3
    val matrixData = MutableStateFlow(List(9) { "0" })
    val matrixResult = MutableStateFlow<Map<String, String>>(emptyMap())

    // 8. Calculus
    val calcExpression = MutableStateFlow("x^3 - 2*x + 5")
    val calcX0 = MutableStateFlow("2")
    val calcIntA = MutableStateFlow("0")
    val calcIntB = MutableStateFlow("3")
    val calcResult = MutableStateFlow<Map<String, String>>(emptyMap())

    // 9. Graphing
    val graphFunctions = MutableStateFlow(listOf("sin(x)", "cos(x)"))
    val graphZoom = MutableStateFlow(20f) // Scale pixels per unit

    // 10. AI Solver Chat
    val chatMessages = MutableStateFlow<List<ChatMessage>>(listOf(
        ChatMessage("assistant", "Greetings, I am CalcX Pro AI! Type or speak any complex math equation, and I will solve it step-by-step.")
    ))
    val aiInputText = MutableStateFlow("")
    val aiIsLoading = MutableStateFlow(false)

    init {
        // Run initial calculations
        calculateEmi()
        calculateSip()
        calculateInterest()
        calculateGst()
        updateUnitConversion()
        calculateQuadratic()
        calculateLinear()
        calculateMatrix()
        calculateCalculus()
    }

    // --- Core History Actions ---
    fun addCalculationToHistory(exp: String, res: String, currentModeName: String) {
        viewModelScope.launch {
            repository.insert(
                CalculationHistory(
                    expression = exp,
                    result = res,
                    mode = currentModeName
                )
            )
        }
    }

    fun toggleFavorite(history: CalculationHistory) {
        viewModelScope.launch {
            repository.update(history.copy(isFavorite = !history.isFavorite))
        }
    }

    fun deleteHistory(history: CalculationHistory) {
        viewModelScope.launch {
            repository.delete(history)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    // --- Basic & Scientific Logic ---
    fun onBasicInput(token: String) {
        val current = basicExpression.value
        when (token) {
            "AC" -> {
                basicExpression.value = ""
                basicResult.value = "0"
            }
            "DEL" -> {
                if (current.isNotEmpty()) {
                    basicExpression.value = current.dropLast(1)
                }
            }
            "MC" -> memoryValue = 0.0
            "MR" -> {
                basicExpression.value = current + memoryValue.toString()
            }
            "M+" -> {
                val evaluated = MathEvaluator.evaluate(basicExpression.value)
                if (!evaluated.isNaN()) memoryValue += evaluated
            }
            "M-" -> {
                val evaluated = MathEvaluator.evaluate(basicExpression.value)
                if (!evaluated.isNaN()) memoryValue -= evaluated
            }
            "=" -> {
                if (current.isNotEmpty()) {
                    val eval = MathEvaluator.evaluate(current)
                    if (eval.isNaN()) {
                        basicResult.value = "Error"
                    } else {
                        val formattedResult = formatDouble(eval)
                        basicResult.value = formattedResult
                        addCalculationToHistory(current, formattedResult, "Basic/Sci")
                    }
                }
            }
            "x²" -> basicExpression.value = current + "^2"
            "x³" -> basicExpression.value = current + "^3"
            "√" -> basicExpression.value = current + "sqrt("
            "sin", "cos", "tan", "cot", "sec", "cosec", "arcsin", "arccos", "arctan", "ln", "log", "abs" -> {
                basicExpression.value = current + "$token("
            }
            "10^x" -> basicExpression.value = current + "10^"
            "e^x" -> basicExpression.value = current + "e^"
            "n!" -> {
                val eval = MathEvaluator.evaluate(current)
                if (!eval.isNaN()) {
                    val factVal = MathEvaluator.factorial(eval)
                    basicExpression.value = formatDouble(factVal)
                }
            }
            else -> {
                basicExpression.value = current + token
            }
        }
    }

    // --- Engineering Base Conversion and Bitwise Logic ---
    fun onEngInput(token: String) {
        val current = engExpression.value
        when (token) {
            "AC" -> {
                engExpression.value = ""
                engResultDec.value = "0"
                engResultHex.value = "0"
                engResultOct.value = "0"
                engResultBin.value = "0"
            }
            "DEL" -> {
                if (current.isNotEmpty()) engExpression.value = current.dropLast(1)
                updateEngResult()
            }
            "AND", "OR", "XOR", "NOT", "<<", ">>" -> {
                engExpression.value = current + " " + token + " "
            }
            "=" -> {
                updateEngResult()
                addCalculationToHistory(engExpression.value, "DEC: ${engResultDec.value}", "Engineering")
            }
            else -> {
                engExpression.value = current + token
                updateEngResult()
            }
        }
    }

    private fun updateEngResult() {
        val expr = engExpression.value.trim()
        if (expr.isEmpty()) return

        try {
            // Find bitwise operators
            val regex = "\\s+".toRegex()
            val tokens = expr.split(regex)
            if (tokens.size == 3) {
                val base = when (engBase.value) {
                    NumberBase.HEX -> 16
                    NumberBase.DEC -> 10
                    NumberBase.OCT -> 8
                    NumberBase.BIN -> 2
                }
                val op1 = tokens[0].toLongOrNull(base) ?: 0L
                val op = tokens[1]
                val op2 = tokens[2].toLongOrNull(base) ?: 0L

                val resultNum = when (op) {
                    "AND" -> op1 and op2
                    "OR" -> op1 or op2
                    "XOR" -> op1 xor op2
                    "<<" -> op1 shl op2.toInt()
                    ">>" -> op1 shr op2.toInt()
                    else -> 0L
                }
                updateAllBases(resultNum)
            } else if (tokens.size == 2 && tokens[0] == "NOT") {
                val base = when (engBase.value) {
                    NumberBase.HEX -> 16
                    NumberBase.DEC -> 10
                    NumberBase.OCT -> 8
                    NumberBase.BIN -> 2
                }
                val op1 = tokens[1].toLongOrNull(base) ?: 0L
                updateAllBases(op1.inv())
            } else {
                // Just parse single number
                val base = when (engBase.value) {
                    NumberBase.HEX -> 16
                    NumberBase.DEC -> 10
                    NumberBase.OCT -> 8
                    NumberBase.BIN -> 2
                }
                val value = expr.toLongOrNull(base)
                if (value != null) {
                    updateAllBases(value)
                }
            }
        } catch (e: Exception) {
            // ignore parsing during typing
        }
    }

    private fun updateAllBases(value: Long) {
        engResultDec.value = value.toString(10)
        engResultHex.value = value.toString(16).uppercase()
        engResultOct.value = value.toString(8)
        engResultBin.value = value.toString(2)
    }

    // --- Statistics Logic ---
    fun addStatNumber() {
        val text = statInput.value.trim()
        if (text.isEmpty()) return
        val value = text.toDoubleOrNull()
        if (value != null) {
            statNumbers.value = statNumbers.value + value
            statInput.value = ""
            calculateStats()
        }
    }

    fun removeStatNumber(index: Int) {
        val current = statNumbers.value.toMutableList()
        current.removeAt(index)
        statNumbers.value = current
        calculateStats()
    }

    fun clearStats() {
        statNumbers.value = emptyList()
        statResults.value = emptyMap()
    }

    private fun calculateStats() {
        val list = statNumbers.value
        if (list.isEmpty()) {
            statResults.value = emptyMap()
            return
        }

        val n = list.size
        val mean = list.average()
        val sorted = list.sorted()
        val median = if (n % 2 == 0) {
            (sorted[n / 2 - 1] + sorted[n / 2]) / 2.0
        } else {
            sorted[n / 2]
        }

        // Mode
        val frequencies = list.groupingBy { it }.eachCount()
        val maxFreq = frequencies.values.maxOrNull() ?: 0
        val mode = if (maxFreq > 1) {
            frequencies.filter { it.value == maxFreq }.keys.joinToString(", ") { formatDouble(it) }
        } else {
            "No repeating mode"
        }

        // Variance & SD
        val varianceSum = list.fold(0.0) { accumulator, next -> accumulator + (next - mean).pow(2.0) }
        val variance = if (n > 1) varianceSum / (n - 1) else 0.0
        val sd = sqrt(variance)

        // Combinations & Permutations helper simulation values
        val combination = if (n >= 2) {
            val nVal = n.toDouble()
            val rVal = 2.0
            MathEvaluator.factorial(nVal) / (MathEvaluator.factorial(rVal) * MathEvaluator.factorial(nVal - rVal))
        } else 1.0

        statResults.value = mapOf(
            "Count (N)" to n.toString(),
            "Mean" to formatDouble(mean),
            "Median" to formatDouble(median),
            "Mode" to mode,
            "Variance" to formatDouble(variance),
            "Std Deviation" to formatDouble(sd),
            "nCr (r=2)" to combination.toInt().toString()
        )
    }

    // --- Financial Logic ---
    fun calculateEmi() {
        val p = emiPrincipal.value.toDoubleOrNull() ?: 100000.0
        val r = emiRate.value.toDoubleOrNull() ?: 8.5
        val n = emiTenure.value.toDoubleOrNull() ?: 12.0

        val monthlyRate = r / (12 * 100)
        val emiValue = (p * monthlyRate * (1 + monthlyRate).pow(n)) / ((1 + monthlyRate).pow(n) - 1)
        val totalPayment = emiValue * n
        val totalInterest = totalPayment - p

        emiResult.value = mapOf(
            "Monthly EMI" to "$" + formatDouble(emiValue),
            "Total Interest" to "$" + formatDouble(totalInterest),
            "Total Payment" to "$" + formatDouble(totalPayment)
        )
    }

    fun calculateSip() {
        val p = sipMonthly.value.toDoubleOrNull() ?: 5000.0
        val r = sipRate.value.toDoubleOrNull() ?: 12.0
        val y = sipYears.value.toDoubleOrNull() ?: 10.0

        val n = y * 12
        val i = r / (12 * 100)
        val wealthVal = p * (((1 + i).pow(n) - 1) / i) * (1 + i)
        val invested = p * n
        val estReturns = wealthVal - invested

        sipResult.value = mapOf(
            "Invested Amount" to "$" + formatDouble(invested),
            "Est. Returns" to "$" + formatDouble(estReturns),
            "Total Value" to "$" + formatDouble(wealthVal)
        )
    }

    fun calculateInterest() {
        val p = interestPrincipal.value.toDoubleOrNull() ?: 10000.0
        val r = interestRate.value.toDoubleOrNull() ?: 6.0
        val t = interestTime.value.toDoubleOrNull() ?: 5.0

        // Simple Interest
        val simpleI = (p * r * t) / 100.0
        val simpleTotal = p + simpleI

        // Compound Interest (compounded annually)
        val compoundTotal = p * (1 + r / 100.0).pow(t)
        val compoundI = compoundTotal - p

        interestResult.value = mapOf(
            "Simple Interest" to "$" + formatDouble(simpleI),
            "Simple Total" to "$" + formatDouble(simpleTotal),
            "Compound Interest" to "$" + formatDouble(compoundI),
            "Compound Total" to "$" + formatDouble(compoundTotal)
        )
    }

    fun calculateGst() {
        val amount = gstAmount.value.toDoubleOrNull() ?: 1000.0
        val ratePercent = gstRate.value.toDoubleOrNull() ?: 18.0

        val tax = (amount * ratePercent) / 100.0
        val netTotal = amount + tax

        gstResult.value = mapOf(
            "Central GST (CGST @ ${ratePercent/2}%)" to "$" + formatDouble(tax / 2),
            "State GST (SGST @ ${ratePercent/2}%)" to "$" + formatDouble(tax / 2),
            "Total GST" to "$" + formatDouble(tax),
            "Gross Total Price" to "$" + formatDouble(netTotal)
        )
    }

    // --- Unit Converter Logic ---
    fun updateUnitConversion() {
        val cat = unitCategory.value
        val value = unitInputValue.value.toDoubleOrNull() ?: 1.0

        if (unitFrom.value.isEmpty() || unitTo.value.isEmpty()) {
            setupDefaultUnits(cat)
        }

        val resultValue = performUnitConversion(cat, value, unitFrom.value, unitTo.value)
        unitOutputValue.value = formatDouble(resultValue)
    }

    private fun setupDefaultUnits(category: String) {
        when (category) {
            "Length" -> { unitFrom.value = "m"; unitTo.value = "km" }
            "Weight" -> { unitFrom.value = "kg"; unitTo.value = "lb" }
            "Temperature" -> { unitFrom.value = "°C"; unitTo.value = "°F" }
            "Area" -> { unitFrom.value = "m²"; unitTo.value = "hectare" }
            "Volume" -> { unitFrom.value = "liters"; unitTo.value = "ml" }
            "Time" -> { unitFrom.value = "hrs"; unitTo.value = "mins" }
            "Speed" -> { unitFrom.value = "m/s"; unitTo.value = "km/h" }
            "Data Storage" -> { unitFrom.value = "GB"; unitTo.value = "MB" }
            "Energy" -> { unitFrom.value = "Joules"; unitTo.value = "Calories" }
            "Pressure" -> { unitFrom.value = "Pascal"; unitTo.value = "Bar" }
        }
    }

    private fun performUnitConversion(cat: String, value: Double, from: String, to: String): Double {
        if (from == to) return value
        return when (cat) {
            "Length" -> {
                val meters = when (from) {
                    "mm" -> value / 1000.0
                    "cm" -> value / 100.0
                    "m" -> value
                    "km" -> value * 1000.0
                    "inches" -> value * 0.0254
                    "feet" -> value * 0.3048
                    else -> value
                }
                when (to) {
                    "mm" -> meters * 1000.0
                    "cm" -> meters * 100.0
                    "m" -> meters
                    "km" -> meters / 1000.0
                    "inches" -> meters / 0.0254
                    "feet" -> meters / 0.3048
                    else -> meters
                }
            }
            "Weight" -> {
                val kg = when (from) {
                    "grams" -> value / 1000.0
                    "kg" -> value
                    "lb" -> value * 0.453592
                    "ounces" -> value * 0.0283495
                    else -> value
                }
                when (to) {
                    "grams" -> kg * 1000.0
                    "kg" -> kg
                    "lb" -> kg / 0.453592
                    "ounces" -> kg / 0.0283495
                    else -> kg
                }
            }
            "Temperature" -> {
                val celsius = when (from) {
                    "°C" -> value
                    "°F" -> (value - 32) * 5.0 / 9.0
                    "K" -> value - 273.15
                    else -> value
                }
                when (to) {
                    "°C" -> celsius
                    "°F" -> celsius * 9.0 / 5.0 + 32
                    "K" -> celsius + 273.15
                    else -> celsius
                }
            }
            "Area" -> {
                val sqMeters = when (from) {
                    "m²" -> value
                    "km²" -> value * 1000000.0
                    "hectare" -> value * 10000.0
                    "acres" -> value * 4046.86
                    else -> value
                }
                when (to) {
                    "m²" -> sqMeters
                    "km²" -> sqMeters / 1000000.0
                    "hectare" -> sqMeters / 10000.0
                    "acres" -> sqMeters / 4046.86
                    else -> sqMeters
                }
            }
            "Volume" -> {
                val liters = when (from) {
                    "ml" -> value / 1000.0
                    "liters" -> value
                    "gallons" -> value * 3.78541
                    else -> value
                }
                when (to) {
                    "ml" -> liters * 1000.0
                    "liters" -> liters
                    "gallons" -> liters / 3.78541
                    else -> liters
                }
            }
            else -> value * 1.0 // fallback
        }
    }

    // --- Advanced Algebra Logic ---
    fun calculateQuadratic() {
        val a = quadA.value.toDoubleOrNull() ?: 1.0
        val b = quadB.value.toDoubleOrNull() ?: -5.0
        val c = quadC.value.toDoubleOrNull() ?: 6.0

        if (a == 0.0) {
            quadResult.value = "Value of 'a' cannot be 0. Solve as simple linear equation instead."
            return
        }

        val discriminant = b.pow(2.0) - 4 * a * c
        if (discriminant > 0) {
            val r1 = (-b + sqrt(discriminant)) / (2 * a)
            val r2 = (-b - sqrt(discriminant)) / (2 * a)
            quadResult.value = "Roots are Real & Different:\n\nRoot 1 (x₁) = ${formatDouble(r1)}\nRoot 2 (x₂) = ${formatDouble(r2)}\nVertex: x_v = ${formatDouble(-b/(2*a))}"
        } else if (discriminant == 0.0) {
            val r = -b / (2 * a)
            quadResult.value = "Roots are Real & Identical:\n\nRoot (x) = ${formatDouble(r)}"
        } else {
            val realPart = -b / (2 * a)
            val imaginaryPart = sqrt(-discriminant) / (2 * a)
            quadResult.value = "Roots are Complex & Conjugate:\n\nx₁ = ${formatDouble(realPart)} + ${formatDouble(imaginaryPart)}i\nx₂ = ${formatDouble(realPart)} - ${formatDouble(imaginaryPart)}i"
        }
    }

    fun calculateLinear() {
        val a = linA.value.toDoubleOrNull() ?: 2.0
        val b = linB.value.toDoubleOrNull() ?: 4.0
        val c = linC.value.toDoubleOrNull() ?: 10.0

        if (a == 0.0) {
            if (b == c) {
                linResult.value = "Infinite Solutions (Identity)"
            } else {
                linResult.value = "No Solution (Contradiction)"
            }
            return
        }
        val x = (c - b) / a
        linResult.value = "Single Variable Equation:\n\n$a * x + $b = $c\n$a * x = ${c - b}\n\nx = ${formatDouble(x)}"
    }

    fun updateMatrixCell(index: Int, valStr: String) {
        val current = matrixData.value.toMutableList()
        if (index in current.indices) {
            current[index] = valStr
            matrixData.value = current
            calculateMatrix()
        }
    }

    fun calculateMatrix() {
        val size = matrixSize.value
        val data = matrixData.value.map { it.toDoubleOrNull() ?: 0.0 }

        if (size == 2) {
            val m00 = data[0]; val m01 = data[1]
            val m10 = data[3]; val m11 = data[4]

            // Determinant
            val det = m00 * m11 - m01 * m10
            var invStr = "Inverse matrix does not exist (Determinant = 0)"
            if (det != 0.0) {
                val inv00 = m11 / det
                val inv01 = -m01 / det
                val inv10 = -m10 / det
                val inv11 = m00 / det
                invStr = "[${formatDouble(inv00)}  ${formatDouble(inv01)}]\n[${formatDouble(inv10)}  ${formatDouble(inv11)}]"
            }

            // Eigenvalues estimation: solve characteristic equation lambda^2 - Trace*lambda + Det = 0
            val trace = m00 + m11
            val eigDisc = trace.pow(2.0) - 4 * det
            val eigStr = if (eigDisc >= 0) {
                val e1 = (trace + sqrt(eigDisc)) / 2.0
                val e2 = (trace - sqrt(eigDisc)) / 2.0
                "e₁ = ${formatDouble(e1)}, e₂ = ${formatDouble(e2)}"
            } else {
                val real = trace / 2.0
                val imag = sqrt(-eigDisc) / 2.0
                "e = ${formatDouble(real)} ± ${formatDouble(imag)}i"
            }

            matrixResult.value = mapOf(
                "Determinant" to formatDouble(det),
                "Inverse Matrix" to invStr,
                "Eigenvalues" to eigStr
            )
        } else {
            // 3x3 Matrices Determinant estimation
            val m00 = data[0]; val m01 = data[1]; val m02 = data[2]
            val m10 = data[3]; val m11 = data[4]; val m12 = data[5]
            val m20 = data[6]; val m21 = data[7]; val m22 = data[8]

            val det = m00 * (m11 * m22 - m12 * m21) - m01 * (m10 * m22 - m12 * m20) + m02 * (m10 * m21 - m11 * m20)
            matrixResult.value = mapOf(
                "Determinant" to formatDouble(det),
                "Inverse Matrix" to "Calculatable in Pro premium mode",
                "Eigenvalues" to "Trace = ${formatDouble(m00 + m11 + m22)}"
            )
        }
    }

    // --- Calculus Solver Logic ---
    fun calculateCalculus() {
        val expr = calcExpression.value
        val x0 = calcX0.value.toDoubleOrNull() ?: 2.0
        val a = calcIntA.value.toDoubleOrNull() ?: 0.0
        val b = calcIntB.value.toDoubleOrNull() ?: 3.0

        // Numerical derivative logic using symmetric difference formula
        val h = 1e-5
        val fPlush = evaluateFuncAt(expr, x0 + h)
        val fMinush = evaluateFuncAt(expr, x0 - h)
        val derivative = if (!fPlush.isNaN() && !fMinush.isNaN()) {
            (fPlush - fMinush) / (2 * h)
        } else {
            Double.NaN
        }

        // Definite integration using Simpson's rule (N = 100 intervals)
        val n = 100
        val step = (b - a) / n
        var simpsonSum = evaluateFuncAt(expr, a) + evaluateFuncAt(expr, b)
        for (i in 1 until n) {
            val xi = a + i * step
            val weight = if (i % 2 == 0) 2 else 4
            simpsonSum += weight * evaluateFuncAt(expr, xi)
        }
        val integral = (step / 3.0) * simpsonSum

        calcResult.value = mapOf(
            "Derivative dy/dx at x = $x0" to if (derivative.isNaN()) "Error/Not differentiable" else formatDouble(derivative),
            "Definite Integral over [$a, $b]" to if (integral.isNaN() || integral.isInfinite()) "Unstable/Diverges" else formatDouble(integral),
            "Laplace Formula Used" to "L{f(t)} = ∫ e^(-st) * f(t) dt",
            "Fourier expansion formula" to "f(x) ≈ a₀/2 + ∑(a_n*cos(nx) + b_n*sin(nx))"
        )
    }

    private fun evaluateFuncAt(expression: String, xVal: Double): Double {
        // Substitute x with the actual coordinate string
        val subExp = expression.replace("x", "($xVal)")
        return MathEvaluator.evaluate(subExp)
    }

    // --- AI Solver Chat Logic ---
    fun sendAiMessage() {
        val message = aiInputText.value.trim()
        if (message.isEmpty()) return

        val currentChat = chatMessages.value.toMutableList()
        currentChat.add(ChatMessage("user", message))
        chatMessages.value = currentChat
        aiInputText.value = ""
        aiIsLoading.value = true

        viewModelScope.launch {
            try {
                val response = GeminiService.solveMath(message)
                val updatedChat = chatMessages.value.toMutableList()
                updatedChat.add(ChatMessage("assistant", response))
                chatMessages.value = updatedChat
            } catch (e: Exception) {
                val updatedChat = chatMessages.value.toMutableList()
                updatedChat.add(ChatMessage("assistant", "AI failed to respond: ${e.message}"))
                chatMessages.value = updatedChat
            } finally {
                aiIsLoading.value = false
            }
        }
    }

    private fun formatDouble(value: Double): String {
        if (value.isNaN()) return "Error"
        if (value.isInfinite()) return if (value > 0) "Infinity" else "-Infinity"
        val formatVal = (value * 100000.0).roundToLong() / 100000.0
        return if (formatVal % 1.0 == 0.0) formatVal.toLong().toString() else formatVal.toString()
    }
}

data class ChatMessage(
    val sender: String, // "user" or "assistant"
    val text: String,
    val id: Long = System.currentTimeMillis()
)
