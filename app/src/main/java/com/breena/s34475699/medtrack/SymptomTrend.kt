package com.breena.s34475699.medtrack

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.breena.s34475699.medtrack.data.patients.PatientViewModel
import com.breena.s34475699.medtrack.data.symptoms.SymptomTrendViewModel

/**
 * Screen to display Symptom Trend Chart
 * */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SymptomTrendScreen(
    innerPadding: PaddingValues,
    patientViewModel: PatientViewModel,
    symptomTrendViewModel: SymptomTrendViewModel
) {

    val trendUiState = symptomTrendViewModel.trendUiState
    val loadedPatientId = patientViewModel.loggedInPatientId ?: return

    var catExpanded by remember { mutableStateOf(false) }

    // Load all symptom categories from the database
    LaunchedEffect(Unit) {
        symptomTrendViewModel.loadCategories(loadedPatientId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .padding(16.dp),

    ) {
        // Display screen title
        Text(
            text = "Show Trend",
            fontSize = 24.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 25.dp)
        )

        Text(
            text = "Symptom Category",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(bottom = 10.dp)
        )
        ExposedDropdownMenuBox(
            expanded = catExpanded,
            onExpandedChange = { catExpanded = !catExpanded }
        ) {
            TextField(
                value = trendUiState.catSelected,
                onValueChange = {},
                readOnly = true,
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = catExpanded
                    )
                },
                colors = ExposedDropdownMenuDefaults.textFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
            )
            ExposedDropdownMenu(
                expanded = catExpanded,
                onDismissRequest = { catExpanded = false },
            ) {
                trendUiState.categories.forEach { category ->
                    DropdownMenuItem(
                        text = {
                            Text(category, color = MaterialTheme.colorScheme.onSurface)
                        },
                        onClick = {
                            catExpanded = false
                            symptomTrendViewModel.selectCategory(
                                loadedPatientId, category)

                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Display trend data
        if (trendUiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        } else {

            trendUiState.trends.forEach {
                Text(
                    text = "${it.datetime} : ${String.format("%.1f", it.avgSeverity)}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(5.dp))

            }

        }

        // Display trend chart
        if (trendUiState.trends.isNotEmpty()) {
            Spacer(modifier = Modifier.height(30.dp))

            Text(
                text = "Symptom Severity by Date",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            SymptomLineChart(
                data = trendUiState.trends.map { it.avgSeverity.toFloat() },
                dateLabels = trendUiState.trends.map {
                    it.datetime.substringBefore(" ").substring(5)
                }
            )
        }

    }

}


/** Reference: ChatGPT
 * Used ChatGPT to get insights on how to create a line chart with axis lines,
 * trend line, and data points using JetPack Compose Canvas.
 * */
@Composable
fun SymptomLineChart(
    data: List<Float>,
    dateLabels: List<String>,
    modifier: Modifier = Modifier
) {
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontSize = 11.sp, color = Color.Gray)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)

    ) {
        if (data.isEmpty()) return@Canvas

        // Paddings
        val leftPadding = 50f
        val bottomPadding = 40f
        val graphPadding = 30f


        // Chart Size
        val chartWidth = size.width - leftPadding - graphPadding
        val chartHeight = size.height - bottomPadding - graphPadding


        // Data Range
        val max = data.maxOrNull() ?: 1f
        val min = data.minOrNull() ?: 0f
        val range = (max - min).takeIf { it != 0f } ?: 1f

        // x distance between points
        val stepX = chartWidth / (data.size - 1).coerceAtLeast(1)

        // Generate points
        val points = data.mapIndexed { index, value ->
            val x = leftPadding + index * stepX
            val y = graphPadding + chartHeight - ((value - min) / range) * chartHeight
            Offset(x,y)
        }

        // Draw y-axis labels
        val ySteps = 5
        for (i in 0..ySteps) {
            val fraction = i.toFloat() / ySteps
            val yPos = graphPadding + chartHeight * (1f - fraction)
            val value = min + fraction * range

            drawLine(
                color = Color.LightGray,
                start = Offset(leftPadding, yPos),
                end = Offset(size.width - graphPadding, yPos),
                strokeWidth = 1f
            )

            val label = String.format("%.1f", value)
            val measured = textMeasurer.measure(label, labelStyle)

            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = leftPadding - measured.size.width - 8f,
                    y = yPos - measured.size.height / 2f
                )
            )
        }

        // Draw x-axis labels
        points.forEachIndexed { index, point ->
            val label = dateLabels[index]
            val measured = textMeasurer.measure(label, labelStyle)

            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = point.x - measured.size.width / 2f,
                    y = size.height - bottomPadding + 8f
                )
            )
        }

        drawLine(
            color = Color.Gray,
            start = Offset(leftPadding, graphPadding),
            end = Offset(leftPadding, size.height - bottomPadding),
            strokeWidth = 3f
        )

        drawLine(
            color = Color.Gray,
            start = Offset(leftPadding, size.height - bottomPadding),
            end = Offset(size.width - graphPadding, size.height - bottomPadding),
            strokeWidth = 3f
        )

        // Draw graph lines
        for (i in 0 until points.size-1) {
            drawLine(
                color = Color.Blue,
                start = points[i],
                end = points[i+1],
                strokeWidth = 5f
            )
        }

        // Draw Points
        points.forEach {
            drawCircle(
                color = Color.Red,
                radius = 10f,
                center = it
            )
        }
    }
}