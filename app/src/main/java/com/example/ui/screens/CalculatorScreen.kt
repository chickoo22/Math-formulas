package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CalcHistoryEntity
import com.example.math.ScientificEvaluator

@Composable
fun CalculatorScreen(
    history: List<CalcHistoryEntity>,
    onSaveHistory: (expression: String, result: String) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var expression by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("") }
    var isDegreeMode by rememberSaveable { mutableStateOf(true) }
    var showScientific by rememberSaveable { mutableStateOf(false) }
    var showHistory by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp)
    ) {
        // Display area
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            border = androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.End
            ) {
                // Expression line
                Text(
                    text = expression.ifEmpty { "0" },
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Normal,
                        fontSize = 24.sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
                if (result.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "= $result",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp
                        ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Mode toggles row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = isDegreeMode,
                    onClick = { isDegreeMode = true },
                    label = { Text("DEG", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(8.dp)
                )
                FilterChip(
                    selected = !isDegreeMode,
                    onClick = { isDegreeMode = false },
                    label = { Text("RAD", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = showScientific,
                    onClick = { showScientific = !showScientific },
                    label = { Text("f(x)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    shape = RoundedCornerShape(8.dp)
                )
                IconButton(
                    onClick = { showHistory = !showHistory },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = "History",
                        tint = if (showHistory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        if (showHistory) {
            HistoryPanel(
                history = history,
                onSelectEntry = { entry ->
                    expression = entry.expression
                    result = entry.result
                    showHistory = false
                },
                onClearHistory = onClearHistory,
                modifier = Modifier.weight(1f)
            )
        } else {
            // Scientific functions row
            if (showScientific) {
                ScientificFunctionsRow(
                    onInsert = { text -> expression += text }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Calculator keypad
            CalculatorKeypad(
                onDigit = { digit -> expression += digit },
                onOperator = { op -> expression += op },
                onClear = {
                    expression = ""
                    result = ""
                },
                onBackspace = {
                    if (expression.isNotEmpty()) {
                        expression = expression.dropLast(1)
                        result = ""
                    }
                },
                onEquals = {
                    if (expression.isNotEmpty()) {
                        val evaluator = ScientificEvaluator(isDegreeMode = isDegreeMode)
                        val evalResult = evaluator.evaluate(expression)
                        evalResult.fold(
                            onSuccess = { value ->
                                val formatted = ScientificEvaluator.formatResult(value)
                                result = formatted
                                onSaveHistory(expression, formatted)
                            },
                            onFailure = { error ->
                                result = error.message ?: "Error"
                            }
                        )
                    }
                },
                onParenthesis = { paren -> expression += paren },
                modifier = Modifier.padding(bottom = 8.dp)
            )
        }
    }
}

@Composable
private fun ScientificFunctionsRow(
    onInsert: (String) -> Unit
) {
    val functions = listOf(
        "sin(" to "sin", "cos(" to "cos", "tan(" to "tan",
        "asin(" to "sin⁻¹", "acos(" to "cos⁻¹", "atan(" to "tan⁻¹",
        "sqrt(" to "√", "cbrt(" to "∛", "log(" to "log",
        "ln(" to "ln", "abs(" to "|x|", "!" to "n!",
        "PI" to "π", "E" to "e", "^2" to "x²", "^" to "xⁿ"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        functions.forEach { (insert, display) ->
            SuggestionChip(
                onClick = { onInsert(insert) },
                label = {
                    Text(
                        display,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace
                    )
                },
                shape = RoundedCornerShape(8.dp)
            )
        }
    }
}

@Composable
private fun CalculatorKeypad(
    onDigit: (String) -> Unit,
    onOperator: (String) -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onEquals: () -> Unit,
    onParenthesis: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonSpacing = 6.dp

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(buttonSpacing)
    ) {
        // Row 1: ( ) C ⌫
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            CalcButton("(", Modifier.weight(1f), isSecondary = true) { onParenthesis("(") }
            CalcButton(")", Modifier.weight(1f), isSecondary = true) { onParenthesis(")") }
            CalcButton("C", Modifier.weight(1f), isAccent = true) { onClear() }
            CalcButton("⌫", Modifier.weight(1f), isAccent = true) { onBackspace() }
        }

        // Row 2: 7 8 9 ÷
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            CalcButton("7", Modifier.weight(1f)) { onDigit("7") }
            CalcButton("8", Modifier.weight(1f)) { onDigit("8") }
            CalcButton("9", Modifier.weight(1f)) { onDigit("9") }
            CalcButton("÷", Modifier.weight(1f), isOperator = true) { onOperator("/") }
        }

        // Row 3: 4 5 6 ×
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            CalcButton("4", Modifier.weight(1f)) { onDigit("4") }
            CalcButton("5", Modifier.weight(1f)) { onDigit("5") }
            CalcButton("6", Modifier.weight(1f)) { onDigit("6") }
            CalcButton("×", Modifier.weight(1f), isOperator = true) { onOperator("*") }
        }

        // Row 4: 1 2 3 −
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            CalcButton("1", Modifier.weight(1f)) { onDigit("1") }
            CalcButton("2", Modifier.weight(1f)) { onDigit("2") }
            CalcButton("3", Modifier.weight(1f)) { onDigit("3") }
            CalcButton("−", Modifier.weight(1f), isOperator = true) { onOperator("-") }
        }

        // Row 5: % 0 . + =
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(buttonSpacing)
        ) {
            CalcButton("%", Modifier.weight(1f), isSecondary = true) { onOperator("%") }
            CalcButton("0", Modifier.weight(1f)) { onDigit("0") }
            CalcButton(".", Modifier.weight(1f)) { onDigit(".") }
            CalcButton("+", Modifier.weight(1f), isOperator = true) { onOperator("+") }
        }

        // Row 6: = (full width)
        CalcButton(
            label = "=",
            modifier = Modifier.fillMaxWidth(),
            isPrimary = true
        ) { onEquals() }
    }
}

@Composable
private fun CalcButton(
    label: String,
    modifier: Modifier = Modifier,
    isOperator: Boolean = false,
    isPrimary: Boolean = false,
    isAccent: Boolean = false,
    isSecondary: Boolean = false,
    onClick: () -> Unit
) {
    val containerColor = when {
        isPrimary -> MaterialTheme.colorScheme.primary
        isOperator -> MaterialTheme.colorScheme.primaryContainer
        isAccent -> MaterialTheme.colorScheme.tertiaryContainer
        isSecondary -> MaterialTheme.colorScheme.surfaceVariant
        else -> MaterialTheme.colorScheme.surface
    }

    val contentColor = when {
        isPrimary -> MaterialTheme.colorScheme.onPrimary
        isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
        isAccent -> MaterialTheme.colorScheme.onTertiaryContainer
        isSecondary -> MaterialTheme.colorScheme.onSurfaceVariant
        else -> MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        border = if (!isPrimary && !isOperator && !isAccent) {
            androidx.compose.foundation.BorderStroke(
                1.dp,
                MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
            )
        } else null
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontSize = if (isPrimary) 20.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = contentColor
            )
        }
    }
}

@Composable
private fun HistoryPanel(
    history: List<CalcHistoryEntity>,
    onSelectEntry: (CalcHistoryEntity) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Calculation History",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            if (history.isNotEmpty()) {
                TextButton(onClick = onClearHistory) {
                    Text("Clear all", fontSize = 12.sp)
                }
            }
        }

        if (history.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "No calculations yet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                items(history, key = { it.id }) { entry ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectEntry(entry) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = entry.expression,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontFamily = FontFamily.Monospace
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "= ${entry.result}",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
