package com.tiramisu.deepseekwidget

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Data models for DeepSeek API responses.
 */

data class ModelData(
    val totalTokens: Long = 0,
    val cacheHitRate: String = "--",
    val cost: String = "0.00",
    val requests: Long = 0,
    val monthlyTokens: Long = 0
)

/**
 * 增值服务（Search/Fetch、文件解析/OCR、TTS、ASR）的今日汇总。
 * 平台按 function_series 返回，unit 为 call/page/character/second。
 */
data class ToolSummary(
    val todayCost: Double = 0.0,
    val monthCost: Double = 0.0,
    val callCount: Long = 0,
    val pageCount: Long = 0,
    val charCount: Long = 0,
    val secondCount: Long = 0
) {
    /** 是否有任何工具用量 */
    val hasData: Boolean
        get() = callCount > 0 || pageCount > 0 || charCount > 0 || secondCount > 0 || todayCost > 0.0 || monthCost > 0.0
}

data class WidgetDisplayData(
    val isAvailable: Boolean = false,
    val balance: String = "0.00",
    val totalAvailableTokens: Long = 0,
    val todayCost: String = "0.00",
    val monthlyCost: String = "0.00",
    val monthlyTokens: Long = 0,
    val flashData: ModelData = ModelData(),
    val visionData: ModelData = ModelData(),
    val proData: ModelData = ModelData(),
    val tools: ToolSummary = ToolSummary(),
    val updatedAt: Long = 0L,
    val error: String? = null
) {
    /** 0=Flash 1=Flash Vision Exp 2=Pro（小组件下半区三态切换） */
    fun modelData(index: Int): ModelData = when (index) {
        2 -> proData
        1 -> visionData
        else -> flashData
    }
    val formattedBalance: String get() = "¥$balance"

    val formattedTodayCost: String
        get() = if (todayCost == "0.00") "¥0" else "¥$todayCost"

    val formattedMonthCost: String
        get() = if (monthlyCost == "0.00") "¥0" else "¥$monthlyCost"

    val formattedMonthTokens: String
        get() = formatTokenCount(monthlyTokens)

    /** 工具费用：小于 0.01 时保留 3 位小数，避免“有用量但显示 ¥0.00”。 */
    val formattedToolCost: String
        get() {
            val c = tools.todayCost
            return when {
                c <= 0.0 -> "¥0"
                c < 0.01 -> "¥%.3f".format(c)
                else -> "¥%.2f".format(c)
            }
        }

    val formattedToolSeconds: String
        get() {
            val s = tools.secondCount
            return when {
                s <= 0L -> "0s"
                s < 60 -> "${s}s"
                else -> "%.1fm".format(s / 60.0)
            }
        }

    val formattedAvailableTokens: String
        get() = formatTokenCount(totalAvailableTokens)

    val formattedUpdatedTime: String
        get() {
            val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
            return sdf.format(Date(updatedAt))
        }

    companion object {
        fun formatTokenCount(count: Long): String {
            return when {
                count >= 1_000_000 -> "%.1fM".format(count / 1_000_000.0)
                count >= 1_000 -> "%.1fK".format(count / 1_000.0)
                else -> count.toString()
            }
        }
    }
}
