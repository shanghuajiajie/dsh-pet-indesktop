package io.github.dshpet.mobile.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import io.github.dshpet.mobile.AlarmBridge
import io.github.dshpet.mobile.PetOverlayService

/**
 * The alarm bridge's settings page: read the phone's next alarm and fire a
 * preview bubble without waiting for the real ten-minute window.
 */
@Composable
fun AlarmSection() {
    val context = LocalContext.current
    var status by remember { mutableStateOf("点「刷新」看看下一个闹钟") }
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("闹钟联动", style = MaterialTheme.typography.titleMedium)
        Text(status, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = {
                val next = AlarmBridge.next(context)
                status = if (next == null) "现在没有闹钟" else
                    "下一个：${AlarmBridge.clockText(next.triggerTime)}，" +
                        "还有 ${next.minutesLeft} 分钟"
            }) { Text("刷新") }
            Button(onClick = {
                PetOverlayService.command(context, PetOverlayService.PREVIEW_ALARM)
                status = "已让桌宠冒一次气泡，看看屏幕"
            }) { Text("试一下提醒") }
        }
    }
}
