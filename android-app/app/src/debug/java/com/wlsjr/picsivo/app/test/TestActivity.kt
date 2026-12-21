package com.wlsjr.picsivo.app.test

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import com.wlsjr.picsivo.app.ui.theme.PicSivoTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 通用测试 Activity（仅 debug 构建），用于 Compose UI 测试。
 * 使用 MutableState 动态更新内容，避免 activity 启动时序问题。
 */
@AndroidEntryPoint
class TestActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PicSivoTheme {
                TestActivityRegistry.content.value?.invoke()
            }
        }
    }
}

object TestActivityRegistry {
    val content = mutableStateOf<(@Composable () -> Unit)?>(null)
}
