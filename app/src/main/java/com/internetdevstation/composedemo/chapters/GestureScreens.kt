package com.internetdevstation.composedemo.chapters

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * 第 25、26 篇：手势。
 * 拖拽跟手用 pointerInput + detectDragGestures；
 * 双击点赞用 detectTapGestures + Animatable 回弹。
 */
@Composable
fun GestureDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第25、26篇：手势", onBack = onBack) {
        DemoColumn {
            ChapterTag("第25、26篇")

            // 1. 拖拽跟手
            Text("拖拽小球（手指到哪，小球到哪）", style = MaterialTheme.typography.titleMedium)
            // 手指拖动的位移累积在这里；Offset(x, y) 表示二维位移
            var dragOffset by remember { mutableStateOf(Offset.Zero) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Box(
                    modifier = Modifier
                        // lambda 版 offset：状态变化只走重新摆放，不走重组（第 33 篇性能要点）
                        .offset {
                            IntOffset(
                                dragOffset.x.roundToInt(),
                                dragOffset.y.roundToInt(),
                            )
                        }
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        // key 固定为 Unit：手势识别器不会因状态变化而重启
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                // 累加每一次的位移量，小球跟着手指走
                                dragOffset += dragAmount
                                // 消费事件，阻止父组件也响应这次拖拽
                                change.consume()
                            }
                        },
                )
            }
            Text(
                "要点：pointerInput(Unit) 的 key 固定，手势识别器不会因状态变化重启；" +
                    "change.consume() 阻止事件继续向父级传递。",
                style = MaterialTheme.typography.bodySmall,
            )

            HorizontalDivider()

            // 2. 双击点赞回弹
            Text("双击点赞（回弹动画）", style = MaterialTheme.typography.titleMedium)
            // Animatable 存一个可动画的 float（缩放倍数），用 animateTo 驱动变化
            val likeScale = remember { Animatable(1f) }
            var liked by remember { mutableStateOf(false) }
            val scope = rememberCoroutineScope()

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = androidx.compose.material.icons.Icons.Filled.Favorite,
                    contentDescription = "点赞",
                    tint = if (liked) Color(0xFFEF4444) else MaterialTheme.colorScheme.outline,
                    modifier = Modifier
                        .size(64.dp)
                        // .value 读当前动画值，每次变化触发重绘，形成缩放动画
                        .scale(likeScale.value)
                        // key 固定为 Unit：手势识别器不会因状态变化而重启
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    liked = !liked
                                    scope.launch {
                                        // 两段顺序执行：先放大到 1.4，再弹回 1.0
                                        likeScale.animateTo(1.4f, tween(durationMillis = 120))
                                        likeScale.animateTo(1f, tween(durationMillis = 200))
                                    }
                                },
                            )
                        },
                )
            }
            Text(
                "双击上面的心形图标：Animatable 先放大到 1.4 倍再弹回，" +
                    "两个 animateTo 顺序执行构成简单的编排。",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
