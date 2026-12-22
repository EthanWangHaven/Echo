package cn.wangce.lumi

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import cn.wangce.lumi.ui.music.MusicScreen
import cn.wangce.lumi.ui.theme.DarkGradientBottom
import cn.wangce.lumi.ui.theme.DarkGradientMid
import cn.wangce.lumi.ui.theme.DarkGradientTop
import cn.wangce.lumi.ui.theme.LightGradientBottom
import cn.wangce.lumi.ui.theme.LightGradientMid
import cn.wangce.lumi.ui.theme.LightGradientTop
import cn.wangce.lumi.ui.theme.LocalDarkTheme
import cn.wangce.lumi.ui.theme.LumiTheme
import dagger.hilt.android.AndroidEntryPoint

// Echo 单页入口。
// v1.1 改版：移除了历史上的 LocalDensity 0.8 缩放 hack —— 之前靠「字号 ×1.275 再整体缩 0.8」
// 拼出视觉大小，代价是触控目标同步缩水到 34dp 左右（低于 44/48dp 可达性下限）、布局刻度混乱。
// 现在字阶/间距/触控尺寸全部按真实 dp/sp 设计，系统字号调节也能原生生效。
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LumiTheme {
                EchoRoot()
            }
        }
    }
}

@Composable
private fun EchoRoot() {
    val dark = LocalDarkTheme.current
    val context = LocalContext.current
    // 画布：浅色为中性冷白，深色为近黑炭；真实内容由 MusicScreen 的玻璃/卡片层叠在上面
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                if (dark) {
                    Brush.verticalGradient(listOf(DarkGradientTop, DarkGradientMid, DarkGradientBottom))
                } else {
                    Brush.verticalGradient(listOf(LightGradientTop, LightGradientMid, LightGradientBottom))
                },
            ),
    ) {
        MusicScreen(onBack = { (context as? Activity)?.finish() })
    }
}