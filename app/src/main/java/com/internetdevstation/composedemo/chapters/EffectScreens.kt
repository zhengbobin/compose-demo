package com.internetdevstation.composedemo.chapters

import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold
import kotlin.time.Duration.Companion.milliseconds

/**
 * 第 13、29 篇：副作用三件套。
 * LaunchedEffect / DisposableEffect / rememberCoroutineScope。
 */
@Composable
fun EffectsDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第13、29篇：副作用", onBack = onBack) {
        DemoColumn {
            ChapterTag("第13、29篇")

            // 1. LaunchedEffect：key 变化时取消旧协程、重启新协程
            Text("LaunchedEffect：key 变化重启", style = MaterialTheme.typography.titleMedium)
            var restartKey by remember { mutableIntStateOf(0) }
            var seconds by remember { mutableIntStateOf(0) }
            LaunchedEffect(restartKey) {
                while (true) {
                    delay(1000)
                    seconds++
                }
            }
            Text("计时：${seconds}s（key = $restartKey）")
            OutlinedButton(onClick = { restartKey++; seconds = 0 }) { Text("重启计时器") }
            Text(
                "离开本页时协程自动取消，不需要手动 cancel——这是 LaunchedEffect 的核心价值。",
                style = MaterialTheme.typography.bodySmall,
            )

            HorizontalDivider()

            // 2. DisposableEffect：注册与注销成对出现
            Text("DisposableEffect：注册/注销成对", style = MaterialTheme.typography.titleMedium)
            val events = remember { mutableStateListOf<String>() }
            DisposableEffect(Unit) {
                events.add("订阅已注册（进入本页时）")
                onDispose {
                    events.add("订阅已注销（离开本页时）")
                }
            }
            events.forEach { event ->
                Text(event, style = MaterialTheme.typography.bodySmall)
            }

            HorizontalDivider()

            // 3. rememberCoroutineScope：在事件回调里启动协程
            Text("rememberCoroutineScope：回调里起协程", style = MaterialTheme.typography.titleMedium)
            val scope = rememberCoroutineScope()
            var done by remember { mutableStateOf(false) }
            // 回调不是组合作用域，不能直接调 suspend 函数，所以用 scope.launch 起协程
            Button(onClick = {
                done = false
                scope.launch {
                    delay(2000.milliseconds)
                    done = true
                }
            }) { Text("模拟异步请求") }
            if (done) {
                Text("请求完成", color = MaterialTheme.colorScheme.primary)
            } else {
                Text("正在请求", color = MaterialTheme.colorScheme.primary)
            }
            Text(
                "onClick 不是组合作用域，不能直接调 suspend 函数，用 rememberCoroutineScope 拿到作用域。",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
