package com.practicum.playlistmaker.data.player

import android.media.MediaPlayer
import android.os.Handler
import android.os.Looper

class PlayerController(private val mediaPlayer: MediaPlayer) {

    interface Listener {
        fun onPrepared()
        fun onCompleted()
        fun onPlaybackTick(positionMs: Int)
        fun onError()
    }

    private val handler = Handler(Looper.getMainLooper())

    private var listener: Listener? = null
    private var isPrepared = false
    private var isPlaying = false
    private var tickRunnable: Runnable? = null

    fun setListener(listener: Listener?) {
        this.listener = listener
    }

    fun prepare(url: String) {
        try {
            mediaPlayer.setDataSource(url)
            mediaPlayer.setOnPreparedListener {
                isPrepared = true
                listener?.onPrepared()
            }
            mediaPlayer.setOnCompletionListener {
                isPlaying = false
                stopTicker()
                listener?.onCompleted()
            }
            mediaPlayer.setOnErrorListener { _, _, _ ->
                isPlaying = false
                stopTicker()
                listener?.onError()
                true
            }
            mediaPlayer.prepareAsync()
        } catch (e: Exception) {
            isPrepared = false
            listener?.onError()
        }
    }

    fun play() {
        if (!isPrepared) return
        mediaPlayer.start()
        isPlaying = true
        startTicker()
    }

    fun pause() {
        if (!isPrepared) return
        mediaPlayer.pause()
        isPlaying = false
        stopTicker()
    }

    fun release() {
        stopTicker()
        listener = null
        mediaPlayer.reset()
        mediaPlayer.release()
        isPrepared = false
        isPlaying = false
    }

    fun currentPosition(): Int {
        return if (isPrepared) {
                mediaPlayer.currentPosition
            } else {
                0
            }
    }

    private fun startTicker() {
        stopTicker()
        tickRunnable = object : Runnable {
            override fun run() {
                if (isPlaying) {
                    listener?.onPlaybackTick(mediaPlayer.currentPosition)
                    handler.postDelayed(this, TICK_INTERVAL_MS)
                }
            }
        }
        handler.postDelayed(tickRunnable!!, TICK_INTERVAL_MS)
    }

    private fun stopTicker() {
        tickRunnable?.let { handler.removeCallbacks(it) }
        tickRunnable = null
    }

    companion object {
        private const val TICK_INTERVAL_MS = 500L
    }
}