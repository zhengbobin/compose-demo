package com.internetdevstation.composedemo.chapters

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.internetdevstation.composedemo.ui.common.ChapterTag
import com.internetdevstation.composedemo.ui.common.DemoColumn
import com.internetdevstation.composedemo.ui.common.DemoScaffold
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.launch

// 顶层单例 DataStore（第 39 篇：一个进程一个实例）
// 顶层委托：一个进程只有一个 DataStore 实例；by 委托让取实例像读属性一样简单
private val Context.demoDataStore by preferencesDataStore(name = "demo_settings")
// key 相当于字段名，读写都用同一个 key
private val NoteKey = stringPreferencesKey("note")

/**
 * 第 39 篇：数据持久化。
 * DataStore 偏好存储：data Flow 收集读、edit 挂起写，全程异步，不会阻塞主线程。
 */
@Composable
fun DataStoreDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第39篇：DataStore", onBack = onBack) {
        DemoColumn {
            ChapterTag("第39篇")

            // LocalContext 拿到 Activity Context，不必层层传参
            val context = LocalContext.current
            // 保存数据要在协程里做（edit 是挂起函数）
            val scope = rememberCoroutineScope()
            var note by remember { mutableStateOf("") }

            // data 是 Flow：订阅后磁盘里的值一变就推送过来，UI 无需手动刷新
            LaunchedEffect(Unit) {
                context.demoDataStore.data.collect { prefs ->
                    // orEmpty：没存过就当空字符串
                    note = prefs[NoteKey].orEmpty()
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("写点什么，保存后退出重进试试") },
                modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = {
                scope.launch {
                    // edit 是挂起函数：读-改-写一次性完成，必须在协程里调用
                    context.demoDataStore.edit { prefs ->
                        prefs[NoteKey] = note
                    }
                }
            }) { Text("保存到 DataStore") }

            HorizontalDivider()

            Text(
                "要点：\n" +
                    "1. data 是 Flow：写完后这里自动收到新值，UI 无需手动刷新\n" +
                    "2. edit 是挂起函数：读-改-写原子完成\n" +
                    "3. 顶层委托保证单例；对比 SharedPreferences 的同步阻塞 API，" +
                    "DataStore 更安全（第 39 篇有完整对比）",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

/**
 * 第 37 篇：运行时权限。
 * rememberLauncherForActivityResult 申请，ContextCompat 检查。
 */
@Composable
fun PermissionDemo(onBack: () -> Unit) {
    DemoScaffold(title = "第37篇：运行时权限", onBack = onBack) {
        DemoColumn {
            ChapterTag("第37篇")

            // LocalContext 拿到 Activity Context，不必层层传参
            val context = LocalContext.current
            var granted by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                        PackageManager.PERMISSION_GRANTED,
                )
            }
            // 申请权限的启动器：launch 发请求，结果通过回调更新 granted
            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission(),
            ) { result -> granted = result }

            Text(
                when {
                    granted -> "相机权限已授予"
                    else -> "相机权限未授予"
                },
                style = MaterialTheme.typography.headlineSmall,
            )
            Button(onClick = { launcher.launch(Manifest.permission.CAMERA) }) {
                Text(if (granted) "重新申请（已拒绝过则走系统设置）" else "申请相机权限")
            }

            HorizontalDivider()

            Text(
                "要点：\n" +
                    "1. 权限申请是 UI 状态的一部分：授予/拒绝驱动不同界面\n" +
                    "2. 首次拒绝后再申请，系统会显示\"不再询问\"选项——永久拒绝后要引导用户去设置页\n" +
                    "3. 权限要在真正用到时再申请，不要启动就弹（第 37 篇的最佳实践）",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
