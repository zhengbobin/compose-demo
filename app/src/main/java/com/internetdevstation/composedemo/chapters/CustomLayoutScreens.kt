package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold
import kotlin.math.max

/**
 * 第 27 篇：手写流式布局。
 * Layout 的三个步骤：measure 子项 -> 计算自己的尺寸 -> 摆放子项。
 * 这里实现一个简单的标签流：放不下就换行。
 */
@Composable
fun SimpleFlowRow(
    modifier: Modifier = Modifier,
    horizontalGap: Dp = 8.dp,
    verticalGap: Dp = 8.dp,
    content: @Composable () -> Unit,
) {
    // measurables = 待测子项列表；constraints = 父级给的宽高限制
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        // Dp 是密度无关像素，measure/place 用 px，所以要 roundToPx 转换
        val gap = horizontalGap.roundToPx()
        val vGap = verticalGap.roundToPx()
        // 1. 测量：放宽 min 约束，让子项按自身内容取尺寸
        // 测量：放宽最小约束让子项按自身内容取尺寸，得到 Placeable（已测好的子项）
        val placeables = measurables.map { it.measure(constraints.copy(minWidth = 0, minHeight = 0)) }

        // 2. 计算尺寸：逐个摆放，放不下换行
        var x = 0
        var y = 0
        var rowHeight = 0
        placeables.forEach { p ->
            if (x + p.width > constraints.maxWidth && x > 0) {
                x = 0
                y += rowHeight + vGap
                rowHeight = 0
            }
            x += p.width + gap
            rowHeight = max(rowHeight, p.height)
        }
        val totalHeight = y + rowHeight

        // 3. 摆放：同样的换行逻辑，把每个子项放到最终位置
        // 摆放：先声明自己最终多大，再在 lambda 里逐个 place 子项
        layout(constraints.maxWidth, totalHeight) {
            var px = 0
            var py = 0
            var prh = 0
            placeables.forEach { p ->
                if (px + p.width > constraints.maxWidth && px > 0) {
                    px = 0
                    py += prh + vGap
                    prh = 0
                }
                // place 决定子项左上角坐标；坐标原点在父容器左上角
                p.place(px, py)
                px += p.width + gap
                prh = max(prh, p.height)
            }
        }
    }
}

@Composable
private fun Tag(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = Modifier
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
    )
}

@Composable
fun CustomLayoutDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第27、28篇：自定义布局", onBack = onBack) {
        DemoColumn {
            ChapterTag("第27、28篇")

            Text("手写 SimpleFlowRow：放不下自动换行", style = MaterialTheme.typography.titleMedium)
            SimpleFlowRow(modifier = Modifier.fillMaxWidth()) {
                listOf(
                    "Compose", "重组", "状态提升", "副作用", "Navigation",
                    "性能优化", "Canvas", "手势", "MVI", "Baseline Profile",
                ).forEach { Tag( it) }
            }

            HorizontalDivider()

            Text(
                "Layout 的三个步骤：\n" +
                    "1. measure：给每个子项施加约束，得到 Placeable\n" +
                    "2. 计算自己的尺寸：这里按换行后的宽高 reportSize\n" +
                    "3. layout(...) { place() }：确定每个子项的最终位置\n" +
                    "测量与摆放走同样的换行逻辑——先算总高度，再逐个放置。",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "试一试：改变窗口宽度（分屏/旋转），标签会按新宽度重新换行。",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
