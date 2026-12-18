package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold

/**
 * 第 5、19 篇：Modifier。
 * 修饰符是链式的、顺序敏感的：background 与 padding 的先后决定效果。
 */
@Composable
fun ModifierDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第5、19篇：Modifier", onBack = onBack) {
        DemoColumn {
            ChapterTag("第5、19篇")

            Text("同样的两个修饰符，顺序不同，效果完全不同：", style = MaterialTheme.typography.titleMedium)

            Box(
                // 背景在前：先画背景再 padding，背景填满整个区域（含内边距）
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .padding(16.dp),
            ) {
                Text("background 在前：背景包住 padding 区域")
            }

            Box(
                // padding 在前：先留白再画背景，背景只包住内容，四周是透明留白
                modifier = Modifier
                    .padding(16.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
                Text("padding 在前：背景只包住文字，四周留白")
            }

            HorizontalDivider()

            Text("点击热区与视觉范围", style = MaterialTheme.typography.titleMedium)

            var clicked by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .background(Color(0x332563EB))
                    // clickable 放在最后：点击热区 = 当前整块区域（含背景）
                    .clickable { clicked = !clicked },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    if (clicked) "被点击了：可点区域 = 背景区域"
                    else "点我试试：clickable 在 background 之后",
                )
            }

            Text(
                "Modifier 从外到内逐层包裹：排在后面的修饰符作用在更内层。" +
                    "clickable 放在 background 之后，可点击区域与视觉区域一致；" +
                    "反过来点击热区会大于视觉区域。",
                style = MaterialTheme.typography.bodySmall,
            )

            HorizontalDivider()

            Text("Lambda 版修饰符：把读取推迟到布局/绘制阶段", style = MaterialTheme.typography.titleMedium)
            Text(
                "Modifier.offset { ... } 与 graphicsLayer { ... } 的 lambda 版本在布局或绘制阶段" +
                    "才读取状态，高频动画场景可以跳过重组，这是第 33 篇的性能要点之一。",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
