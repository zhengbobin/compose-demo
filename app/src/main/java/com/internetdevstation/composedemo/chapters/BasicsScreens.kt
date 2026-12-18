package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold

/**
 * 第 3、7 篇：组合函数与状态基础。
 * remember 让值跨重组存活；derivedStateOf 只在派生值变化时触发下游重组。
 */
@Composable
fun CounterDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第3、7篇：计数器与状态", onBack = onBack) {
        DemoColumn {
            ChapterTag("第3、7篇")

            // by 是属性委托：读写 count 自动转成 state.value；mutableIntStateOf 避免装箱
            // remember 让状态跨重组存活；普通变量每次重组都会重置，改了也不会触发刷新
            var count by remember { mutableIntStateOf(0) }
            // derivedStateOf：只有结果（奇/偶）变化才通知下游，count 频繁变但偶奇没变时不重组
            val isEven by remember { derivedStateOf { count % 2 == 0 } }

            Text("计数器", style = MaterialTheme.typography.titleMedium)
            Text(
                "当前值：$count（${if (isEven) "偶数" else "奇数"}）",
                style = MaterialTheme.typography.headlineMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // 改 State 会触发读它的组合重新执行——这就是 Compose 的响应式刷新
                Button(onClick = { count++ }) { Text("+1") }
                OutlinedButton(onClick = { count = 0 }) { Text("清零") }
            }

            HorizontalDivider()

            Text("要点", style = MaterialTheme.typography.titleMedium)
            Text(
                "1. remember { mutableIntStateOf(0) }：值跨重组存活，变化时触发读它的组件重组\n" +
                    "2. 直接改普通变量不触发重组——这就是\"改了不刷新\"的根源\n" +
                    "3. derivedStateOf：只有偶奇切换时，这行文字才重组，计数变化不影响它",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * 第 8 篇：状态提升。
 * Stepper 是无状态组件，状态在父级；同一个状态驱动数字和进度条两个视图。
 */
@Composable
private fun Stepper(
    count: Int,
    onCountChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
//        horizontalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(onClick = { onCountChange(count - 1) }) { Text("-") }
        Text(
            "$count",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Button(onClick = { onCountChange(count + 1) }) { Text("+") }
    }
}

@Composable
fun HoistingDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第8篇：状态提升", onBack = onBack) {
        DemoColumn {
            ChapterTag("第8篇")

            // by 是属性委托：读写 count 自动转成 state.value；mutableIntStateOf 避免装箱
            // remember 让状态跨重组存活；普通变量每次重组都会重置，改了也不会触发刷新
            var count by remember { mutableIntStateOf(0) }

            Text("无状态组件 Stepper：状态由父级提供，事件往上传", style = MaterialTheme.typography.titleMedium)
            // coerceIn 把值限制在 0..10；状态留在父级，子组件只拿值+回调（状态提升）
            Stepper(count = count, onCountChange = { count = it.coerceIn(0, 10) })

            Text("同一个状态驱动的进度条：", style = MaterialTheme.typography.bodyMedium)
            LinearProgressIndicator(
                // lambda 版 progress 在绘制阶段读取，动画更顺滑（第 33 篇性能点）
                progress = { count / 10f },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("进度：${count * 10}%")

            HorizontalDivider()

            Text(
                "状态提升三步：\n" +
                    "1. 把状态移到调用方（父组件持有 count）\n" +
                    "2. 组件只接值 + 回调，变成可复用、可预览的无状态组件\n" +
                    "3. 单向数据流：状态往下、事件往上",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * 第 14 篇：remember vs rememberSaveable。
 * 旋转屏幕：remember 归零，rememberSaveable 保留（自动写入 Bundle）。
 */
@Composable
fun SavedStateDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第14篇：remember vs rememberSaveable", onBack = onBack) {
        DemoColumn {
            ChapterTag("第14篇")

            // remember：旋转屏幕（配置变更）时组合重建，值丢失
            var plain by remember { mutableStateOf(0) }
            // rememberSaveable：额外写入 Bundle，旋转后能恢复，但值必须可序列化
            var saved by rememberSaveable { mutableStateOf(0) }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { plain++ }) { Text("remember：$plain") }
                Button(onClick = { saved++ }) { Text("rememberSaveable：$saved") }
            }

            HorizontalDivider()

            Text(
                "打开系统的\"自动旋转\"，旋转屏幕后对比：\n" +
                    "- remember：值归零（配置变更时组合被丢弃重建）\n" +
                    "- rememberSaveable：值保留（写入 Bundle，恢复时读回）\n" +
                    "注意：rememberSaveable 存的值必须能放进 Bundle（基本类型、可序列化对象）。",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
