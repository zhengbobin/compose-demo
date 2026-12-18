package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold
import kotlin.math.min

/**
 * 第 23、24 篇：Canvas 绘制。
 * 进度环（drawArc）+ 波形（Path）。绘制是命令式的，与声明式 UI 的思维差异在这里最明显。
 */
@Composable
fun CanvasDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第23、24篇：Canvas 绘制", onBack = onBack) {
        DemoColumn {
            ChapterTag("第23、24篇")

            // 1. 进度环
            Text("进度环：drawArc", style = MaterialTheme.typography.titleMedium)
            var progress by rememberSaveable { mutableFloatStateOf(0.6f) }
            // Canvas lambda 在绘制阶段执行：这里能拿到 size，画的是命令式指令
            Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                val stroke = 16f
                // 取宽高较小者做直径，保证是正圆（否则会被拉成椭圆）
                val diameter = min(size.width, size.height) - stroke
                val topLeft = Offset(
                    (size.width - diameter) / 2f,
                    (size.height - diameter) / 2f,
                )
                val arcSize = Size(diameter, diameter)
                // 底环
                drawArc(
                    color = Color(0x332563EB),
                    // -90° 从 12 点方向开始（0° 是 3 点方向）
                    startAngle = -90f,
                    sweepAngle = 360f,
                    // false 画空心弧（环）；true 会连到圆心变成扇形
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                // 进度弧：progress 变化触发 Canvas 所在组合重绘
                drawArc(
                    color = Color(0xFF2563EB),
                    // -90° 从 12 点方向开始（0° 是 3 点方向）
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    // false 画空心弧（环）；true 会连到圆心变成扇形
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )

            }
            Slider(value = progress, onValueChange = { progress = it })
            Text("进度：${(progress * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)

            HorizontalDivider()

            // 2. 波形
            Text("波形：Path + quadraticTo", style = MaterialTheme.typography.titleMedium)
            var amplitude by rememberSaveable { mutableFloatStateOf(24f) }
            Canvas(modifier = Modifier.fillMaxWidth().height(96.dp)) {
                val midY = size.height / 2f
                val step = 24f
                // Path 是绘制路径：把多段线/曲线组合成一个形状
                val path = Path()
                path.moveTo(0f, midY)
                var x = 0f
                while (x < size.width) {
                    // 二阶贝塞尔：(x1,y1) 是控制点，(x2,y2) 是终点，四个都是 Float 参数
                    path.quadraticTo(
                        x1 = x + step / 2f,
                        y1 = midY - amplitude,
                        x2 = x + step,
                        y2 = midY,
                    )
                    x += step
                }
                drawPath(
                    path = path,
                    color = Color(0xFF2563EB),
                    style = Stroke(width = 4f, cap = StrokeCap.Round),
                )
            }
            Slider(
                value = amplitude,
                onValueChange = { amplitude = it },
                valueRange = 0f..40f,
            )
            Text("振幅：${amplitude.toInt()}", style = MaterialTheme.typography.bodySmall)

            HorizontalDivider()

            Text(
                "要点：\n" +
                    "1. Canvas 的 lambda 在绘制阶段执行，读状态（progress/amplitude）会触发重绘\n" +
                    "2. drawArc 的坐标要自己算正方形内切，否则圆会变椭圆\n" +
                    "3. Path 用贝塞尔曲线组合复杂图形；高频动画建议配合图形层优化（第 33 篇）",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
