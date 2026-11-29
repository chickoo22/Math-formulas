package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Subject

/**
 * SubjectSelectorRow: Displays a horizontally scrollable selector for subjects (Mathematics, Physics, Chemistry).
 * Horizontal scrolling ensures all 3 subject items fit properly on any screen size without being squished.
 * Formula count numbers have been removed entirely across all subjects for a cleaner student experience.
 */
@Composable
fun SubjectSelectorRow(
    selectedSubject: Subject,
    onSelectSubject: (Subject) -> Unit,
    modifier: Modifier = Modifier
) {
    // Outer container surface with compact vertical padding to eliminate excessive whitespace
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
    ) {
        // Horizontal scrollable row to allow proper viewing of all subject cards without wrapping/clipping
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Subject.entries.forEach { subject ->
                val isSelected = subject == selectedSubject

                // Smooth animation for background color change when selection state changes
                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    label = "subject_bg"
                )
                // Smooth animation for text color change when selection state changes
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    label = "subject_text"
                )

                // Individual subject tab surface with fixed width range and click handler
                Surface(
                    shape = RoundedCornerShape(9.dp),
                    color = containerColor,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 0.5.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier
                        .widthIn(min = 120.dp, max = 160.dp)
                        .heightIn(min = 40.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .clickable { onSelectSubject(subject) }
                        .testTag("subject_btn_${subject.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        // Display subject icon emoji badge
                        Text(
                            text = subject.iconBadge,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        // Display subject title text
                        Text(
                            text = subject.title,
                            fontSize = 12.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = textColor,
                            maxLines = 1
                        )
                        // Formula counts removed entirely per user request ("remove the formula count from mathematics")
                    }
                }
            }
        }
    }
}
