package com.example.bilibili_sim.presentation.setting

import android.content.Context
import org.json.JSONObject
import java.io.File

class BiliSettingsStore(private val context: Context) {

    private val prefs = context.getSharedPreferences("bili_settings_store", Context.MODE_PRIVATE)

    companion object {
        val PUSH_DEFAULTS: Map<String, Boolean> = linkedMapOf(
            "点赞" to true,
            "评论" to true,
            "@" to true,
            "聊天消息" to true,
            "关注up主的更新提醒" to true,
            "推荐可能感兴趣的内容" to true,
            "热点" to true,
            "活动" to true
        )

        val MESSAGE_DEFAULTS: Map<String, Boolean> = linkedMapOf(
            "消息提醒" to true,
            "私信智能拦截" to false
        )

        const val KEY_WIFI_QUALITY = "wifi_quality"
        const val KEY_MOBILE_QUALITY = "mobile_quality"
        const val KEY_AUTO_PLAY_NEXT = "auto_play_next"
        const val KEY_LOOP_VIDEO = "loop_video"
        const val KEY_SLEEP_TIMER = "sleep_timer"
    }

    fun getPushSwitch(title: String, default: Boolean = PUSH_DEFAULTS[title] ?: true): Boolean {
        return prefs.getBoolean("push_$title", default)
    }

    fun setPushSwitch(title: String, enabled: Boolean) {
        prefs.edit().putBoolean("push_$title", enabled).apply()
        syncPushSettingsFile()
    }

    fun syncPushSettingsFile() {
        try {
            val switchesObj = JSONObject()
            for ((title, defaultVal) in PUSH_DEFAULTS) {
                switchesObj.put(title, getPushSwitch(title, defaultVal))
            }
            val pushData = JSONObject().apply {
                put("chat_message", getPushSwitch("聊天消息", true))
                put("switches", switchesObj)
            }
            File(context.filesDir, "push_settings.json").writeText(pushData.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getMessageSwitch(title: String, default: Boolean = MESSAGE_DEFAULTS[title] ?: false): Boolean {
        return prefs.getBoolean("msg_$title", default)
    }

    fun setMessageSwitch(title: String, enabled: Boolean) {
        prefs.edit().putBoolean("msg_$title", enabled).apply()
        syncMessageSettingsFile()
    }

    fun syncMessageSettingsFile() {
        try {
            val switchesObj = JSONObject()
            for ((title, defaultVal) in MESSAGE_DEFAULTS) {
                switchesObj.put(title, getMessageSwitch(title, defaultVal))
            }
            val msgData = JSONObject().apply {
                put("message_reminder", getMessageSwitch("消息提醒", true))
                put("smart_filter", getMessageSwitch("私信智能拦截", false))
                put("switches", switchesObj)
            }
            File(context.filesDir, "message_settings.json").writeText(msgData.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getWifiQuality(): String = prefs.getString(KEY_WIFI_QUALITY, "auto") ?: "auto"

    fun setWifiQuality(value: String) {
        prefs.edit().putString(KEY_WIFI_QUALITY, value).apply()
        syncPlaybackSettingsFile()
    }

    fun getMobileQuality(): String = prefs.getString(KEY_MOBILE_QUALITY, "auto") ?: "auto"

    fun setMobileQuality(value: String) {
        prefs.edit().putString(KEY_MOBILE_QUALITY, value).apply()
        syncPlaybackSettingsFile()
    }

    fun getAutoPlayNext(): Boolean = prefs.getBoolean(KEY_AUTO_PLAY_NEXT, true)

    fun setAutoPlayNext(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_PLAY_NEXT, enabled).apply()
        syncPlaybackSettingsFile()
    }

    fun getLoopVideo(): Boolean = prefs.getBoolean(KEY_LOOP_VIDEO, false)

    fun setLoopVideo(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOOP_VIDEO, enabled).apply()
        syncPlaybackSettingsFile()
    }

    fun getSleepTimer(): String = prefs.getString(KEY_SLEEP_TIMER, "off") ?: "off"

    fun setSleepTimer(value: String) {
        prefs.edit().putString(KEY_SLEEP_TIMER, value).apply()
        syncPlaybackSettingsFile()
    }

    fun syncPlaybackSettingsFile() {
        try {
            val data = JSONObject().apply {
                put(KEY_WIFI_QUALITY, getWifiQuality())
                put(KEY_MOBILE_QUALITY, getMobileQuality())
                put(KEY_AUTO_PLAY_NEXT, getAutoPlayNext())
                put(KEY_LOOP_VIDEO, getLoopVideo())
                put(KEY_SLEEP_TIMER, getSleepTimer())
            }
            File(context.filesDir, "playback_settings.json").writeText(data.toString(2))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
