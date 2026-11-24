package com.example.bilibili_sim.data.model

import android.content.Context

class FavoriteStore(context: Context) {
    private val changes = context.getSharedPreferences("video_favorites", Context.MODE_PRIVATE)

    fun applyTo(video: Video): Video {
        val saved = changes.getBoolean(video.videoId, video.isFavorited)
        if (saved != video.isFavorited) video.toggleFavorite()
        return video
    }

    fun toggle(video: Video) {
        video.toggleFavorite()
        changes.edit().putBoolean(video.videoId, video.isFavorited).apply()
    }
}
