package com.example.csmetrics.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.csmetrics.data.remote.PlayerRatingModel
import com.example.csmetrics.ui.theme.CsFailure
import com.example.csmetrics.ui.theme.CsPrem_Purple
import com.example.csmetrics.ui.theme.CsTextPrimary
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ShowRadar(
    player: PlayerRatingModel,
    comparison: PlayerRatingModel
) {
    fun getNormalizedStats(model: PlayerRatingModel): List<Float> {
        return listOf(
            model.fAimStat.coerceIn(0.0, 100.0).toFloat(),
            model.fPositioningStat.coerceIn(0.0, 100.0).toFloat(),
            model.fUtilityStat.coerceIn(0.0, 100.0).toFloat(),
            ((model.fClutchStat / 0.2) * 100.0).coerceIn(0.0, 100.0).toFloat(),
            ((model.fOpeningStat / 0.015) * 100.0).coerceIn(0.0, 100.0).toFloat()
        )
    }

    val playerStats = getNormalizedStats(player)
    val comparisonStats = getNormalizedStats(comparison)

    val labels = listOf("Aim", "Positioning", "Utility", "Clutch", "Opening")
    val numPoints = labels.size
    val maxStatValue = 100f
    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        val maxRadius = size.width.coerceAtMost(size.height) / 2
        val angleStep = (2 * Math.PI) / numPoints
        val rotationOffset = -Math.PI / 2

        val numRings = 4
        for (ring in 1..numRings) {
            val ringRadius = maxRadius * (ring.toFloat() / numRings)
            val ringPath = Path()

            for (i in 0 until numPoints) {
                val angle = i * angleStep + rotationOffset
                val x = center.x + ringRadius * cos(angle).toFloat()
                val y = center.y + ringRadius * sin(angle).toFloat()

                if (i == 0) ringPath.moveTo(x, y) else ringPath.lineTo(x, y)
            }
            ringPath.close()
            drawPath(
                path = ringPath,
                color = Color.LightGray.copy(alpha = 0.5f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        for (i in 0 until numPoints) {
            val angle = i * angleStep + rotationOffset
            val endX = center.x + maxRadius * cos(angle).toFloat()
            val endY = center.y + maxRadius * sin(angle).toFloat()

            drawLine(
                color = Color.LightGray.copy(alpha = 0.7f),
                start = center,
                end = Offset(endX, endY),
                strokeWidth = 1.dp.toPx()
            )

            val labelText = labels[i]
            val textLayoutResult = textMeasurer.measure(
                text = labelText,
                style = TextStyle(
                    color = CsTextPrimary,
                    fontSize = 14.sp
                )
            )

            val labelRadius = maxRadius + 24.dp.toPx()
            val labelX = center.x + labelRadius * cos(angle).toFloat() - (textLayoutResult.size.width / 2)
            val labelY = center.y + labelRadius * sin(angle).toFloat() - (textLayoutResult.size.height / 2)

            drawText(textLayoutResult, topLeft = Offset(labelX, labelY))
        }

        fun buildStatPath(stats: List<Float>): Path {
            val path = Path()
            for (i in 0 until numPoints) {
                val statRadius = maxRadius * (stats[i] / maxStatValue)
                val angle = i * angleStep + rotationOffset
                val x = center.x + statRadius * cos(angle).toFloat()
                val y = center.y + statRadius * sin(angle).toFloat()

                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            return path
        }

        val comparisonPath = buildStatPath(comparisonStats)
        val comparisonColor = CsPrem_Purple
        drawPath(
            path = comparisonPath,
            color = comparisonColor.copy(alpha = 0.25f)
        )
        drawPath(
            path = comparisonPath,
            color = comparisonColor.copy(alpha = 0.8f),
            style = Stroke(width = 2.dp.toPx())
        )

        val playerPath = buildStatPath(playerStats)
        val playerColor = CsFailure
        drawPath(
            path = playerPath,
            color = playerColor.copy(alpha = 0.4f)
        )
        drawPath(
            path = playerPath,
            color = playerColor,
            style = Stroke(width = 2.dp.toPx())
        )
    }
}