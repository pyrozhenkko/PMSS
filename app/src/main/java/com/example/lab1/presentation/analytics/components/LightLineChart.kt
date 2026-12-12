package com.example.lab1.presentation.analytics.components

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.viewinterop.AndroidView
import com.example.lab1.core.util.TimeFormatter
import com.example.lab1.domain.model.SensorRecord
import com.example.lab1.domain.model.formatLux
import com.example.lab1.presentation.theme.SafeBoxTheme
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter

private val ALARM_COLOR = Color.rgb(211, 47, 47)
private val LINE_COLOR = Color.rgb(25, 118, 210)
private const val DATA_SET_LABEL = "lux"

/**
 * Line chart of illuminance (MPAndroidChart inside Compose through AndroidView).
 * X axis - time, Y axis - lux; the red line is the safe opening threshold set by the user.
 */
@Composable
fun LightLineChart(records: List<SensorRecord>, threshold: Float, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            // factory runs once: only the immutable settings go here
            LineChart(context).apply {
                description.isEnabled = false
                legend.isEnabled = false
                axisRight.isEnabled = false
                setNoDataText("No records - change the light level")
                xAxis.position = XAxis.XAxisPosition.BOTTOM
                xAxis.setLabelCount(4, false)
                axisLeft.axisMinimum = 0f
            }
        },
        update = { chart ->
            // the threshold line follows the user setting of the main guard
            chart.axisLeft.removeAllLimitLines()
            chart.axisLeft.addLimitLine(
                LimitLine(threshold, "threshold ${threshold.formatLux()} lux").apply {
                    lineColor = ALARM_COLOR
                    lineWidth = 1.5f
                    enableDashedLine(12f, 8f, 0f)
                }
            )
            // update is called on every change of records - that is, after every INSERT
            if (records.isEmpty()) {
                chart.clear()
                return@AndroidView
            }
            // A Float cannot hold Unix time in milliseconds, so X is seconds from the first point
            val start = records.first().timestamp
            val entries = records.map { Entry((it.timestamp - start) / 1000f, it.sensorValue) }
            val dataSet = LineDataSet(entries, DATA_SET_LABEL).apply {
                color = LINE_COLOR
                lineWidth = 2f
                setDrawValues(false)
                circleRadius = 3.5f
                setDrawCircleHole(false)
                // points where the alarm fired are red
                circleColors = records.map { if (it.actionTriggered) ALARM_COLOR else LINE_COLOR }
            }
            chart.xAxis.valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String =
                    TimeFormatter.time(start + (value * 1000).toLong())
            }
            chart.data = LineData(dataSet)
            chart.invalidate()      // redraw with the new data
        }
    )
}

@Preview(showBackground = true, heightDp = 240)
@Composable
private fun LightLineChartPreview() {
    val now = System.currentTimeMillis()
    val records = listOf(3f, 4f, 30f, 60f, 20f, 5f).mapIndexed { i, lux ->
        SensorRecord(id = i.toLong(), timestamp = now + i * 2000L, sensorValue = lux, actionTriggered = i == 3)
    }
    SafeBoxTheme { LightLineChart(records, threshold = 15f) }
}
