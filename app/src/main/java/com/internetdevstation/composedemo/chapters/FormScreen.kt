package com.internetdevstation.composedemo.chapters

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold

/**
 * 第 9、36 篇：输入框与表单校验。
 * 错误提示挂在 supportingText，isError 控制边框颜色；输入限制在源头拦截。
 */
@Composable
fun FormDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第9、36篇：表单与校验", onBack = onBack) {
        DemoColumn {
            ChapterTag("第9、36篇")

            // 表单输入用 rememberSaveable：旋转屏幕时文字不丢（普通 remember 会丢）
            var phone by rememberSaveable { mutableStateOf("") }
            var password by rememberSaveable { mutableStateOf("") }
            var showPassword by rememberSaveable { mutableStateOf(false) }
            var phoneError by rememberSaveable { mutableStateOf<String?>(null) }
            var submitted by rememberSaveable { mutableStateOf(false) }

            OutlinedTextField(
                value = phone,
                onValueChange = {
                    // 只允许数字进状态，源头拦截非法输入（第 36 篇）
                    // filter 只留数字，take(11) 截断到 11 位：先净化再存入状态
                    phone = it.filter { c -> c.isDigit() }.take(11)
                    phoneError = null
                },
                label = { Text("手机号") },
                // isError 让边框变红；supportingText 在框下方显示错误文案
                isError = phoneError != null,
                supportingText = {
                    phoneError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("密码") },
                visualTransformation =
                    // 视觉转换只改变显示（圆点），不改真实值；切换它实现密码显隐
                    if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                            contentDescription = if (showPassword) "隐藏密码" else "显示密码",
                        )
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            Button(
                onClick = {
                    // 校验按优先级排：先判空，再判格式，最后判密码长度
                    phoneError = when {
                        phone.isEmpty() -> "手机号不能为空"
                        !phone.matches(Regex("^1\\d{10}$")) -> "手机号格式不正确"
                        password.length < 6 -> null // 密码错误直接提示在按钮下方
                        else -> null
                    }
                    submitted = phoneError == null && password.length >= 6
                },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("提交") }

            if (submitted) {
                Text(
                    "提交成功：手机号 $phone，密码长度 ${password.length}",
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            HorizontalDivider()

            Text(
                "要点：\n" +
                    "1. 状态驱动：phone 是唯一真相，输入框只是它的视图\n" +
                    "2. 错误提示与 isError 联动，用户改输入时立刻清除\n" +
                    "3. 输入限制用 filter/take 在 onValueChange 里做，比提交后再报错体验好",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
