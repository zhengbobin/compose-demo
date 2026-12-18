package com.internetdevstation.composedemo.chapters

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
 * 第 21、22 篇：动画。
 * AnimatedVisibility（进出场）、animate*AsState（属性过渡）、Animatable（可控时间轴）。
 */
@Composable
fun AnimationDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第21、22篇：动画", onBack = onBack) {
        DemoColumn {
            ChapterTag("第21、22篇")

            // 1. AnimatedVisibility
            Text("AnimatedVisibility：进出场动画", style = MaterialTheme.typography.titleMedium)
            var visible by remember { mutableStateOf(true) }

            AnimatedVisibility(
                visible = visible,
                // "+" 组合多个动画：淡入+垂直展开；退场反之
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) { Text("我会淡入淡出") }
            }

            Button(onClick = { visible = !visible }) {
                Text(if (visible) "隐藏" else "显示")
            }

            HorizontalDivider()

            // 2. animate*AsState：状态驱动的属性过渡
            Text("animateDpAsState / animateColorAsState", style = MaterialTheme.typography.titleMedium)
            var expanded by remember { mutableStateOf(false) }
            // 只给目标值，中间过渡由框架算——这就是隐式动画
            val size by animateDpAsState(
                targetValue = if (expanded) 160.dp else 80.dp,
                animationSpec = tween(300),
                // label 是调试/工具里标识这个动画的名字
                label = "size",
            )
            val color by animateColorAsState(
                targetValue = if (expanded) Color(0xFFEF4444) else Color(0xFF22C55E),
                animationSpec = tween(300),
                label = "color",
            )
            Box(
                modifier = Modifier
                    .size(size)
                    .background(color, shape = RoundedCornerShape(16.dp)),
            )
            Button(onClick = { expanded = !expanded }) {
                Text(if (expanded) "缩小" else "放大")
            }
            Text(
                "改的是目标值，中间过程由框架自动补齐——这就是隐式动画（第 21 篇）。",
                style = MaterialTheme.typography.bodySmall,
            )

            HorizontalDivider()

            // 3. Animatable：显式动画，手动控制时间轴
            Text("Animatable：可控时间轴", style = MaterialTheme.typography.titleMedium)
            // 显式动画：自己控制从 0 到 1 的时间轴，适合循环、跟手等场景
            val progress = remember { Animatable(0f) }
            var playCount by remember { mutableIntStateOf(0) }
            LaunchedEffect(playCount) {
                if (playCount > 0) {
                    // 瞬间归零，不带动画
                    progress.snapTo(0f)
                    // 再平滑地动画到 1
                    progress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress.value },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = { playCount++ }) { Text("播放动画（第 $playCount 次）") }
            Text(
                "Animatable 从 0 到 1 手动驱动，适合跟手、循环等隐式动画覆盖不了的场景（第 22 篇）。",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
