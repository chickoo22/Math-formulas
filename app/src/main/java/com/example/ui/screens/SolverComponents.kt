package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.math.EquationSolvers
import com.example.math.SolverResult
import com.example.ui.components.solverTextFieldColors

@Composable
fun QuadraticSolverComponent() {
    var aStr by remember { mutableStateOf("1") }
    var bStr by remember { mutableStateOf("-5") }
    var cStr by remember { mutableStateOf("6") }

    val solverResult = remember(aStr, bStr, cStr) {
        val a = aStr.toDoubleOrNull()
        val b = bStr.toDoubleOrNull()
        val c = cStr.toDoubleOrNull()
        if (a != null && b != null && c != null) {
            EquationSolvers.solveQuadratic(a, b, c)
        } else null
    }

    val tfColors = solverTextFieldColors()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("ax² + bx + c = 0 Quadratic Solver", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Solves for roots, discriminant Δ = b² - 4ac, and vertex parabola coordinates.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = aStr, onValueChange = { aStr = it },
                        label = { Text("a", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.weight(1f).testTag("quad_input_a"),
                        colors = tfColors, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = bStr, onValueChange = { bStr = it },
                        label = { Text("b", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.weight(1f).testTag("quad_input_b"),
                        colors = tfColors, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        value = cStr, onValueChange = { cStr = it },
                        label = { Text("c", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        modifier = Modifier.weight(1f).testTag("quad_input_c"),
                        colors = tfColors, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true, shape = RoundedCornerShape(10.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SuggestionChip(
                        onClick = { aStr = "1"; bStr = "-5"; cStr = "6" },
                        label = { Text("x² - 5x + 6 = 0", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface) }
                    )
                    SuggestionChip(
                        onClick = { aStr = "1"; bStr = "-4"; cStr = "4" },
                        label = { Text("x² - 4x + 4 = 0 (Δ=0)", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface) }
                    )
                    SuggestionChip(
                        onClick = { aStr = "1"; bStr = "2"; cStr = "5" },
                        label = { Text("x² + 2x + 5 = 0 (Complex)", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurface) }
                    )
                }
            }
        }

        solverResult?.let { SolverResultDisplay(it) }
    }
}

@Composable
fun Linear2x2SolverComponent() {
    var a1 by remember { mutableStateOf("3") }
    var b1 by remember { mutableStateOf("2") }
    var c1 by remember { mutableStateOf("12") }
    var a2 by remember { mutableStateOf("1") }
    var b2 by remember { mutableStateOf("-1") }
    var c2 by remember { mutableStateOf("1") }

    val solverResult = remember(a1, b1, c1, a2, b2, c2) {
        val nA1 = a1.toDoubleOrNull(); val nB1 = b1.toDoubleOrNull(); val nC1 = c1.toDoubleOrNull()
        val nA2 = a2.toDoubleOrNull(); val nB2 = b2.toDoubleOrNull(); val nC2 = c2.toDoubleOrNull()
        if (nA1 != null && nB1 != null && nC1 != null && nA2 != null && nB2 != null && nC2 != null) {
            EquationSolvers.solveLinear2x2(nA1, nB1, nC1, nA2, nB2, nC2)
        } else null
    }

    val tfColors = solverTextFieldColors()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("2×2 Linear System (Cramer's Rule)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(10.dp))

                Text("Equation 1: a₁x + b₁y = c₁", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = a1, onValueChange = { a1 = it }, label = { Text("a₁", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = b1, onValueChange = { b1 = it }, label = { Text("b₁", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = c1, onValueChange = { c1 = it }, label = { Text("c₁", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Equation 2: a₂x + b₂y = c₂", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = a2, onValueChange = { a2 = it }, label = { Text("a₂", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = b2, onValueChange = { b2 = it }, label = { Text("b₂", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = c2, onValueChange = { c2 = it }, label = { Text("c₂", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
            }
        }

        solverResult?.let { SolverResultDisplay(it) }
    }
}

@Composable
fun RightTriangleSolverComponent() {
    var aStr by remember { mutableStateOf("6") }
    var bStr by remember { mutableStateOf("8") }
    var cStr by remember { mutableStateOf("") }

    val solverResult = remember(aStr, bStr, cStr) {
        val a = aStr.toDoubleOrNull()
        val b = bStr.toDoubleOrNull()
        val c = cStr.toDoubleOrNull()
        EquationSolvers.solveRightTriangle(a, b, c)
    }

    val tfColors = solverTextFieldColors()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Right Triangle & Pythagoras Solver", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Enter any two values (legs a, b or leg + hypotenuse c). Leave unknown blank.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = aStr, onValueChange = { aStr = it }, label = { Text("Leg a", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = bStr, onValueChange = { bStr = it }, label = { Text("Leg b", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = cStr, onValueChange = { cStr = it }, label = { Text("Hyp c", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SuggestionChip(
                        onClick = { aStr = "3"; bStr = "4"; cStr = "" },
                        label = { Text("3 - 4 - 5 Triangle", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface) }
                    )
                    SuggestionChip(
                        onClick = { aStr = "5"; bStr = "12"; cStr = "" },
                        label = { Text("5 - 12 - 13 Triangle", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface) }
                    )
                }
            }
        }

        solverResult?.let { SolverResultDisplay(it) }
    }
}

@Composable
fun RadicalSimplifierInSolversComponent() {
    var inputNum by remember { mutableStateOf("72") }
    var rootType by remember { mutableIntStateOf(2) }

    val result = remember(inputNum, rootType) {
        val n = inputNum.trim().toLongOrNull()
        if (n != null && n > 0) {
            EquationSolvers.simplifyRadical(n, rootType)
        } else null
    }

    val tfColors = solverTextFieldColors()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Radical Prime Factorization & Simplifier", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Decomposes any positive integer into canonical simplified radical form a√b or a∛b with step-by-step prime extraction.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(12.dp))

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = rootType == 2, onClick = { rootType = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                    ) { Text("Square Root (√n)", fontSize = 12.sp, color = if (rootType == 2) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface) }
                    SegmentedButton(
                        selected = rootType == 3, onClick = { rootType = 3 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                    ) { Text("Cube Root (∛n)", fontSize = 12.sp, color = if (rootType == 3) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurface) }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = inputNum,
                    onValueChange = { inputNum = it.filter { c -> c.isDigit() } },
                    label = { Text("Enter Integer N", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                    modifier = Modifier.fillMaxWidth(), colors = tfColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, shape = RoundedCornerShape(10.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("18", "48", "72", "108", "250", "500").forEach { p ->
                        SuggestionChip(
                            onClick = { inputNum = p },
                            label = { Text((if (rootType == 3) "∛" else "√") + p, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurface) }
                        )
                    }
                }
            }
        }

        result?.let { SolverResultDisplay(it) }
    }
}

@Composable
fun ArithmeticProgressionSolverComponent() {
    var a1Str by remember { mutableStateOf("3") }
    var dStr by remember { mutableStateOf("4") }
    var nStr by remember { mutableStateOf("10") }

    val solverResult = remember(a1Str, dStr, nStr) {
        val a1 = a1Str.toDoubleOrNull()
        val d = dStr.toDoubleOrNull()
        val n = nStr.toIntOrNull()
        if (a1 != null && d != null && n != null && n > 0) {
            EquationSolvers.solveArithmeticProgression(a1, d, n)
        } else null
    }

    val tfColors = solverTextFieldColors()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Arithmetic Progression (AP) Solver", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Calculates n-th term (aₙ) and sum of first n terms (Sₙ).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = a1Str, onValueChange = { a1Str = it }, label = { Text("First term a₁", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = dStr, onValueChange = { dStr = it }, label = { Text("Common diff d", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = nStr, onValueChange = { nStr = it }, label = { Text("Terms n", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            }
        }

        solverResult?.let { SolverResultDisplay(it) }
    }
}

@Composable
fun CoordinateGeometrySolverComponent() {
    var x1Str by remember { mutableStateOf("1") }
    var y1Str by remember { mutableStateOf("2") }
    var x2Str by remember { mutableStateOf("4") }
    var y2Str by remember { mutableStateOf("6") }

    val solverResult = remember(x1Str, y1Str, x2Str, y2Str) {
        val x1 = x1Str.toDoubleOrNull(); val y1 = y1Str.toDoubleOrNull()
        val x2 = x2Str.toDoubleOrNull(); val y2 = y2Str.toDoubleOrNull()
        if (x1 != null && y1 != null && x2 != null && y2 != null) {
            EquationSolvers.solveCoordinateDistance(x1, y1, x2, y2)
        } else null
    }

    val tfColors = solverTextFieldColors()

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = CardDefaults.outlinedCardBorder().copy(
                brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Coordinate Geometry Distance & Midpoint Solver", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.height(2.dp))
                Text("Calculates Euclidean distance and midpoint between two points (x₁, y₁) and (x₂, y₂).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = x1Str, onValueChange = { x1Str = it }, label = { Text("x₁", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = y1Str, onValueChange = { y1Str = it }, label = { Text("y₁", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = x2Str, onValueChange = { x2Str = it }, label = { Text("x₂", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = y2Str, onValueChange = { y2Str = it }, label = { Text("y₂", color = MaterialTheme.colorScheme.onSurfaceVariant) }, colors = tfColors, modifier = Modifier.weight(1f), singleLine = true, shape = RoundedCornerShape(8.dp), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
            }
        }

        solverResult?.let { SolverResultDisplay(it) }
    }
}

@Composable
fun SolverResultDisplay(result: SolverResult) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(result.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(result.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("FINAL ANSWER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = result.finalAnswer,
                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text("Step-by-Step Derivation:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
            Spacer(modifier = Modifier.height(8.dp))

            result.steps.forEachIndexed { i, step ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("${i + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    Text(
                        text = step,
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace, lineHeight = 20.sp),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
