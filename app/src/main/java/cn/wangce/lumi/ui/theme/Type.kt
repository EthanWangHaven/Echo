package cn.wangce.lumi.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/*
 * Echo 字阶 v2（重新设计）：
 * - 直接使用真实 sp 尺寸（不再依赖 Activity 层的 0.8 密度缩放 hack），
 *   在标准 1x 密度下即可得到正确的视觉大小，系统字号设置也能原生生效。
 * - 三级层级：展示 / 标题 / 正文 / 辅助 / 元信息，每级只保留 2~3 个档位，避免"忽大忽小"。
 * - CJK 行高地板：正文 1.45，标题 1.25；拉丁大标题才做轻微收紧字距。
 * - 数字档启用 tabular figures（tnum），时间/计数跳动不抖版。
 * - boost / scale 仍由外部（fontBoost / fontScale）驱动，保持设置项可用。
 */

private fun boosted(weight: FontWeight, boost: Int): FontWeight =
    FontWeight((weight.weight + boost).coerceIn(100, 900))

fun lumiTypography(boost: Int, scale: Int = 100): Typography {
    val k = scale / 100f
    val family = FontFamily.Default

    fun style(
        weight: FontWeight,
        size: Float,
        line: Float,
        tracking: Float = 0f,
        tnum: Boolean = false,
    ) = TextStyle(
        fontFamily = family,
        fontWeight = boosted(weight, boost),
        fontSize = (size * k).sp,
        lineHeight = (line * k).sp,
        letterSpacing = tracking.sp,
        fontFeatureSettings = if (tnum) "tnum" else null,
    )

    // 展示字：页面主标题（Echo）
    val Display = style(FontWeight.SemiBold, 30f, 36f, -0.5f)
    // 大标题：正在播放页歌名 / 弹窗标题
    val Headline = style(FontWeight.SemiBold, 22f, 28f, -0.3f)
    // 小标题：分组标题 / 卡片标题
    val Section = style(FontWeight.SemiBold, 17f, 23f, -0.1f)
    // 列表主文字
    val Body = style(FontWeight.Normal, 15f, 21f)
    val BodyStrong = style(FontWeight.SemiBold, 15f, 21f, -0.1f)
    // 辅助文字
    val Sub = style(FontWeight.Normal, 13f, 18f)
    // 标签 / 按钮
    val Label = style(FontWeight.SemiBold, 13.5f, 18f, 0.2f)
    val LabelSm = style(FontWeight.Medium, 12f, 16f, 0.3f)
    // 元信息（时间戳 / 计数 / 脚注）
    val Caption = style(FontWeight.Normal, 11.5f, 15f, 0.3f)
    // 数字档
    val Time = style(FontWeight.Medium, 11.5f, 15f, 0.4f, tnum = true)
    val NumBig = style(FontWeight.Bold, 40f, 46f, -0.8f, tnum = true)

    return Typography(
        displayLarge = Display,
        displayMedium = Headline,
        displaySmall = NumBig,
        headlineLarge = Headline,
        headlineMedium = Headline,
        headlineSmall = Section,
        titleLarge = Section,
        titleMedium = Section,
        titleSmall = BodyStrong,
        bodyLarge = Body,
        bodyMedium = Sub,
        bodySmall = Caption,
        labelLarge = Label,
        labelMedium = LabelSm,
        labelSmall = Time,
    )
}