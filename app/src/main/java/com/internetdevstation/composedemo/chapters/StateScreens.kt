package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * 第 15、30 篇：ViewModel。
 * 状态放 ViewModel 的 StateFlow 里，屏幕旋转不丢；
 * collectAsStateWithLifecycle 在页面不可见时自动停止收集。
 */
class CounterViewModel : ViewModel() {
    // 下划线开头=内部可写；对外只暴露只读 StateFlow，防止 UI 直接改状态（单一真相源）
    private val _count = MutableStateFlow(0)
    // asStateFlow 把可变的 MutableStateFlow 包装成只读视图
    val count: StateFlow<Int> = _count.asStateFlow()

    // update{} 拿旧值算新值、原子更新；比 value = value + 1 更安全
    fun increment() = _count.update { it + 1 }
    fun reset() = _count.update { 0 }
}

@Composable
fun ViewModelDemo(onBack: () -> Unit) {
    // viewModel() 由框架创建并缓存，旋转屏幕不会重建（生命周期长于组合）
    val vm: CounterViewModel = viewModel()
    // 把 StateFlow 转成 Compose 状态：页面不可见时自动停止收集，省电省资源
    val count by vm.count.collectAsStateWithLifecycle()

    DemoScaffold(title = "第15、30篇：ViewModel", onBack = onBack) {
        DemoColumn {
            ChapterTag("第15、30篇")

            Text("计数：$count", style = MaterialTheme.typography.headlineMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // UI 只发事件（调 ViewModel 方法），不自己保存计数
                Button(onClick = vm::increment) { Text("+1") }
                OutlinedButton(onClick = vm::reset) { Text("清零") }
            }

            HorizontalDivider()

            Text(
                "要点：\n" +
                    "1. 状态在 ViewModel（生命周期长于 UI），旋转屏幕后值不丢\n" +
                    "2. StateFlow 单一真相源，UI 只读 + 发事件\n" +
                    "3. collectAsStateWithLifecycle：跟随生命周期收集，后台不浪费资源\n" +
                    "4. 试验：旋转屏幕，计数保持；对比\"计数器与状态\"示例里 remember 的表现",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * 第 32 篇：MVI 最小实现。
 * 事件进、状态出：UI 只发事件（dispatch），只读状态（state），
 * 所有状态变化收拢在 Machine 里，和第 32 篇文章的架构一一对应。
 */
// sealed（密封）接口：所有事件类型都列在这里，when 分支可穷尽，新增事件编译期会提醒
sealed interface MviEvent {
    // 带参数的事件；下面的 data object 是无参数事件（单例，自带 equals/toString）
    data class Increment(val step: Int) : MviEvent
    data object Reset : MviEvent
}

data class MviState(
    val count: Int = 0,
    val lastAction: String = "无",
)

class MviMachine {
    private val _state = MutableStateFlow(MviState())
    val state: StateFlow<MviState> = _state.asStateFlow()

    fun dispatch(event: MviEvent) {
        when (event) {
            is MviEvent.Increment -> _state.update {
                // data class 的 copy：只改指定字段，其余保持（避免手动逐个赋值）
                it.copy(count = it.count + event.step, lastAction = "+${event.step}")
            }
            is MviEvent.Reset -> _state.update {
                it.copy(count = 0, lastAction = "清零")
            }
        }
    }
}

@Composable
fun MviDemo(onBack: () -> Unit) {
    // 自定义 remember 封装：保证重组时复用同一个 Machine，而不是每次 new
    val machine = rememberMviMachine()
    val state by machine.state.collectAsStateWithLifecycle()

    DemoScaffold(title = "第32篇：MVI 架构", onBack = onBack) {
        DemoColumn {
            ChapterTag("第32篇")

            Text("计数：${state.count}", style = MaterialTheme.typography.headlineMedium)
            Text("最近动作：${state.lastAction}", style = MaterialTheme.typography.bodyMedium)

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { machine.dispatch(MviEvent.Increment(1)) }) { Text("+1") }
                Button(onClick = { machine.dispatch(MviEvent.Increment(5)) }) { Text("+5") }
                OutlinedButton(onClick = { machine.dispatch(MviEvent.Reset) }) { Text("清零") }
            }

            HorizontalDivider()

            Text(
                "单向数据流：\n" +
                    "UI --事件--> Machine --状态--> UI\n" +
                    "所有状态变化集中在一处，事件序列可以打日志追踪，" +
                    "这就是 MVI 对复杂业务流的价值。",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
// 约定：自定义 rememberXxx 函数以 remember 开头，一眼看出是缓存对象
private fun rememberMviMachine(): MviMachine = remember { MviMachine() }
