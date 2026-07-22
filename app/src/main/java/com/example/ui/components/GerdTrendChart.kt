package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.SymptomRecord
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun GerdTrendChart(
    symptoms: List<SymptomRecord>,
    modifier: Modifier = Modifier
) {
    // 获取过去7天的日期
    val calendar = Calendar.getInstance()
    val sdf = SimpleDateFormat("MM-dd", Locale.CHINA)
    val dayFormat = SimpleDateFormat("E", Locale.CHINA) // 周一、周二...

    val last7Days = (0..6).map { i ->
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -i)
        cal
    }.reversed()

    // 统计过去7天每天的最大严重程度
    val severityByDay = last7Days.map { cal ->
        val dayStart = cal.clone() as Calendar
        dayStart.set(Calendar.HOUR_OF_DAY, 0)
        dayStart.set(Calendar.MINUTE, 0)
        dayStart.set(Calendar.SECOND, 0)
        dayStart.set(Calendar.MILLISECOND, 0)

        val dayEnd = dayStart.clone() as Calendar
        dayEnd.add(Calendar.DAY_OF_YEAR, 1)

        val daySymptoms = symptoms.filter {
            it.timestamp >= dayStart.timeInMillis && it.timestamp < dayEnd.timeInMillis
        }

        val maxSeverity = if (daySymptoms.isEmpty()) 0 else daySymptoms.maxOf { it.severity }
        maxSeverity
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val neutralTextColor = Color(0xFF64748B)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
            .background(Color.White, RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "近 7 日反流严重度趋势",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(primaryColor, RoundedCornerShape(50))
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "反流积分 (0-5分)",
                    fontSize = 12.sp,
                    color = neutralTextColor
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val paddingLeft = 30.dp.toPx()
                val paddingRight = 10.dp.toPx()
                val paddingTop = 10.dp.toPx()
                val paddingBottom = 25.dp.toPx()

                val chartWidth = width - paddingLeft - paddingRight
                val chartHeight = height - paddingTop - paddingBottom

                val maxVal = 5f
                val stepX = chartWidth / 6f

                // 1. 绘制横向网格线 (0到5层)
                for (i in 0..5) {
                    val y = paddingTop + chartHeight - (i.toFloat() / maxVal) * chartHeight
                    drawLine(
                        color = Color(0xFFF1F5F9),
                        start = Offset(paddingLeft, y),
                        end = Offset(width - paddingRight, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // 2. 绘制折线轨迹
                val points = mutableListOf<Offset>()
                for (i in 0..6) {
                    val valY = severityByDay[i].toFloat()
                    val x = paddingLeft + i * stepX
                    val y = paddingTop + chartHeight - (valY / maxVal) * chartHeight
                    points.add(Offset(x, y))
                }

                val path = Path()
                path.moveTo(points[0].x, points[0].y)
                for (i in 1 until points.size) {
                    path.lineTo(points[i].x, points[i].y)
                }

                // 绘制填充渐变 (可选描边下方的微弱渐变)
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(points.last().x, paddingTop + chartHeight)
                    lineTo(points.first().x, paddingTop + chartHeight)
                    close()
                }
                drawPath(
                    path = fillPath,
                    color = primaryColor.copy(alpha = 0.08f)
                )

                // 绘制折线本身
                drawPath(
                    path = path,
                    color = primaryColor,
                    style = Stroke(width = 3.dp.toPx())
                )

                // 3. 绘制数据节点圆圈
                for (i in 0..6) {
                    val pt = points[i]
                    val severity = severityByDay[i]

                    // 绘制节点 (如果有值，则涂上醒目彩色，没发生则浅色小圈)
                    if (severity > 0) {
                        drawCircle(
                            color = primaryColor,
                            radius = 6.dp.toPx(),
                            center = pt
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 3.dp.toPx(),
                            center = pt
                        )
                    } else {
                        drawCircle(
                            color = Color(0xFFCBD5E1),
                            radius = 4.dp.toPx(),
                            center = pt
                        )
                    }
                }

                // 4. 利用 drawIntoCanvas 进行所有的文本标绘 (隔离原生 Android 文本渲染，避免类型推导缺陷)
                drawIntoCanvas { canvas ->
                    val nativeCanvas = canvas.nativeCanvas

                    // 绘制纵轴数字刻度线数值
                    val scalePaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#94A3B8")
                        textSize = 9.dp.toPx()
                        textAlign = android.graphics.Paint.Align.RIGHT
                    }
                    for (i in 0..5) {
                        val y = paddingTop + chartHeight - (i.toFloat() / maxVal) * chartHeight
                        nativeCanvas.drawText(
                            i.toString(),
                            paddingLeft - 8.dp.toPx(),
                            y + 3.dp.toPx(),
                            scalePaint
                        )
                    }

                    // 绘制底部横向星期与日期文案
                    val datePaint = android.graphics.Paint().apply {
                        color = android.graphics.Color.parseColor("#64748B")
                        textSize = 9.dp.toPx()
                        textAlign = android.graphics.Paint.Align.CENTER
                    }

                    for (i in 0..6) {
                        val pt = points[i]
                        val dayCal = last7Days[i]
                        val dayLabelStr = when(dayCal.get(Calendar.DAY_OF_WEEK)) {
                            Calendar.MONDAY -> "一"
                            Calendar.TUESDAY -> "二"
                            Calendar.WEDNESDAY -> "三"
                            Calendar.THURSDAY -> "四"
                            Calendar.FRIDAY -> "五"
                            Calendar.SATURDAY -> "六"
                            Calendar.SUNDAY -> "日"
                            else -> ""
                        }
                        val dateLabelStr = sdf.format(dayCal.time)

                        // 绘制星期
                        nativeCanvas.drawText(
                            "周$dayLabelStr",
                            pt.x,
                            height - 12.dp.toPx(),
                            datePaint
                        )
                        // 绘制具体日期
                        nativeCanvas.drawText(
                            dateLabelStr,
                            pt.x,
                            height,
                            datePaint
                        )
                    }
                }
            }
        }
    }
}
