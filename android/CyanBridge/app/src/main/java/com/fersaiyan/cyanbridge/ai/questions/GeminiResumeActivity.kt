package com.fersaiyan.cyanbridge.ai.questions

import android.app.Activity
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Build
import android.widget.Toast
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.fersaiyan.cyanbridge.ai.image.DefaultAssistantResolver

/** User-mediated handoff; never bypasses secure keyguard or background launch restrictions. */
class GeminiResumeActivity : Activity() {
    private var started = false
    private var dismissPending = false
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        if (Build.VERSION.SDK_INT >= 27) { setShowWhenLocked(true); setTurnScreenOn(true) }
        val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32,32,32,32) }
        layout.addView(TextView(this).apply { text = "Gemini 요청: 잠금을 해제한 뒤 계속하세요." })
        layout.addView(Button(this).apply { text = "Gemini 열기 / 다시 시도"; setOnClickListener { resumeRequest() } })
        setContentView(layout)
        // Wait until the activity is visible before requesting keyguard dismissal.
    }
    override fun onPostResume() {
        super.onPostResume()
        window.decorView.post { if (!isFinishing && !isDestroyed) resumeRequest() }
    }
    private fun resumeRequest() {
        if (started || dismissPending) return
        val km = getSystemService(KeyguardManager::class.java)
        if (km.isKeyguardLocked) {
            dismissPending = true
            km.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
                override fun onDismissSucceeded() {
                    dismissPending = false
                    if (!isFinishing && !isDestroyed) window.decorView.post { resumeRequest() }
                }
                override fun onDismissCancelled() { dismissPending = false }
                override fun onDismissError() { dismissPending = false }
            })
            return
        }
        started = true
        val uri = intent.data
        val prompt = intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
        if (uri != null) {
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"; setPackage(GEMINI)
                putExtra(Intent.EXTRA_STREAM, uri); putExtra(Intent.EXTRA_TEXT, prompt)
                clipData = ClipData.newRawUri("Glasses photo", uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            if (runCatching { startActivity(share) }.isSuccess) { finish(); return }
            // Copy only on explicit user action; never send the image to unrelated apps.
            val layout = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32,32,32,32) }
            layout.addView(TextView(this).apply { text = "Gemini가 이미지 공유를 받지 못했습니다. 안경 갤러리에서 사진을 저장한 뒤 Gemini에서 직접 첨부하세요." })
            layout.addView(Button(this).apply { text = "질문 복사 및 Gemini 열기"; setOnClickListener {
                getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("Gemini question", prompt))
                if (openGemini()) finish()
            } })
            setContentView(layout); started = false; return
        }
        val pkg = DefaultAssistantResolver.packageName(this)
        val voice = Intent(Intent.ACTION_VOICE_COMMAND).setPackage(pkg)
        if (pkg in listOf(GEMINI, GOOGLE) && runCatching { startActivity(voice) }.isSuccess) { finish(); return }
        if (openGemini()) { Toast.makeText(this,"Gemini에서 마이크를 눌러 질문하세요.",Toast.LENGTH_LONG).show(); finish() }
        else started = false
    }
    private fun openGemini(): Boolean = runCatching {
        val launch = packageManager.getLaunchIntentForPackage(GEMINI) ?: error("Gemini not installed")
        startActivity(launch); true
    }.getOrElse { Toast.makeText(this,"공식 Gemini 앱을 설치하세요.",Toast.LENGTH_LONG).show(); false }
    companion object {
        private const val GEMINI = "com.google.android.apps.bard"
        private const val GOOGLE = "com.google.android.googlequicksearchbox"
        private const val CHANNEL = "gemini_pending_requests"
        fun installed(context: Context) = context.packageManager.getLaunchIntentForPackage(GEMINI) != null
        fun dispatch(context: Context, foreground: Boolean, uri: Uri?, prompt: String?) {
            val request = Intent(context, GeminiResumeActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); data = uri
                putExtra(Intent.EXTRA_TEXT, prompt)
                if (uri != null) { clipData = ClipData.newRawUri("Glasses photo", uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            }
            if (foreground && runCatching { context.startActivity(request) }.isSuccess) return
            val manager = context.getSystemService(NotificationManager::class.java)
            if (!manager.areNotificationsEnabled()) { Toast.makeText(context,"Gemini 요청을 받으려면 앱 알림을 허용하세요.",Toast.LENGTH_LONG).show(); return }
            manager.createNotificationChannel(NotificationChannel(CHANNEL,"Gemini 요청",NotificationManager.IMPORTANCE_HIGH))
            val id = if (uri == null) 7301 else 7302
            val pending = PendingIntent.getActivity(context,id,request,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            val notification = Notification.Builder(context,CHANNEL).setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Gemini 요청 대기").setContentText("눌러서 계속하세요. 신뢰 상태에서는 자동 잠금 해제를 시도합니다.")
                .setVisibility(Notification.VISIBILITY_PRIVATE).setContentIntent(pending).setAutoCancel(true).build()
            runCatching { manager.notify(id,notification) }
        }
    }
}
