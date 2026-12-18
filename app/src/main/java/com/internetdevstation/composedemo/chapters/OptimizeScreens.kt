package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold

/**
 * 重组计数器：每次本组合成功执行后加一。
 * 父级重组但本组件被"跳过"时，计数不变——观察跳过的可视化工具。
 */
@Composable
private fun RecountBadge() {
    var recompositions by remember { mutableIntStateOf(0) }
    // SideEffect：每次本组合成功执行后跑一次，且不触发新一轮重组——适合统计重组次数
    SideEffect { recompositions++ }
    Text(
        "重组 $recompositions 次??",
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.secondary,
    )
}

/**
 * 第 4 篇：重组观察。
 * 点击按钮只改变 clicks；静态子组件不读它，所以被跳过；读它的子组件重组。
 */
@Composable
fun RecomposeDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第4篇：重组观察", onBack = onBack) {
        DemoColumn {
            ChapterTag("第4篇")

            var clicks by remember { mutableIntStateOf(0) }

            Text("观察下面三个计数器：", style = MaterialTheme.typography.titleMedium)
            RecountBadge() // 本页根组合
            Button(onClick = { clicks++ }) { Text("点击（$clicks）") }

            // 不读任何状态的子组件：父级重组时它会被跳过
            StaticChild()
            // 读 clicks 的子组件：clicks 变化时才重组
            ReadingChild(clicks)

            Text(
                "预期：点按钮时，本页与 ReadingChild 的计数增长，StaticChild 保持不动。" +
                    "Compose 的智能重组按\"读了什么状态\"决定谁需要更新。",
                style = MaterialTheme.typography.bodySmall,
            )

            HorizontalDivider()

            Text(
                "重组是乐观的：组合可能在执行中被取消（如状态再次变化），" +
                    "所以组合期间不要放副作用——副作用要用 LaunchedEffect / SideEffect（第 13 篇）。",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun StaticChild() {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text("StaticChild：不读任何状态", style = MaterialTheme.typography.titleMedium)
        RecountBadge()
    }
}

@Composable
private fun ReadingChild(clicks: Int) {
    Column(Modifier.padding(vertical = 4.dp)) {
        Text("ReadingChild：读了 clicks = $clicks", style = MaterialTheme.typography.titleMedium)
        RecountBadge()
    }
}

// ---------- 第 33 篇：稳定性 ----------

/** tags 是 List，Compose 无法静态判定它稳定 → 这个类不稳定 */
data class UnstableProfile(val name: String, val tags: List<String>)

/** @Immutable 向编译器承诺：值不会变 → 参数相等时可跳过 */
@Immutable
data class StableProfile(val name: String, val tags: List<String>)

@Composable
private fun UnstableRow(profile: UnstableProfile) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("[unstable] ${profile.name}，标签：${profile.tags}")
            RecountBadge()
        }
    }
}

@Composable
private fun StableRow(profile: StableProfile) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text("[stable] ${profile.name}，标签：${profile.tags}")
            RecountBadge()
        }
    }
}

/**
 * 第 33 篇：性能优化——稳定性与跳过。
 * 两个 Card 的数据完全没变，但 unstable 的行每次都跟着父级重组，stable 的行被跳过。
 */
@Composable
fun PerformanceDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第33篇：稳定性与跳过", onBack = onBack) {
        DemoColumn {
            ChapterTag("第33篇")

            // ticker 只用来触发父级重组，不传给子组件——用来观察子组件是否被跳过
            var ticker by remember { mutableIntStateOf(0) }
            val unstable = remember { UnstableProfile("小明", listOf("vip", "new")) }
            val stable = remember { StableProfile("小红", listOf("vip")) }

            Button(onClick = { ticker++ }) { Text("触发父级重组（第 $ticker 次）") }
            Text("两个 Card 的数据都没变：", style = MaterialTheme.typography.bodyMedium)

            // 每次父级重组都跟着重组
            UnstableRow(unstable)
            // @Immutable + 参数相等 → 被跳过
            StableRow(stable)

            Text(
                "预期：unstable 行每次父级重组都会跟着重组（List 类型编译器无法保证不可变，" +
                    "无法静态判定参数相等）；stable 行被跳过。\n" +
                    "修复手段：给数据类加 @Immutable、用 kotlinx.collections.immutable 的 ImmutableList，" +
                    "或在稳定性配置里把 List 标记为稳定。详见第 33 篇。",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
