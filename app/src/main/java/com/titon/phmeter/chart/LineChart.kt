package com.titon.phmeter.chart

import android.graphics.Paint
import android.graphics.Path
import com.jjoe64.graphview.DefaultLabelFormatter
import com.jjoe64.graphview.GraphView
import com.jjoe64.graphview.GridLabelRenderer
import com.jjoe64.graphview.series.DataPoint
import com.jjoe64.graphview.series.LineGraphSeries
import com.jjoe64.graphview.series.PointsGraphSeries
import com.titon.phmeter.R
import com.titon.phmeter.utility.dip
import com.titon.phmeter.utility.dp
import com.titon.phmeter.utility.getFont
import java.util.*
import kotlin.math.round

class LineChart(
    private val gv: GraphView,
    isTooltipEnabled: Boolean = false,
    isScrollable: Boolean = false,
    isScalable: Boolean = false
) {

    private val zeroMarker = LineGraphSeries<DataPoint>()
    private val dataSeries = LineGraphSeries<DataPoint>()
    private val tooltip = PointsGraphSeries<DataPoint>()

    private var tooltipPoint: DataPoint? = null

    init {
        gv.viewport.isXAxisBoundsManual = true
        gv.viewport.isYAxisBoundsManual = true
        gv.viewport.setMinY(0.0)
        gv.viewport.setMaxY(9.0)
        gv.viewport.setMinX(0.0)
        gv.viewport.setMaxX(9.0)
        gv.viewport.isScalable = isScalable
        gv.viewport.isScrollable = isScrollable

        gv.gridLabelRenderer.gridStyle = GridLabelRenderer.GridStyle.NONE
        gv.gridLabelRenderer.gridColor = gv.context.getColor(R.color.text_default)
        gv.gridLabelRenderer.horizontalLabelsColor = gv.context.getColor(R.color.text_default)
        gv.gridLabelRenderer.verticalLabelsColor = gv.context.getColor(R.color.text_default)
        gv.gridLabelRenderer.numHorizontalLabels = 3
        gv.gridLabelRenderer.numVerticalLabels = 2
        gv.gridLabelRenderer.verticalLabelsSpace = 2.dip
        gv.gridLabelRenderer.horizontalLabelsSpace = 3.5.dip
        gv.gridLabelRenderer.textSize = 10.dp
        gv.gridLabelRenderer.isHighlightZeroLines = false
        gv.gridLabelRenderer.verticalLabelsAlign = Paint.Align.LEFT
        gv.gridLabelRenderer.verticalLabelsVAlign = GridLabelRenderer.VerticalLabelsVAlign.MID
        gv.gridLabelRenderer.setHumanRounding(false, false)
        gv.gridLabelRenderer.labelFormatter = object : DefaultLabelFormatter() {
            override fun formatLabel(value: Double, isValueX: Boolean): String {
                return if (isValueX) {
                    "%d".format(Locale.US, round(value).toInt())
                } else {
                    "%.1f".format(Locale.US, value.toFloat())
                }
            }
        }

        zeroMarker.apply {
            dataPointsRadius = 0f
            color = gv.context.getColor(R.color.disabled)
            setCustomPaint(Paint().apply {
                strokeCap = Paint.Cap.ROUND
                style = Paint.Style.STROKE
                color = gv.context.getColor(R.color.disabled)
                strokeWidth = 1.75f
            })
            appendData(DataPoint(0.0, 0.0), false, 2)
            appendData(DataPoint(9.0, 0.0), false, 2)
        }

        dataSeries.apply {
            dataPointsRadius = 0f
            color = gv.context.getColor(R.color.primary)
            thickness = 1.9.dip
            isDrawBackground = true
            backgroundColor = gv.context.getColor(R.color.primary_quarter_transparent)
        }

        gv.addSeries(zeroMarker)
        gv.addSeries(dataSeries)

        if (isTooltipEnabled) {
            tooltip.apply {
                val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = gv.context.getColor(R.color.yellow)
                    style = Paint.Style.FILL
                }
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = gv.context.getColor(R.color.transparent)
                    style = Paint.Style.FILL
                }
                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = gv.context.getColor(R.color.text_default)
                    textSize = 12.dp
                    typeface = gv.context.getFont(R.font.dm_sans)
                }

                val strokePath = Path()
                val bgPath = Path()

                val triangleHeight: Float = 6.dp
                val triangleWidth: Float = 12.dp
                val strokeWidth: Float = 1.5.dp
                val cornerRadius: Float = 4.dp

                setCustomShape { canvas, _, x, y, dataPoint ->
                    val l = x - 40.dp
                    val r = x + 40.dp
                    val t = y - 52.dp

                    canvas.drawRoundRect(
                        l, t, r,
                        y - triangleHeight,
                        cornerRadius,
                        cornerRadius,
                        strokePaint
                    )

                    strokePath.reset()
                    strokePath.moveTo(x, y)
                    strokePath.lineTo(
                        x - triangleWidth / 2 - strokeWidth,
                        y - triangleHeight - strokeWidth
                    )
                    strokePath.lineTo(
                        x + triangleWidth / 2 + strokeWidth,
                        y - triangleHeight - strokeWidth
                    )
                    strokePath.lineTo(x, y)
                    strokePath.close()

                    canvas.drawPath(strokePath, strokePaint)

                    canvas.drawRoundRect(
                        l + strokeWidth,
                        t + strokeWidth,
                        r - strokeWidth,
                        y - triangleHeight - strokeWidth,
                        cornerRadius - strokeWidth / 2,
                        cornerRadius - strokeWidth / 2,
                        bgPaint
                    )

                    bgPath.reset()
                    bgPath.moveTo(x, y - 1.5f * strokeWidth)
                    bgPath.lineTo(
                        x - triangleWidth / 2 + strokeWidth / 2,
                        y - triangleHeight - strokeWidth - 1
                    )
                    bgPath.lineTo(
                        x + triangleWidth / 2 - strokeWidth / 2,
                        y - triangleHeight - strokeWidth - 1
                    )
                    bgPath.lineTo(x, y - 1.5f * strokeWidth)
                    bgPath.close()

                    canvas.drawPath(bgPath, bgPaint)

                    canvas.drawText(
                        "x : ${"%.2f".format(dataPoint.x, Locale.US)}",
                        l + 8.dp,
                        t + 17.dp,
                        textPaint
                    )

                    canvas.drawText(
                        "y : ${"%.2f".format(dataPoint.y, Locale.US)}",
                        l + 8.dp,
                        t + 35.dp,
                        textPaint
                    )
                }
            }

            gv.addSeries(tooltip)

            dataSeries.setOnDataPointTapListener { _, dataPoint ->
                tooltipPoint = DataPoint(dataPoint.x, dataPoint.y)
                tooltip.resetData(arrayOf(tooltipPoint))
            }

            dataSeries.setOnBlankPointTapListener {
                tooltip.resetData(arrayOf())
                tooltipPoint = null
            }
        }

    }

    fun setData(data: List<DataPoint>) {
        dataSeries.resetData(data.toTypedArray())
    }

    fun addData(data: DataPoint) {
        dataSeries.appendData(data, true, 100)
    }

    fun setMinX(minX: Double) {
        gv.viewport.setMinX(minX)
        zeroMarker.resetData(
            arrayOf(
                DataPoint(minX, 0.0),
                DataPoint(gv.viewport.getMaxX(true), 0.0),
            )
        )
    }

    fun setMaxX(maxX: Double) {
        gv.viewport.setMaxY(maxX)
        zeroMarker.resetData(
            arrayOf(
                DataPoint(gv.viewport.getMinX(true), 0.0),
                DataPoint(maxX, 0.0),
            )
        )
    }

    fun setMinY(minY: Double) {
        gv.viewport.setMinY(minY)
    }

    fun setMaxY(maxY: Double) {
        gv.viewport.setMaxY(maxY)
    }

    fun setLineWidth(width: Int) {
        dataSeries.thickness = width
    }

}