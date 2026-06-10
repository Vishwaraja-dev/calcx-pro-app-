package com.example

import android.os.Bundle
import android.speech.RecognizerIntent
import android.content.Intent
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.math.MathEvaluator
import com.example.ui.CalculatorMode
import com.example.ui.CalculatorViewModel
import com.example.ui.ChatMessage
import com.example.ui.NumberBase
import com.example.ui.theme.*
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: CalculatorViewModel = viewModel()
            val isDark by viewModel.isDarkMode.collectAsState()

            MyApplicationTheme(darkTheme = isDark) {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold")
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        CalcXProApp(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
fun CalcXProApp(viewModel: CalculatorViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark by viewModel.isDarkMode.collectAsState()
    val currentMode by viewModel.currentMode.collectAsState()

    var showHistoryDialog by remember { mutableStateOf(false) }

    // Dynamic particle coordinates simulation for futuristic backdrop animation
    val infiniteTransition = rememberInfiniteTransition(label = "particles")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(8000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    // Base background with micro particles and ambient mesh glows
    val bgGradient = if (isDark) {
        Brush.verticalGradient(listOf(CyberDarkBg, Color(0xFF151828)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFF1F5F9), Color.White))
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgGradient)
            .drawBehind {
                // Ambient glows depending on selected mode color theme
                val color = when (currentMode) {
                    CalculatorMode.BASIC -> GoogleBlue
                    CalculatorMode.SCIENTIFIC -> GoogleGreen
                    CalculatorMode.FINANCIAL -> GoogleYellow
                    CalculatorMode.AI_SOLVER -> GoogleRed
                    else -> GoogleBlue
                }
                drawCircle(
                    color = color.copy(alpha = 0.15f),
                    radius = size.minDimension * 0.45f,
                    center = Offset(size.width * 0.2f, size.height * 0.25f)
                )
                drawCircle(
                    color = GoogleGreen.copy(alpha = 0.11f),
                    radius = size.minDimension * 0.4f,
                    center = Offset(size.width * 0.8f, size.height * 0.75f)
                )

                // Render dynamic floating wave lines
                val path = Path()
                val midY = size.height * 0.85f
                path.moveTo(0f, midY)
                for (x in 0..size.width.toInt() step 20) {
                    val angle = (x.toFloat() / size.width) * 4 * PI + waveOffset
                    val y = midY + sin(angle).toFloat() * 25f
                    path.lineTo(x.toFloat(), y)
                }
                drawPath(
                    path = path,
                    color = color.copy(alpha = 0.12f),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
    ) {
        // Adaptive Responsive Layout based on Window Size configuration (compact vs expanded)
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isTablet = maxWidth >= 600.dp
            
            if (isTablet) {
                // Linear 2 Column/Row structure for tablets
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left Column Permanent Rail Navigation Side Frame
                    Column(
                        modifier = Modifier
                            .width(180.dp)
                            .fillMaxHeight()
                            .background(if (isDark) CyberDarkSurface.copy(alpha = 0.85f) else Color(0xFFF1F5F9))
                            .drawBehind {
                                val col = if (isDark) CyberDarkBorder else Color(0xFFE2E8F0)
                                drawLine(
                                    color = col,
                                    start = Offset(size.width, 0f),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            .padding(vertical = 16.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SurfaceBranding()
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(CalculatorMode.values()) { mode ->
                                SidebarNavItem(
                                    mode = mode,
                                    isSelected = currentMode == mode,
                                    isDark = isDark,
                                    onClick = { viewModel.currentMode.value = mode }
                                )
                            }
                        }

                        Divider(color = if (isDark) CyberDarkBorder else Color(0xFFE2E8F0), thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(12.dp))
                        UtilityBar(
                            isDark = isDark,
                            onThemeToggle = { viewModel.isDarkMode.value = !isDark },
                            onHistoryToggle = { showHistoryDialog = true }
                        )
                    }

                    // Main calculator operation panel
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(16.dp)
                    ) {
                        ModeHeader(
                            title = currentMode.title,
                            description = getModeDescription(currentMode),
                            isDark = isDark
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            CalculatorDisplay(mode = currentMode, viewModel = viewModel, isDark = isDark)
                        }
                    }
                }
            } else {
                // Mobile layout with top header card, horizontal swipe tabs, and bottom controls
                Column(modifier = Modifier.fillMaxSize()) {
                    // Title Header Card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isDark) CyberDarkSurface.copy(alpha = 0.70f) else Color.White.copy(alpha = 0.80f))
                            .drawBehind {
                                val col = if (isDark) CyberDarkBorder else Color(0xFFF1F5F9)
                                drawLine(
                                    color = col,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SurfaceBranding()
                        
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            IconButton(
                                onClick = { showHistoryDialog = true },
                                modifier = Modifier.testTag("history_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = "History",
                                    tint = if (isDark) Color.White else Color(0xFF334155)
                                )
                            }
                            IconButton(onClick = { viewModel.isDarkMode.value = !isDark }) {
                                Icon(
                                    imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Theme",
                                    tint = if (isDark) GoogleYellow else Color(0xFF334155)
                                )
                            }
                        }
                    }

                    // Mode Selection Swipe Chips
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(CalculatorMode.values()) { mode ->
                            val isSelected = currentMode == mode
                            val chipBg = if (isSelected) {
                                if (isDark) Color(0x3B4285F4) else Color(0x1F4285F4)
                            } else {
                                if (isDark) Color(0x19FFFFFF) else Color(0x0A000000)
                            }
                            val chipText = if (isSelected) GoogleBlue else (if (isDark) Color.LightGray else Color(0xFF475569))
                            val chipBorder = if (isSelected) GoogleBlue.copy(alpha = 0.4f) else (if (isDark) Color(0x15FFFFFF) else Color(0xFFE2E8F0))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(chipBg)
                                    .border(1.dp, chipBorder, RoundedCornerShape(16.dp))
                                    .clickable { viewModel.currentMode.value = mode }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = mode.title,
                                    color = chipText,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    // Main View Content Frame
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(bottom = 8.dp, start = 8.dp, end = 8.dp)
                    ) {
                        CalculatorDisplay(mode = currentMode, viewModel = viewModel, isDark = isDark)
                    }
                }
            }
        }

        // Calculation History Overlay dialog
        if (showHistoryDialog) {
            CalculationHistoryDialog(
                viewModel = viewModel,
                isDark = isDark,
                onDismiss = { showHistoryDialog = false }
            )
        }
    }
}

@Composable
fun SurfaceBranding() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Brush.linearGradient(listOf(GoogleBlue, GoogleGreen)))
                .padding(2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("X", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Black)
        }
        Column {
            Text(
                "CalcX Pro",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = GoogleBlue
            )
            Text(
                "FUTURE CALC",
                fontSize = 8.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.SemiBold,
                color = GoogleGreen
            )
        }
    }
}

@Composable
fun SidebarNavItem(
    mode: CalculatorMode,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val bg = if (isSelected) {
        Brush.horizontalGradient(listOf(GoogleBlue.copy(alpha = 0.15f), Color.Transparent))
    } else {
        Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
    }
    val textColor = if (isSelected) GoogleBlue else (if (isDark) Color.LightGray else Color(0xFF475569))
    val fontW = if (isSelected) FontWeight.Bold else FontWeight.Medium

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = getModeIcon(mode),
            contentDescription = mode.title,
            tint = if (isSelected) GoogleBlue else (if (isDark) Color.Gray else Color(0xFF64748B)),
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = mode.title,
            fontSize = 13.sp,
            fontWeight = fontW,
            color = textColor,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
}

@Composable
fun UtilityBar(
    isDark: Boolean,
    onThemeToggle: () -> Unit,
    onHistoryToggle: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onThemeToggle) {
            Icon(
                imageVector = if (isDark) Icons.Default.LightMode else Icons.Default.DarkMode,
                contentDescription = "Toggle Theme",
                tint = if (isDark) GoogleYellow else Color(0xFF475569)
            )
        }
        IconButton(onClick = onHistoryToggle) {
            Icon(
                imageVector = Icons.Default.History,
                contentDescription = "Calculation History",
                tint = if (isDark) Color.White else Color(0xFF475569)
            )
        }
    }
}

@Composable
fun ModeHeader(title: String, description: String, isDark: Boolean) {
    Column {
        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDark) Color.White else Color(0xFF1E293B)
        )
        Text(
            text = description,
            fontSize = 11.sp,
            color = if (isDark) Color.Gray else Color(0xFF64748B)
        )
    }
}

// Global mappings of modes to appropriate icons
fun getModeIcon(mode: CalculatorMode): ImageVector {
    return when (mode) {
        CalculatorMode.BASIC -> Icons.Default.Calculate
        CalculatorMode.SCIENTIFIC -> Icons.Default.Science
        CalculatorMode.ENGINEERING -> Icons.Default.SettingsAccessibility
        CalculatorMode.STATISTICS -> Icons.Default.SignalCellularAlt
        CalculatorMode.FINANCIAL -> Icons.Default.MonetizationOn
        CalculatorMode.UNIT_CONVERTER -> Icons.Default.SwapHoriz
        CalculatorMode.ALGEBRA -> Icons.Default.Functions
        CalculatorMode.CALCULUS -> Icons.Default.Timeline
        CalculatorMode.GRAPH -> Icons.Default.AutoGraph
        CalculatorMode.AI_SOLVER -> Icons.Default.AutoAwesome
    }
}

fun getModeDescription(mode: CalculatorMode): String {
    return when (mode) {
        CalculatorMode.BASIC -> "Standard calculations with memory variables"
        CalculatorMode.SCIENTIFIC -> "Trigonometrics, exponentials and roots solver"
        CalculatorMode.ENGINEERING -> "Hex, Oct, Dec & Binary bitwise operations"
        CalculatorMode.STATISTICS -> "Mean, median, SD and probability computations"
        CalculatorMode.FINANCIAL -> "Loan inputs, Sip compounding, interest and dynamic GST"
        CalculatorMode.UNIT_CONVERTER -> "Instant dimensions scale converter logic"
        CalculatorMode.ALGEBRA -> "Matrices solver and linear/quadratic root systems"
        CalculatorMode.CALCULUS -> "Definite integral approximations and derivatives"
        CalculatorMode.GRAPH -> "Plot 2D dynamic waveforms or orbit 3D wireframe models"
        CalculatorMode.AI_SOLVER -> "Gemini AI math teacher and step solver assistant"
    }
}

@Composable
fun CalculatorDisplay(mode: CalculatorMode, viewModel: CalculatorViewModel, isDark: Boolean) {
    // Glassmorphism translucent aesthetic wrapper card custom styling with Frosted Glass specs
    val cardBg = if (isDark) Color(0x99121625) else Color(0xB3FFFFFF)
    val borderCol = if (isDark) Color(0x2BFFFFFF) else Color(0x80FFFFFF)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(28.dp))
            .background(cardBg)
            .border(1.dp, borderCol, RoundedCornerShape(28.dp))
            .padding(12.dp)
    ) {
        when (mode) {
            CalculatorMode.BASIC -> BasicSciLayout(viewModel = viewModel, isDark = isDark, isScientific = false)
            CalculatorMode.SCIENTIFIC -> BasicSciLayout(viewModel = viewModel, isDark = isDark, isScientific = true)
            CalculatorMode.ENGINEERING -> EngineeringLayout(viewModel = viewModel, isDark = isDark)
            CalculatorMode.STATISTICS -> StatisticsLayout(viewModel = viewModel, isDark = isDark)
            CalculatorMode.FINANCIAL -> FinancialLayout(viewModel = viewModel, isDark = isDark)
            CalculatorMode.UNIT_CONVERTER -> UnitConverterLayout(viewModel = viewModel, isDark = isDark)
            CalculatorMode.ALGEBRA -> AlgebraLayout(viewModel = viewModel, isDark = isDark)
            CalculatorMode.CALCULUS -> CalculusLayout(viewModel = viewModel, isDark = isDark)
            CalculatorMode.GRAPH -> GraphLayout(viewModel = viewModel, isDark = isDark)
            CalculatorMode.AI_SOLVER -> AiSolverLayout(viewModel = viewModel, isDark = isDark)
        }
    }
}

// ------ 1 & 2. BASIC AND SCIENTIFIC LAYOUT -------
@Composable
fun BasicSciLayout(viewModel: CalculatorViewModel, isDark: Boolean, isScientific: Boolean) {
    val expression by viewModel.basicExpression.collectAsState()
    val resultText by viewModel.basicResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Output result block with premium Frosted Glass minimalist styling
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.3f)
                .background(if (isDark) Color(0x22000000) else Color(0x0A000000), RoundedCornerShape(20.dp))
                .border(
                    width = 1.dp,
                    color = if (isDark) Color(0x1BFFFFFF) else Color(0x13000000),
                    shape = RoundedCornerShape(20.dp)
                )
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = expression.ifEmpty { "Enter expression" },
                fontSize = if (expression.length > 20) 15.sp else 18.sp,
                fontWeight = FontWeight.Medium,
                color = if (isDark) Color.White.copy(alpha = 0.5f) else Color(0xFF64748B),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = resultText,
                fontSize = if (resultText.length > 12) 34.sp else 44.sp,
                fontWeight = FontWeight.Light,
                color = if (resultText == "Error") GoogleRed else (if (isDark) Color.White else Color(0xFF0F172A)),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("calculator_result")
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .width(44.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(1.5.dp))
                    .background(GoogleBlue)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Premium calculation keypad layout
        val basicKeys = listOf(
            listOf("AC", "DEL", "M+", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("(", "0", ")", "=")
        )

        val scientificKeys = listOf(
            listOf("sin", "cos", "tan", "AC"),
            listOf("ln", "log", "√", "DEL"),
            listOf("x²", "x³", "^", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("(", "0", ")", "=")
        )

        val keys = if (isScientific) scientificKeys else basicKeys

        Column(
            modifier = Modifier.weight(3.5f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            for (row in keys) {
                Row(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    for (key in row) {
                        CalcButton(
                            text = key,
                            isDark = isDark,
                            onClick = { viewModel.onBasicInput(key) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CalcButton(
    text: String,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEqual = text == "="
    val isOperator = text in listOf("+", "-", "×", "÷", "−", "AND", "OR", "XOR", "NOT", "<<", ">>")
    val isClear = text in listOf("AC", "DEL")
    val isFunction = text in listOf("sin", "cos", "tan", "ln", "log", "√", "x²", "x³", "^")

    // Define colors according to the premium "Frosted Glass" design
    val bg: Brush
    val borderCol: Color
    val textColor: Color
    val cornerRad = if (isEqual) 28.dp else if (isFunction) 16.dp else 24.dp

    when {
        isEqual -> {
            bg = Brush.linearGradient(listOf(GoogleBlue, GoogleGreen))
            borderCol = Color.Transparent
            textColor = Color.White
        }
        isClear -> {
            // Soft tinted glass in light or dark theme
            bg = if (isDark) Brush.linearGradient(listOf(GoogleRed.copy(alpha = 0.20f), GoogleRed.copy(alpha = 0.15f)))
                 else Brush.linearGradient(listOf(GoogleRed.copy(alpha = 0.12f), GoogleRed.copy(alpha = 0.10f)))
            borderCol = if (isDark) GoogleRed.copy(alpha = 0.35f) else GoogleRed.copy(alpha = 0.15f)
            textColor = GoogleRed
        }
        isOperator -> {
            // Soft tinted blue glass in light or dark theme
            bg = if (isDark) Brush.linearGradient(listOf(GoogleBlue.copy(alpha = 0.20f), GoogleBlue.copy(alpha = 0.15f)))
                 else Brush.linearGradient(listOf(GoogleBlue.copy(alpha = 0.12f), GoogleBlue.copy(alpha = 0.10f)))
            borderCol = if (isDark) GoogleBlue.copy(alpha = 0.35f) else GoogleBlue.copy(alpha = 0.15f)
            textColor = GoogleBlue
        }
        isFunction -> {
            // Light slate glass style
            bg = if (isDark) Brush.linearGradient(listOf(Color(0x19FFFFFF), Color(0x14FFFFFF)))
                 else Brush.linearGradient(listOf(Color(0xFFF1F5F9), Color(0xFFE2E8F0)))
            borderCol = if (isDark) Color(0x1AFFFFFF) else Color(0xFFE2E8F0)
            textColor = if (isDark) Color(0xFFE2E8F0) else Color(0xFF475569)
        }
        else -> {
            // Numbers and brackets: Pure white with soft shadow/border in light theme, beautiful dark semi-translucent glass in dark theme
            bg = if (isDark) Brush.linearGradient(listOf(Color(0x26FFFFFF), Color(0x1AFFFFFF)))
                 else Brush.linearGradient(listOf(Color.White, Color.White))
            borderCol = if (isDark) Color(0x2BFFFFFF) else Color(0xFFE2E8F0)
            textColor = if (isDark) Color.White else Color(0xFF1E293B)
        }
    }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(cornerRad))
            .background(bg)
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = borderCol,
                shape = RoundedCornerShape(cornerRad)
            ),
        contentAlignment = Alignment.Center
    ) {
        val fontSize = if (text.length > 2) 13.sp else if (isEqual) 24.sp else 19.sp
        Text(
            text = text,
            color = textColor,
            fontSize = fontSize,
            fontWeight = if (isEqual || isOperator || isClear) FontWeight.Bold else FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif
        )
    }
}

// ------ 3. ENGINEERING CALCULATOR LAYOUT -------
@Composable
fun EngineeringLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val activeBase by viewModel.engBase.collectAsState()
    val expression by viewModel.engExpression.collectAsState()
    val decRes by viewModel.engResultDec.collectAsState()
    val hexRes by viewModel.engResultHex.collectAsState()
    val octRes by viewModel.engResultOct.collectAsState()
    val binRes by viewModel.engResultBin.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Multi-base status screen displays
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.8f)
                .background(if (isDark) Color(0x33000000) else Color(0x1F000000), RoundedCornerShape(12.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                "EXPR: $expression",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = if (isDark) Color.LightGray else Color.DarkGray
            )
            Divider(color = if (isDark) CyberDarkBorder else Color.LightGray, thickness = 0.5.dp)

            BaseResultRow("HEX", hexRes, activeBase == NumberBase.HEX, isDark) { viewModel.engBase.value = NumberBase.HEX }
            BaseResultRow("DEC", decRes, activeBase == NumberBase.DEC, isDark) { viewModel.engBase.value = NumberBase.DEC }
            BaseResultRow("OCT", octRes, activeBase == NumberBase.OCT, isDark) { viewModel.engBase.value = NumberBase.OCT }
            BaseResultRow("BIN", binRes, activeBase == NumberBase.BIN, isDark) { viewModel.engBase.value = NumberBase.BIN }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Keyboard setup for bitwise & base math values
        val opRow = listOf("AND", "OR", "XOR", "NOT")
        val lShiftRow = listOf("<<", ">>", "AC", "DEL")
        val numGrid = listOf(
            listOf("A", "B", "C", "D"),
            listOf("E", "F", "7", "8"),
            listOf("9", "4", "5", "6"),
            listOf("1", "2", "3", "=")
        )

        Column(modifier = Modifier.weight(3f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            // Logical operator row
            Row(modifier = Modifier.fillMaxWidth().weight(0.8f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (op in opRow) {
                    CalcButton(text = op, isDark = isDark, onClick = { viewModel.onEngInput(op) }, modifier = Modifier.weight(1f))
                }
            }
            // Logic Shift row
            Row(modifier = Modifier.fillMaxWidth().weight(0.8f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                for (op in lShiftRow) {
                    CalcButton(text = op, isDark = isDark, onClick = { viewModel.onEngInput(op) }, modifier = Modifier.weight(1f))
                }
            }

            // Numeric grid
            for (row in numGrid) {
                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (key in row) {
                        // Check if key is active according to the base rules
                        val isEnabled = isKeyEnabledForBase(key, activeBase)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .alpha(if (isEnabled) 1f else 0.25f)
                        ) {
                            CalcButton(
                                text = key,
                                isDark = isDark,
                                onClick = { if (isEnabled) viewModel.onEngInput(key) }
                            )
                        }
                    }
                }
            }
        }
    }
}

fun isKeyEnabledForBase(key: String, base: NumberBase): Boolean {
    if (key == "=" || key == "AC" || key == "DEL") return true
    return when (base) {
        NumberBase.BIN -> key in listOf("0", "1")
        NumberBase.OCT -> key in listOf("0", "1", "2", "3", "4", "5", "6", "7")
        NumberBase.DEC -> key in listOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")
        NumberBase.HEX -> true
    }
}

@Composable
fun BaseResultRow(baseLabel: String, valStr: String, isActive: Boolean, isDark: Boolean, onSelect: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(if (isActive) GoogleBlue.copy(alpha = 0.15f) else Color.Transparent)
            .clickable { onSelect() }
            .padding(vertical = 2.dp, horizontal = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            baseLabel,
            fontWeight = FontWeight.Bold,
            color = if (isActive) GoogleBlue else (if (isDark) Color.Gray else Color.DarkGray),
            fontSize = 11.sp
        )
        Text(
            valStr,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal,
            color = if (isActive) (if (isDark) Color.White else Color.Black) else Color.Gray,
            fontSize = 12.sp,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1
        )
    }
}

// ------ 4. STATISTICS LAYER CALCULATOR -------
@Composable
fun StatisticsLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val curVal by viewModel.statInput.collectAsState()
    val numbersList by viewModel.statNumbers.collectAsState()
    val resultsMap by viewModel.statResults.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = curVal,
                onValueChange = { viewModel.statInput.value = it },
                label = { Text("Input number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GoogleGreen,
                    unfocusedBorderColor = if (isDark) Color.DarkGray else Color.LightGray
                )
            )
            Button(
                onClick = { viewModel.addStatNumber() },
                colors = ButtonDefaults.buttonColors(containerColor = GoogleGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Add")
            }
            IconButton(onClick = { viewModel.clearStats() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Clear all", tint = GoogleRed)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Left Column: User's number pool list (scrollable chips layout)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .background(if (isDark) Color(0x19FFFFFF) else Color(0xCCF1F5F9), RoundedCornerShape(12.dp))
                    .border(1.dp, if (isDark) Color(0x15FFFFFF) else Color(0x40FFFFFF), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Text(
                     "Number pool (${numbersList.size})",
                     fontSize = 11.sp,
                     fontWeight = FontWeight.Bold,
                     color = GoogleGreen
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    itemsIndexed(numbersList) { idx, num ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isDark) Color.Black.copy(alpha = 0.2f) else Color.White, RoundedCornerShape(6.dp))
                                .padding(vertical = 4.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(num.toString(), fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = if (isDark) Color.White else Color.Black)
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Delete",
                                tint = GoogleRed,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { viewModel.removeStatNumber(idx) }
                            )
                        }
                    }
                }
            }

            // Right Column: Output calculated data list statistics
            Column(
                modifier = Modifier
                    .weight(1.2f)
                    .background(if (isDark) Color(0x19FFFFFF) else Color(0xCCF1F5F9), RoundedCornerShape(12.dp))
                    .border(1.dp, if (isDark) Color(0x15FFFFFF) else Color(0x40FFFFFF), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Text(
                     "Statistical output",
                     fontSize = 11.sp,
                     fontWeight = FontWeight.Bold,
                     color = GoogleBlue
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(resultsMap.toList()) { (metric, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(metric, fontSize = 11.sp, color = Color.Gray)
                            Text(value, fontSize = 11.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color.Black)
                        }
                        Divider(color = if (isDark) CyberDarkBorder else Color.LightGray, thickness = 0.3.dp)
                    }
                }
            }
        }
    }
}

// ------ 5. FINANCIAL CALCULATOR LAYOUT -------
@Composable
fun FinancialLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val activeFinMode by viewModel.finMode.collectAsState()

    val emiP by viewModel.emiPrincipal.collectAsState()
    val emiR by viewModel.emiRate.collectAsState()
    val emiN by viewModel.emiTenure.collectAsState()
    val emiRes by viewModel.emiResult.collectAsState()

    val sipM by viewModel.sipMonthly.collectAsState()
    val sipR by viewModel.sipRate.collectAsState()
    val sipY by viewModel.sipYears.collectAsState()
    val sipRes by viewModel.sipResult.collectAsState()

    val intP by viewModel.interestPrincipal.collectAsState()
    val intR by viewModel.interestRate.collectAsState()
    val intT by viewModel.interestTime.collectAsState()
    val intRes by viewModel.interestResult.collectAsState()

    val gstAmount by viewModel.gstAmount.collectAsState()
    val gstRate by viewModel.gstRate.collectAsState()
    val gstRes by viewModel.gstResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        // Toggle submenu bar
        LazyRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(listOf("EMI", "SIP", "Interest", "GST")) { m ->
                val active = activeFinMode == m
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) GoogleYellow else (if (isDark) CyberDarkSurface else Color(0xFFF1F5F9)))
                        .clickable { viewModel.finMode.value = m }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        m,
                        color = if (active) Color.Black else if (isDark) Color.White else Color.DarkGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Inputs form block
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                when (activeFinMode) {
                    "EMI" -> {
                        FinInputField("Principal ($)", emiP, isDark) { viewModel.emiPrincipal.value = it; viewModel.calculateEmi() }
                        FinInputField("Rate (% p.a.)", emiR, isDark) { viewModel.emiRate.value = it; viewModel.calculateEmi() }
                        FinInputField("Tenure (months)", emiN, isDark) { viewModel.emiTenure.value = it; viewModel.calculateEmi() }
                    }
                    "SIP" -> {
                        FinInputField("Monthly Invest ($)", sipM, isDark) { viewModel.sipMonthly.value = it; viewModel.calculateSip() }
                        FinInputField("Expected Rate (%)", sipR, isDark) { viewModel.sipRate.value = it; viewModel.calculateSip() }
                        FinInputField("Tenure (years)", sipY, isDark) { viewModel.sipYears.value = it; viewModel.calculateSip() }
                    }
                    "Interest" -> {
                        FinInputField("Principal ($)", intP, isDark) { viewModel.interestPrincipal.value = it; viewModel.calculateInterest() }
                        FinInputField("Rate (%)", intR, isDark) { viewModel.interestRate.value = it; viewModel.calculateInterest() }
                        FinInputField("Time (years)", intT, isDark) { viewModel.interestTime.value = it; viewModel.calculateInterest() }
                    }
                    "GST" -> {
                        FinInputField("Base Cost ($)", gstAmount, isDark) { viewModel.gstAmount.value = it; viewModel.calculateGst() }
                        FinInputField("GST Slabs (%)", gstRate, isDark) { viewModel.gstRate.value = it; viewModel.calculateGst() }
                    }
                }
            }

            // Calculations output block
            val currentRes = when (activeFinMode) {
                "EMI" -> emiRes
                "SIP" -> sipRes
                "Interest" -> intRes
                "GST" -> gstRes
                else -> emptyMap()
            }

            Column(
                modifier = Modifier
                    .weight(1.1f)
                    .fillMaxHeight()
                    .background(if (isDark) Color(0x19FFFFFF) else Color(0xCCF1F5F9), RoundedCornerShape(12.dp))
                    .border(1.dp, if (isDark) Color(0x15FFFFFF) else Color(0x40FFFFFF), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                Text("$activeFinMode report summary", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoogleYellow)
                Spacer(modifier = Modifier.height(10.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(currentRes.toList()) { (label, value) ->
                        Column {
                            Text(label, fontSize = 10.sp, color = Color.Gray)
                            Text(value, fontSize = 13.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color.Black)
                        }
                        Divider(color = if (isDark) CyberDarkBorder else Color.LightGray, thickness = 0.5.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun FinInputField(label: String, valStr: String, isDark: Boolean, onValChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 10.sp, color = Color.Gray)
        BasicTextField(
            value = valStr,
            onValueChange = onValChange,
            textStyle = LocalTextStyle.current.copy(
                color = if (isDark) Color.White else Color.Black,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp
            ),
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDark) CyberDarkSurface else Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                .padding(8.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
    }
}

// ------ 6. UNIT CONVERTER LAYOUT -------
@Composable
fun UnitConverterLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val activeCat by viewModel.unitCategory.collectAsState()
    val fromUnit by viewModel.unitFrom.collectAsState()
    val toUnit by viewModel.unitTo.collectAsState()
    val inpVal by viewModel.unitInputValue.collectAsState()
    val outVal by viewModel.unitOutputValue.collectAsState()

    val categories = listOf("Length", "Weight", "Temperature", "Area", "Volume")
    val unitsMap = mapOf(
        "Length" to listOf("mm", "cm", "m", "km", "inches", "feet"),
        "Weight" to listOf("grams", "kg", "lb", "ounces"),
        "Temperature" to listOf("°C", "°F", "K"),
        "Area" to listOf("m²", "km²", "hectare", "acres"),
        "Volume" to listOf("ml", "liters", "gallons")
    )

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            items(categories) { cat ->
                val active = activeCat == cat
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) GoogleGreen else (if (isDark) CyberDarkSurface else Color(0xFFF1F5F9)))
                        .clickable {
                            viewModel.unitCategory.value = cat
                            viewModel.unitFrom.value = ""
                            viewModel.unitTo.value = ""
                            viewModel.updateUnitConversion()
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        cat,
                        color = if (active) Color.White else if (isDark) Color.White else Color.DarkGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Source Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = inpVal,
                    onValueChange = { viewModel.unitInputValue.value = it; viewModel.updateUnitConversion() },
                    label = { Text("From value") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleGreen)
                )

                UnitDropdownSelector(
                    units = unitsMap[activeCat] ?: emptyList(),
                    selectedUnit = fromUnit,
                    isDark = isDark,
                    onSelect = { viewModel.unitFrom.value = it; viewModel.updateUnitConversion() },
                    modifier = Modifier.weight(0.8f)
                )
            }

            Icon(
                imageVector = Icons.Default.SwapVert,
                contentDescription = "Swap conversion values",
                tint = GoogleGreen,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.CenterHorizontally)
                    .clickable {
                        val temp = fromUnit
                        viewModel.unitFrom.value = toUnit
                        viewModel.unitTo.value = temp
                        viewModel.updateUnitConversion()
                    }
            )

            // Target Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = outVal,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Result") },
                    modifier = Modifier.weight(1f),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleGreen)
                )

                UnitDropdownSelector(
                    units = unitsMap[activeCat] ?: emptyList(),
                    selectedUnit = toUnit,
                    isDark = isDark,
                    onSelect = { viewModel.unitTo.value = it; viewModel.updateUnitConversion() },
                    modifier = Modifier.weight(0.8f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitDropdownSelector(
    units: List<String>,
    selectedUnit: String,
    isDark: Boolean,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedUnit,
            onValueChange = {},
            readOnly = true,
            label = { Text("Unit") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleGreen)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            units.forEach { unit ->
                DropdownMenuItem(
                    text = { Text(unit) },
                    onClick = {
                        onSelect(unit)
                        expanded = false
                    }
                )
            }
        }
    }
}

// ------ 7. ADVANCED ALGEBRA LAYOUT -------
@Composable
fun AlgebraLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val activeType by viewModel.algebraType.collectAsState()

    val quadA by viewModel.quadA.collectAsState()
    val quadB by viewModel.quadB.collectAsState()
    val quadC by viewModel.quadC.collectAsState()
    val quadRes by viewModel.quadResult.collectAsState()

    val linA by viewModel.linA.collectAsState()
    val linB by viewModel.linB.collectAsState()
    val linC by viewModel.linC.collectAsState()
    val linRes by viewModel.linResult.collectAsState()

    val matSize by viewModel.matrixSize.collectAsState()
    val matData by viewModel.matrixData.collectAsState()
    val matRes by viewModel.matrixResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Quadratic", "Linear", "Matrix").forEach { type ->
                val active = activeType == type
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (active) GoogleBlue else (if (isDark) CyberDarkSurface else Color(0xFFF1F5F9)))
                        .clickable { viewModel.algebraType.value = type }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        type,
                        color = if (active) Color.White else if (isDark) Color.White else Color.DarkGray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        when (activeType) {
            "Quadratic" -> {
                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ax² + bx + c = 0", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoogleBlue)
                        FinInputField("Value a", quadA, isDark) { viewModel.quadA.value = it; viewModel.calculateQuadratic() }
                        FinInputField("Value b", quadB, isDark) { viewModel.quadB.value = it; viewModel.calculateQuadratic() }
                        FinInputField("Value c", quadC, isDark) { viewModel.quadC.value = it; viewModel.calculateQuadratic() }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .background(if (isDark) CyberDarkSurface else Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(quadRes, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = if (isDark) Color.White else Color.Black)
                    }
                }
            }
            "Linear" -> {
                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("ax + b = c", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GoogleBlue)
                        FinInputField("Value a", linA, isDark) { viewModel.linA.value = it; viewModel.calculateLinear() }
                        FinInputField("Value b", linB, isDark) { viewModel.linB.value = it; viewModel.calculateLinear() }
                        FinInputField("Value c", linC, isDark) { viewModel.linC.value = it; viewModel.calculateLinear() }
                    }
                    Box(
                        modifier = Modifier
                            .weight(1.2f)
                            .fillMaxHeight()
                            .background(if (isDark) CyberDarkSurface else Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                            .padding(10.dp)
                    ) {
                        Text(linRes, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = if (isDark) Color.White else Color.Black)
                    }
                }
            }
            "Matrix" -> {
                Column(modifier = Modifier.fillMaxSize().weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Size:", fontSize = 11.sp, color = Color.Gray)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(2, 3).forEach { size ->
                                val selected = matSize == size
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (selected) GoogleBlue else Color.Transparent)
                                        .clickable { viewModel.matrixSize.value = size; viewModel.calculateMatrix() }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        "${size}x$size",
                                        color = if (selected) Color.White else if (isDark) Color.White else Color.Black,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Matrix manual cells grid inputs
                        Column(modifier = Modifier.weight(1.1f)) {
                            val cells = if (matSize == 2) 4 else 9
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(matSize),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items((0 until cells).toList()) { idx ->
                                    BasicTextField(
                                        value = matData[idx],
                                        onValueChange = { viewModel.updateMatrixCell(idx, it) },
                                        textStyle = LocalTextStyle.current.copy(
                                            color = if (isDark) Color.White else Color.Black,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 11.sp,
                                            textAlign = TextAlign.Center
                                        ),
                                        modifier = Modifier
                                            .height(36.dp)
                                            .background(if (isDark) CyberDarkSurface else Color(0xFFE2E8F0), RoundedCornerShape(6.dp))
                                            .padding(top = 10.dp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                    )
                                }
                            }
                        }

                        // Matrix solution answers list
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (isDark) CyberDarkSurface else Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                                .padding(8.dp)
                        ) {
                            Text("Calculated results", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoogleBlue)
                            Spacer(modifier = Modifier.height(4.dp))
                            LazyColumn {
                                items(matRes.toList()) { (metric, value) ->
                                    Column {
                                        Text(metric, fontSize = 9.sp, color = Color.Gray)
                                        Text(value, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = if (isDark) Color.White else Color.Black)
                                    }
                                    Divider(color = if (isDark) CyberDarkBorder else Color.LightGray, thickness = 0.5.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ------ 8. CALCULUS SOLVER LAYOUT -------
@Composable
fun CalculusLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val expr by viewModel.calcExpression.collectAsState()
    val x0 by viewModel.calcX0.collectAsState()
    val intA by viewModel.calcIntA.collectAsState()
    val intB by viewModel.calcIntB.collectAsState()
    val calcRes by viewModel.calcResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = expr,
                onValueChange = { viewModel.calcExpression.value = it; viewModel.calculateCalculus() },
                label = { Text("Function f(x)") },
                modifier = Modifier.weight(1.3f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleBlue)
            )

            OutlinedTextField(
                value = x0,
                onValueChange = { viewModel.calcX0.value = it; viewModel.calculateCalculus() },
                label = { Text("Derivative x") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(0.7f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleBlue)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = intA,
                onValueChange = { viewModel.calcIntA.value = it; viewModel.calculateCalculus() },
                label = { Text("Lower limit a") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleBlue)
            )
            OutlinedTextField(
                value = intB,
                onValueChange = { viewModel.calcIntB.value = it; viewModel.calculateCalculus() },
                label = { Text("Upper limit b") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleBlue)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Calculus Report results card details
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(if (isDark) CyberDarkSurface else Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                .padding(10.dp)
        ) {
            Text("Calculated Calculus Solutions Matrix", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = GoogleBlue)
            Spacer(modifier = Modifier.height(6.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(calcRes.toList()) { (metric, value) ->
                    Column {
                        Text(metric, fontSize = 10.sp, color = Color.Gray)
                        Text(value, fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = if (isDark) Color.White else Color.Black)
                    }
                    Divider(color = if (isDark) CyberDarkBorder else Color.LightGray, thickness = 0.5.dp)
                }
            }
        }
    }
}

// ------ 9. GRAPHING CALCULATOR WITH 2D PLOTTER & rotatable 3D Surface CANVAS -------
@Composable
fun GraphLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val exprs by viewModel.graphFunctions.collectAsState()
    val zoomFactor by viewModel.graphZoom.collectAsState()

    var show3DMode by remember { mutableStateOf(false) }

    // 3D Orbiting Rotational Angles states
    var angleX by remember { mutableStateOf(45f) }
    var angleY by remember { mutableStateOf(30f) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Button(
                    onClick = { show3DMode = false },
                    colors = ButtonDefaults.buttonColors(containerColor = if (!show3DMode) GoogleBlue else Color.Gray),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("2D Functions", fontSize = 11.sp)
                }
                Button(
                    onClick = { show3DMode = true },
                    colors = ButtonDefaults.buttonColors(containerColor = if (show3DMode) GoogleBlue else Color.Gray),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("3D Projection", fontSize = 11.sp)
                }
            }

            // Interactive zooming controls
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = { viewModel.graphZoom.value = (zoomFactor + 5f).coerceAtMost(100f) }) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In", tint = GoogleBlue)
                }
                IconButton(onClick = { viewModel.graphZoom.value = (zoomFactor - 5f).coerceAtLeast(5f) }) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out", tint = GoogleBlue)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (!show3DMode) {
            // Render 2D mathematical functions using dynamic Canvas draw path loop
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isDark) Color.Black else Color(0xFFF1F5F9))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    val centerX = width / 2
                    val centerY = height / 2

                    // Draw coordinates axis grid lines
                    drawLine(color = Color.DarkGray, start = Offset(0f, centerY), end = Offset(width, centerY), strokeWidth = 1.dp.toPx())
                    drawLine(color = Color.DarkGray, start = Offset(centerX, 0f), end = Offset(centerX, height), strokeWidth = 1.dp.toPx())

                    // Draw Grid increments based on Zoom factor scale
                    val gridIncr = zoomFactor
                    var stepX = centerX
                    while (stepX < width) {
                        drawLine(color = Color.Gray.copy(alpha = 0.25f), start = Offset(stepX, 0f), end = Offset(stepX, height), strokeWidth = 0.5.dp.toPx())
                        stepX += gridIncr
                    }
                    stepX = centerX
                    while (stepX > 0) {
                        drawLine(color = Color.Gray.copy(alpha = 0.25f), start = Offset(stepX, 0f), end = Offset(stepX, height), strokeWidth = 0.5.dp.toPx())
                        stepX -= gridIncr
                    }

                    var stepY = centerY
                    while (stepY < height) {
                        drawLine(color = Color.Gray.copy(alpha = 0.25f), start = Offset(0f, stepY), end = Offset(width, stepY), strokeWidth = 0.5.dp.toPx())
                        stepY += gridIncr
                    }
                    stepY = centerY
                    while (stepY > 0) {
                        drawLine(color = Color.Gray.copy(alpha = 0.25f), start = Offset(0f, stepY), end = Offset(width, stepY), strokeWidth = 0.5.dp.toPx())
                        stepY -= gridIncr
                    }

                    // Render expressions paths
                    val colors = listOf(GoogleBlue, GoogleGreen, GoogleRed)
                    exprs.forEachIndexed { index, exp ->
                        val path = Path()
                        var firstPoint = true

                        for (screenX in 0..width.toInt() step 2) {
                            // Translate screen coordinates to algebraic math variables coordinate units
                            val mathX = (screenX - centerX) / zoomFactor
                            val subSec = exp.replace("x", "($mathX)")
                            val mathY = MathEvaluator.evaluate(subSec)

                            if (!mathY.isNaN() && !mathY.isInfinite()) {
                                // Translate mathematical coordinate back to screen pixels layout
                                val screenY = centerY - (mathY * zoomFactor)
                                if (screenY in 0f..height) {
                                    if (firstPoint) {
                                        path.moveTo(screenX.toFloat(), screenY.toFloat())
                                        firstPoint = false
                                    } else {
                                        path.lineTo(screenX.toFloat(), screenY.toFloat())
                                    }
                                }
                            }
                        }
                        drawPath(
                            path = path,
                            color = colors[index % colors.size],
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Inline functions input list
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                exprs.forEachIndexed { idx, expr ->
                    Row(
                        modifier = Modifier
                            .background(if (isDark) CyberDarkSurface else Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(if (idx==0) GoogleBlue else GoogleGreen))
                        Text(expr, fontSize = 10.sp, color = if (isDark) Color.White else Color.Black)
                    }
                }
            }

        } else {
            // Orbiting 3D surface plot projected beautifully to 2D
            Column(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isDark) Color.Black else Color(0xFFF1F5F9))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val width = size.width
                        val height = size.height
                        val centerX = width / 2
                        val centerY = height / 2

                        // Draw projected grid lines of rotating Saddle surface model: z = (x^2 - y^2) / 6
                        val radX = Math.toRadians(angleX.toDouble())
                        val radY = Math.toRadians(angleY.toDouble())

                        val sinX = sin(radX).toFloat()
                        val cosX = cos(radX).toFloat()
                        val sinY = sin(radY).toFloat()
                        val cosY = cos(radY).toFloat()

                        // Function 3D coordinates system projected loop
                        val linesCount = 14
                        for (i in -linesCount..linesCount) {
                            val u = i.toFloat() / linesCount * 4f // ranges from -4 to 4
                            val pathU = Path()
                            val pathV = Path()
                            var firstU = true
                            var firstV = true

                            for (j in -linesCount..linesCount) {
                                val v = j.toFloat() / linesCount * 4f

                                // Line 1: Constant U, vary V
                                val zU = (u.pow(2) - v.pow(2)) / 8.0f
                                // Transform 3D coordinates using standard isometric projections matrix
                                val x3dU = u * cosY - v * sinY
                                val y3dU = (u * sinY + v * cosY) * cosX - zU * sinX
                                val screenX_u = centerX + x3dU * zoomFactor * 1.5f
                                val screenY_u = centerY - y3dU * zoomFactor * 1.5f

                                if (screenX_u in 0f..width && screenY_u in 0f..height) {
                                    if (firstU) {
                                        pathU.moveTo(screenX_u, screenY_u)
                                        firstU = false
                                    } else {
                                        pathU.lineTo(screenX_u, screenY_u)
                                    }
                                }

                                // Line 2: Constant V, vary U
                                val zV = (v.pow(2) - u.pow(2)) / 8.0f
                                val x3dV = v * cosY - u * sinY
                                val y3dV = (v * sinY + u * cosY) * cosX - zV * sinX
                                val screenX_v = centerX + x3dV * zoomFactor * 1.5f
                                val screenY_v = centerY - y3dV * zoomFactor * 1.5f

                                if (screenX_v in 0f..width && screenY_v in 0f..height) {
                                    if (firstV) {
                                        pathV.moveTo(screenX_v, screenY_v)
                                        firstV = false
                                    } else {
                                        pathV.lineTo(screenX_v, screenY_v)
                                    }
                                }
                            }

                            drawPath(path = pathU, color = GoogleBlue.copy(alpha = 0.5f), style = Stroke(width = 1.dp.toPx()))
                            drawPath(path = pathV, color = GoogleGreen.copy(alpha = 0.5f), style = Stroke(width = 1.dp.toPx()))
                        }
                    }
                }

                // Interactive Angle orbital rotation sliders
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Orbit Pitch:", fontSize = 10.sp, color = Color.Gray)
                    Slider(
                        value = angleX,
                        onValueChange = { angleX = it },
                        valueRange = 0f..90f,
                        modifier = Modifier.weight(1f)
                    )
                    Text("Orbit Yaw:", fontSize = 10.sp, color = Color.Gray)
                    Slider(
                        value = angleY,
                        onValueChange = { angleY = it },
                        valueRange = 0f..360f,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// ------ 10. GEMINI AI SOLUTIONS SOLVER LAYOUT -------
@Composable
fun AiSolverLayout(viewModel: CalculatorViewModel, isDark: Boolean) {
    val messages by viewModel.chatMessages.collectAsState()
    val inputText by viewModel.aiInputText.collectAsState()
    val isLoading by viewModel.aiIsLoading.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Setup speech recognition dynamic native intents
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data
            val results = data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val text = results?.firstOrNull() ?: ""
            if (text.isNotEmpty()) {
                viewModel.aiInputText.value = text
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat messages logs list
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(if (isDark) Color(0x22000000) else Color(0x0D000000), RoundedCornerShape(12.dp))
                .padding(8.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                reverseLayout = false
            ) {
                items(messages) { msg ->
                    ChatBubble(message = msg, isDark = isDark)
                }
                if (isLoading) {
                    item {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = GoogleRed,
                                strokeWidth = 1.5.dp
                            )
                            Text("CalcX AI Solver reasoning...", fontSize = 11.sp, color = GoogleRed, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Input send textbox bar layout
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            IconButton(
                onClick = {
                    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                        putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak your math equation clearly")
                    }
                    try {
                        speechLauncher.launch(intent)
                    } catch (e: Exception) {
                        Toast.makeText(context, "Voice Recognition not configured on this device", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Voice Input", tint = GoogleRed)
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = { viewModel.aiInputText.value = it },
                label = { Text("Ask equation step-by-step...") },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleRed)
            )

            IconButton(
                onClick = { viewModel.sendAiMessage() },
                enabled = inputText.isNotEmpty() && !isLoading
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = GoogleRed)
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessage, isDark: Boolean) {
    val isAssistant = message.sender == "assistant"
    val align = if (isAssistant) Alignment.Start else Alignment.End
    val bubbleBg = if (isAssistant) {
        if (isDark) CyberDarkSurface else Color(0xFFF1F5F9)
    } else {
        GoogleRed.copy(alpha = 0.15f)
    }
    val leadingIconCol = if (isAssistant) GoogleRed else GoogleBlue

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(bubbleBg)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (isAssistant) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "Assistant", tint = leadingIconCol, modifier = Modifier.size(16.dp))
            }
            Text(
                text = message.text,
                fontSize = 11.sp,
                fontFamily = FontFamily.SansSerif,
                color = if (isDark) Color.White else Color.Black,
                modifier = Modifier.widthIn(max = 280.dp)
            )
        }
        Text(
            text = if (isAssistant) "CalcX AI Solver" else "User",
            fontSize = 8.sp,
            color = Color.Gray,
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
        )
    }
}

// ------ 11. CALCULATION HISTORY OVERLAY DIALOG -------
@Composable
fun CalculationHistoryDialog(
    viewModel: CalculatorViewModel,
    isDark: Boolean,
    onDismiss: () -> Unit
) {
    val allHistory by viewModel.historyList.collectAsState()
    val favorList by viewModel.favoritesList.collectAsState()
    var searchVal by remember { mutableStateOf("") }
    
    // SQL search filtering dynamically directly
    val workingList = if (searchVal.trim().isEmpty()) {
        allHistory
    } else {
        allHistory.filter {
            it.expression.contains(searchVal, ignoreCase = true) ||
            it.result.contains(searchVal, ignoreCase = true) ||
            it.mode.contains(searchVal, ignoreCase = true)
        }
    }

    val context = LocalContext.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Calculation History Logs", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = { viewModel.clearAllHistory() }) {
                    Icon(Icons.Default.DeleteForever, contentDescription = "Clear all", tint = GoogleRed)
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Search bar and Dynamic inputs
                OutlinedTextField(
                    value = searchVal,
                    onValueChange = { searchVal = it },
                    placeholder = { Text("Search logs query...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search icon") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoogleBlue)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (workingList.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(top = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.HourglassEmpty, contentDescription = "Empty", tint = GoogleBlue, modifier = Modifier.size(40.dp))
                                Spacer(modifier = Modifier.height(10.dp))
                                Text("No calculation records stored in database", fontSize = 11.sp, color = Color.Gray)
                            }
                        }
                    } else {
                        items(workingList) { hist ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(if (isDark) CyberDarkSurface else Color(0xFFF1F5F9), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("[${hist.mode}]", fontSize = 8.sp, color = GoogleGreen, fontWeight = FontWeight.Bold)
                                    Text(hist.expression, fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = if (isDark) Color.LightGray else Color.DarkGray)
                                    Text("= " + hist.result, fontSize = 13.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = if (isDark) Color.White else Color.Black)
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    IconButton(onClick = { viewModel.toggleFavorite(hist) }) {
                                        Icon(
                                            imageVector = if (hist.isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = "Favorite",
                                            tint = GoogleYellow,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(onClick = { viewModel.deleteHistory(hist) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = GoogleRed,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // Premium PDF export / Text copy capability
                    if (workingList.isNotEmpty()) {
                        val shareReportSB = StringBuilder()
                        shareReportSB.append("--- CalcX Pro Math calculation Audit Report ---\n\n")
                        workingList.forEachIndexed { index, hist ->
                            shareReportSB.append("${index+1}) [${hist.mode}] ${hist.expression} = ${hist.result}\n")
                        }
                        shareReportSB.append("\nReport compiled complete.")
                        
                        // Share via system share intent
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareReportSB.toString())
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Export Report"))
                    } else {
                        Toast.makeText(context, "Nothing to export", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GoogleBlue)
            ) {
                Text("Export PDF Report", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = if (isDark) Color.White else Color.Black)
            }
        }
    )
}
