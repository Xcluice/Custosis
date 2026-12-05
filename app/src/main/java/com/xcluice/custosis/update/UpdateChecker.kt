package com.xcluice.custosis.update

import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.net.Uri
import android.view.LayoutInflater
import android.view.Window
import android.widget.TextView
import com.xcluice.custosis.BuildConfig
import com.xcluice.custosis.R
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

data class ReleaseInfo(
    val latestTag: String,
    val changelog: String,
    val downloadUrl: String
)

object UpdateChecker {
    private const val RELEASES_API = "https://api.github.com/repos/Xcluice/Custosis/releases/latest"
    private const val FALLBACK_URL = "https://github.com/Xcluice/Custosis/releases/latest"

    fun checkForUpdate(activity: Activity) {
        thread {
            try {
                val conn = (URL(RELEASES_API).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 7000
                    readTimeout = 7000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "Custosis-Android")
                }
                if (conn.responseCode != 200) return@thread
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                val json = JSONObject(body)
                val tag = json.optString("tag_name", "").trim()
                if (tag.isEmpty()) return@thread

                if (!isNewer(tag, BuildConfig.VERSION_NAME)) return@thread

                val notes = json.optString("body", "").trim()
                    .ifEmpty { "Bug fixes, smoother animations, and stability improvements." }

                var apkUrl = json.optString("html_url", FALLBACK_URL)
                val assets = json.optJSONArray("assets")
                if (assets != null) {
                    for (i in 0 until assets.length()) {
                        val asset = assets.optJSONObject(i) ?: continue
                        val name = asset.optString("name", "")
                        if (name.endsWith(".apk", ignoreCase = true)) {
                            val dl = asset.optString("browser_download_url", "")
                            if (dl.isNotEmpty()) {
                                apkUrl = dl
                                break
                            }
                        }
                    }
                }

                val info = ReleaseInfo(tag, notes, apkUrl)
                activity.runOnUiThread {
                    if (!activity.isFinishing && !activity.isDestroyed) {
                        showForceUpdateDialog(activity, info)
                    }
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun isNewer(remoteTag: String, currentVersion: String): Boolean {
        val rParts = remoteTag.removePrefix("v").removePrefix("V").split(".")
            .map { it.toIntOrNull() ?: 0 }
        val cParts = currentVersion.removePrefix("v").removePrefix("V").split(".")
            .map { it.toIntOrNull() ?: 0 }
        val max = maxOf(rParts.size, cParts.size)
        for (i in 0 until max) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun showForceUpdateDialog(activity: Activity, info: ReleaseInfo) {
        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        val view = LayoutInflater.from(activity).inflate(R.layout.dialog_force_update, null)
        dialog.setContentView(view)
        dialog.setCancelable(false)
        dialog.setCanceledOnTouchOutside(false)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

        view.findViewById<TextView>(R.id.tv_update_version).text =
            "v${BuildConfig.VERSION_NAME} → ${info.latestTag}"
        view.findViewById<TextView>(R.id.tv_update_changelog).text = info.changelog
        view.findViewById<TextView>(R.id.btn_update_now).setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(info.downloadUrl))
            activity.startActivity(intent)
        }

        dialog.show()
    }
}
