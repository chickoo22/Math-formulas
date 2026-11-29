package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EducationLevel
import com.example.data.model.TopicTag
import com.example.data.model.Subject
import com.example.data.repository.FormulaWithBookmark
import com.example.ui.components.EducationLevelChipRow
import com.example.ui.components.MathFormulaCard
import com.example.ui.components.SubjectSelectorRow
import com.example.util.PdfGenerator

/**
 * ChemistryViewMode: Defines the available view tabs when Chemistry subject is selected
 * (Topic View, Dedicated Chemical Equations, and Periodic Table & Mnemonics).
 */
enum class ChemistryViewMode {
    TOPIC, EQUATIONS, PERIODIC
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormulasScreen(
    formulasWithBookmarks: List<FormulaWithBookmark>,
    onToggleBookmark: (String) -> Unit,
    modifier: Modifier = Modifier,
    initialSubject: Subject = Subject.MATH
) {
    val scope = rememberCoroutineScope()
    var selectedSubject by remember(initialSubject) { mutableStateOf(initialSubject) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedEducationLevel by remember { mutableStateOf(EducationLevel.ALL) }
    var selectedCategory by remember { mutableStateOf(TopicTag.ALL) }
    var showOnlyBookmarked by remember { mutableStateOf(false) }
    var isMemorizeMode by remember { mutableStateOf(false) }
    var showFilters by remember { mutableStateOf(false) }
    var isChapterView by remember { mutableStateOf(false) }
    var chemistryViewMode by remember { mutableStateOf(ChemistryViewMode.TOPIC) }
    val context = LocalContext.current

    val mathCategories = remember {
        listOf(
            TopicTag.ALL,
            TopicTag.ROOTS_POWERS,
            TopicTag.ALGEBRA,
            TopicTag.TRIGONOMETRY,
            TopicTag.CALCULUS,
            TopicTag.GEOMETRY,
            TopicTag.STATISTICS,
            TopicTag.LINEAR_ALGEBRA,
            TopicTag.COMPLEX_NUMBERS
        )
    }

    val physicsCategories = remember {
        listOf(
            TopicTag.ALL,
            TopicTag.ELECTROSTATICS,
            TopicTag.CURRENT_ELECTRICITY,
            TopicTag.MAGNETISM_EMI,
            TopicTag.OPTICS,
            TopicTag.MODERN_PHYSICS
        )
    }

    val chemistryCategories = remember {
        listOf(
            TopicTag.ALL,
            TopicTag.PHYSICAL_CHEMISTRY,
            TopicTag.INORGANIC_CHEMISTRY,
            TopicTag.ORGANIC_CHEMISTRY
        )
    }

    val currentCategories = when (selectedSubject) {
        Subject.MATH -> mathCategories
        Subject.PHYSICS -> physicsCategories
        Subject.CHEMISTRY -> chemistryCategories
    }

    // Enhanced multi-keyword synonym-aware search filter with working grade filtering and dedicated Chemistry tabs
    val filteredFormulas = remember(formulasWithBookmarks, searchQuery, selectedSubject, selectedCategory, selectedEducationLevel, showOnlyBookmarked, chemistryViewMode) {
        formulasWithBookmarks.filter { item ->
            val matchesSubject = item.formula.subject == selectedSubject

            // Grade level filtering applies across subjects, but is bypassed in Equations and Periodic Table modes to show all items
            val matchesLevel = if (selectedSubject == Subject.CHEMISTRY && (chemistryViewMode == ChemistryViewMode.EQUATIONS || chemistryViewMode == ChemistryViewMode.PERIODIC)) {
                true
            } else {
                selectedEducationLevel == EducationLevel.ALL || item.formula.educationLevel == selectedEducationLevel
            }

            val matchesCategory = selectedCategory == TopicTag.ALL || item.formula.category == selectedCategory
            val matchesBookmark = !showOnlyBookmarked || item.isBookmarked

            // Dedicated separation for Chemistry Equations vs Periodic Table view modes
            val matchesSpecialView = when {
                selectedSubject == Subject.CHEMISTRY && chemistryViewMode == ChemistryViewMode.EQUATIONS -> {
                    item.formula.subcategory == "Chemical Reactions" || item.formula.searchTags.contains("chemical reaction")
                }
                selectedSubject == Subject.CHEMISTRY && chemistryViewMode == ChemistryViewMode.PERIODIC -> {
                    item.formula.subcategory == "Periodic Table & Shortcuts" || item.formula.subcategory == "Periodic Table & Atomic Weights"
                }
                else -> {
                    // In Topic View, exclude periodic table shortcuts and chemical equations so general topics stay clean
                    if (selectedSubject == Subject.CHEMISTRY) {
                        item.formula.subcategory != "Chemical Reactions" &&
                        item.formula.subcategory != "Periodic Table & Shortcuts" &&
                        item.formula.subcategory != "Periodic Table & Atomic Weights"
                    } else {
                        true
                    }
                }
            }

            // Multi-keyword synonym-aware search matching
            val matchesSearch = if (searchQuery.isBlank()) {
                true
            } else {
                val queryWords = searchQuery.trim().split("\\s+".toRegex()).filter { it.isNotBlank() }
                queryWords.all { word ->
                    item.formula.title.contains(word, ignoreCase = true) ||
                    item.formula.formulaDisplay.contains(word, ignoreCase = true) ||
                    item.formula.description.contains(word, ignoreCase = true) ||
                    item.formula.subcategory.contains(word, ignoreCase = true) ||
                    item.formula.chapterName.contains(word, ignoreCase = true) ||
                    item.formula.educationLevel.label.contains(word, ignoreCase = true) ||
                    item.formula.educationLevel.shortBadge.contains(word, ignoreCase = true) ||
                    item.formula.searchTags.any { tag -> tag.contains(word, ignoreCase = true) }
                }
            }
            matchesSubject && matchesLevel && matchesCategory && matchesBookmark && matchesSpecialView && matchesSearch
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("formulas_screen"),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
        // Top Subject Selector (Mathematics, Physics, Chemistry)
        item {
            SubjectSelectorRow(
                selectedSubject = selectedSubject,
                onSelectSubject = {
                    selectedSubject = it
                    selectedCategory = TopicTag.ALL
                    chemistryViewMode = ChemistryViewMode.TOPIC
                    isChapterView = false
                }
            )
        }

        // View Mode Toggle (Supports 3 dedicated tabs for Chemistry: Topic View, 🧪 Equations, 📊 Periodic Table)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (selectedSubject == Subject.CHEMISTRY) {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                        SegmentedButton(
                            selected = chemistryViewMode == ChemistryViewMode.TOPIC,
                            onClick = { chemistryViewMode = ChemistryViewMode.TOPIC },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3)
                        ) {
                            Text("Topic View", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                        SegmentedButton(
                            selected = chemistryViewMode == ChemistryViewMode.EQUATIONS,
                            onClick = { chemistryViewMode = ChemistryViewMode.EQUATIONS },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3)
                        ) {
                            Text("🧪 Equations", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                        SegmentedButton(
                            selected = chemistryViewMode == ChemistryViewMode.PERIODIC,
                            onClick = { chemistryViewMode = ChemistryViewMode.PERIODIC },
                            shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3)
                        ) {
                            Text("📊 Periodic Table", fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                        }
                    }
                } else {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.weight(1f)) {
                        SegmentedButton(
                            selected = !isChapterView,
                            onClick = { isChapterView = false },
                            shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                        ) {
                            Text("Topic View", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                        SegmentedButton(
                            selected = isChapterView,
                            onClick = { isChapterView = true },
                            shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                        ) {
                            Text("NCERT / Board Chapters", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Visible Grade Level Filter Chips (Works across Math, Physics, and Chemistry)
        item {
            EducationLevelChipRow(
                selectedLevel = selectedEducationLevel,
                onSelectLevel = { selectedEducationLevel = it }
            )
        }

        // Search bar (Saved filter chip removed per user request)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(when(selectedSubject) {
                        Subject.MATH -> "Search formulas, topics..."
                        Subject.PHYSICS -> "Search physics topics..."
                        Subject.CHEMISTRY -> "Search periodic table, equations..."
                    }) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                    trailingIcon = { if (searchQuery.isNotEmpty()) IconButton(onClick = { searchQuery = "" }) { Icon(Icons.Default.Clear, contentDescription = "Clear search") } },
                    modifier = Modifier.weight(1f).testTag("formula_search_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                FilledTonalIconButton(onClick = { showFilters = true }, modifier = Modifier.testTag("open_formula_filters_btn")) {
                    Icon(Icons.Default.FilterList, contentDescription = "Open filters")
                }
            }
        }

        item {
            Text(
                text = "${filteredFormulas.size} items${if (selectedCategory != TopicTag.ALL) " · ${selectedCategory.title}" else ""}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        val showChaptersActive = (selectedSubject != Subject.CHEMISTRY && isChapterView)

        // Formula / Equation / Periodic Table Cards List
        if (filteredFormulas.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (showOnlyBookmarked) Icons.Default.Bookmark else Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = if (showOnlyBookmarked) "No saved formulas yet" else "No items found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (showOnlyBookmarked) "Tap the bookmark icon on any formula to save it here." else "Try adjusting your search query, grade level, or tabs.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else if (showChaptersActive) {
            val groupedByChapter = filteredFormulas.groupBy { it.formula.chapterName.ifBlank { "General / Core Formulas" } }
            groupedByChapter.forEach { (chapterName, itemsInChapter) ->
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = chapterName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                items(
                    items = itemsInChapter,
                    key = { it.formula.id }
                ) { item ->
                    MathFormulaCard(
                        formula = item.formula,
                        isBookmarked = item.isBookmarked,
                        onToggleBookmark = { onToggleBookmark(item.formula.id) },
                        globalMemorizeMode = isMemorizeMode,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            items(
                items = filteredFormulas,
                key = { it.formula.id }
            ) { item ->
                MathFormulaCard(
                    formula = item.formula,
                    isBookmarked = item.isBookmarked,
                    onToggleBookmark = { onToggleBookmark(item.formula.id) },
                    globalMemorizeMode = isMemorizeMode,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }

  }

    if (showFilters) {
        ModalBottomSheet(onDismissRequest = { showFilters = false }) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Browse and filter", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("Class level", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                EducationLevelChipRow(selectedLevel = selectedEducationLevel, onSelectLevel = { selectedEducationLevel = it })
                Text("Topic", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                currentCategories.forEach { category ->
                    val count = formulasWithBookmarks.count { it.formula.subject == selectedSubject && (category == TopicTag.ALL || it.formula.category == category) }
                    ListItem(
                        headlineContent = { Text(category.title) },
                        supportingContent = { Text("$count items") },
                        trailingContent = { if (selectedCategory == category) Icon(Icons.Default.Visibility, contentDescription = "Selected") },
                        modifier = Modifier.clickable { selectedCategory = category; showFilters = false }.testTag("chapter_item_${category.name.lowercase()}")
                    )
                }
                HorizontalDivider()
                FilterChip(selected = isMemorizeMode, onClick = { isMemorizeMode = !isMemorizeMode }, label = { Text("Quiz me (hide formulas)") }, leadingIcon = { Icon(Icons.Default.Psychology, null) }, modifier = Modifier.testTag("memorize_mode_chip"))
                FilterChip(selected = showOnlyBookmarked, onClick = { showOnlyBookmarked = !showOnlyBookmarked }, label = { Text("Saved formulas only") }, leadingIcon = { Icon(Icons.Default.Bookmark, null) }, modifier = Modifier.testTag("bookmark_filter_chip"))
                OutlinedButton(onClick = { scope.launch { PdfGenerator.generateFormulaSheetPdf(context, filteredFormulas) } }, modifier = Modifier.fillMaxWidth().testTag("download_formula_pdf_btn")) {
                    Icon(Icons.Default.Download, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Download current formula sheet")
                }
                TextButton(onClick = {
                    selectedEducationLevel = EducationLevel.ALL
                    selectedCategory = TopicTag.ALL
                    showOnlyBookmarked = false
                }, modifier = Modifier.align(Alignment.End)) { Text("Clear filters") }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
