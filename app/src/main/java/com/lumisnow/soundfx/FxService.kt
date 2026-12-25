package com.lumisnow.soundfx

import android.app.*
import android.content.*
import android.content.pm.ServiceInfo
import android.media.audiofx.AudioEffect
import android.os.Build
import android.os.IBinder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.*

/**
 * Giữ hiệu ứng sống khi app ở nền. Gắn vào session toàn cục (0) và vào từng session
 * mà app nhạc báo qua OPEN/CLOSE_AUDIO_EFFECT_CONTROL_SESSION.
 */
class FxService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val chains = HashMap<Int, FxChain>()
    private var global: FxChain? = null

    private val rx = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            val id = i.getIntExtra(AudioEffect.EXTRA_AUDIO_SESSION, -1)
            if (id <= 0) return
            if (i.action == AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION) {
                if (id !in chains) chains[id] = FxChain(id)
            } else chains.remove(id)?.release()
            sync()
        }
    }

    // Có session riêng thì bỏ chuỗi toàn cục để không xử lý đôi (gain bị nhân 2).
    private fun sync() {
        val s = FxStore.state.value
        if (chains.isEmpty() && (global == null)) global = FxChain(0)
        if (chains.isNotEmpty() && (global != null)) {
            global?.release()
            global = null
        }
        chains.values.forEach { it.apply(s) }
        global?.apply(s)
    }

    override fun onCreate() {
        super.onCreate()
        FxStore.init(this)
        getSystemService(NotificationManager::class.java)
            .createNotificationChannel(NotificationChannel("fx", "SoundFX", NotificationManager.IMPORTANCE_LOW))
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE)
        val n = Notification.Builder(this, "fx").setSmallIcon(R.drawable.ic_fx)
            .setContentTitle("SoundFX đang bật").setContentText("Hiệu ứng âm thanh đang hoạt động")
            .setContentIntent(open).setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 34) startForeground(1, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        else startForeground(1, n)
        if (!FxStore.state.value.on) { stopSelf(); return }
        val f = IntentFilter().apply {
            addAction(AudioEffect.ACTION_OPEN_AUDIO_EFFECT_CONTROL_SESSION)
            addAction(AudioEffect.ACTION_CLOSE_AUDIO_EFFECT_CONTROL_SESSION)
        }
        ContextCompat.registerReceiver(this, rx, f, ContextCompat.RECEIVER_EXPORTED)
        scope.launch {
            FxStore.state.collect {
                sync()
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int) = START_STICKY
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        scope.cancel()
        runCatching { unregisterReceiver(rx) }
        chains.values.forEach { it.release() }
        global?.release()
        super.onDestroy()
    }
}
