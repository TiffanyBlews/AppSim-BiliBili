package com.example.bilibili_sim.presentation.setting

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bilibili_sim.common.utils.BilibiliAutoTestLogger

@Composable
fun PlaybackSettingTab(
    context: Context,
    onBack: () -> Unit
) {
    val store = remember(context) { BiliSettingsStore(context) }

    var wifiQuality by remember { mutableStateOf(store.getWifiQuality()) }
    var mobileQuality by remember { mutableStateOf(store.getMobileQuality()) }
    var autoPlayNext by remember { mutableStateOf(store.getAutoPlayNext()) }
    var loopVideo by remember { mutableStateOf(store.getLoopVideo()) }
    var sleepTimer by remember { mutableStateOf(store.getSleepTimer()) }

    LaunchedEffect(Unit) {
        BilibiliAutoTestLogger.logPlaybackSettingsPageEntered()
        store.syncPlaybackSettingsFile()
    }

    val qualityOptions = listOf(
        "auto" to "自动",
        "high" to "高画质",
        "saver" to "省流模式"
    )
    val timerOptions = listOf(
        "off" to "不开启",
        "15m" to "15分钟",
        "30m" to "30分钟",
        "60m" to "60分钟"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color.White)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = Color.Black
                )
            }
            Text(
                text = "播放设置",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.width(48.dp))
        }
        HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)

        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                SectionHeader("画质偏好")
                OptionChipsRow(
                    title = "Wi-Fi 下默认画质",
                    subtitle = "连接 Wi-Fi 时优先选用的清晰度",
                    groupTag = "wifi_quality",
                    options = qualityOptions,
                    selectedKey = wifiQuality,
                    onSelect = { key ->
                        wifiQuality = key
                        store.setWifiQuality(key)
                        BilibiliAutoTestLogger.logPlaybackSettingChanged(BiliSettingsStore.KEY_WIFI_QUALITY, key)
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp),
                    color = Color(0xFFEEEEEE),
                    thickness = 0.5.dp
                )
                OptionChipsRow(
                    title = "移动网络下默认画质",
                    subtitle = "使用蜂窝流量时的清晰度策略",
                    groupTag = "mobile_quality",
                    options = qualityOptions,
                    selectedKey = mobileQuality,
                    onSelect = { key ->
                        mobileQuality = key
                        store.setMobileQuality(key)
                        BilibiliAutoTestLogger.logPlaybackSettingChanged(BiliSettingsStore.KEY_MOBILE_QUALITY, key)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                SectionHeader("播放行为")
                PlaybackSwitchRow(
                    title = "自动连播",
                    subtitle = "当前视频播放结束后自动播放下一个",
                    checked = autoPlayNext,
                    onCheckedChange = { enabled ->
                        autoPlayNext = enabled
                        store.setAutoPlayNext(enabled)
                        BilibiliAutoTestLogger.logPlaybackSettingChanged(BiliSettingsStore.KEY_AUTO_PLAY_NEXT, enabled.toString())
                    }
                )
                HorizontalDivider(
                    modifier = Modifier.padding(start = 16.dp),
                    color = Color(0xFFEEEEEE),
                    thickness = 0.5.dp
                )
                PlaybackSwitchRow(
                    title = "单视频循环",
                    subtitle = "播放结束后自动重头循环当前视频",
                    checked = loopVideo,
                    onCheckedChange = { enabled ->
                        loopVideo = enabled
                        store.setLoopVideo(enabled)
                        BilibiliAutoTestLogger.logPlaybackSettingChanged(BiliSettingsStore.KEY_LOOP_VIDEO, enabled.toString())
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                SectionHeader("定时管理")
                OptionChipsRow(
                    title = "定时关闭",
                    subtitle = "到达设定时长后自动暂停播放",
                    groupTag = "sleep_timer",
                    options = timerOptions,
                    selectedKey = sleepTimer,
                    onSelect = { key ->
                        sleepTimer = key
                        store.setSleepTimer(key)
                        BilibiliAutoTestLogger.logPlaybackSettingChanged(BiliSettingsStore.KEY_SLEEP_TIMER, key)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 13.sp,
        color = Color.Gray,
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

@Composable
private fun OptionChipsRow(
    title: String,
    subtitle: String,
    groupTag: String,
    options: List<Pair<String, String>>,
    selectedKey: String,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = title,
            fontSize = 16.sp,
            color = Color.Black,
            fontWeight = FontWeight.Normal
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = Color(0xFF999999)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            options.forEach { (key, label) ->
                val selected = selectedKey == key
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .semantics { contentDescription = "$groupTag:$label" }
                        .clickable { onSelect(key) },
                    color = if (selected) Color(0xFFFF6699) else Color(0xFFF3F4F6),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = label,
                        fontSize = 13.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) Color.White else Color(0xFF374151),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PlaybackSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 16.sp,
                color = Color.Black,
                fontWeight = FontWeight.Normal
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color(0xFF999999)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Color(0xFFFF6699),
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFDDDDDD)
            )
        )
    }
}
