package com.talifan11.sovenok.update

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object Updater {

    private const val API = "https://api.github.com/repos/talifan11/Alena/releases/latest"
    private const val MIME = "application/vnd.android.package-archive"

    suspend fun fetchLatest(): UpdateInfo? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                requestMethod = "GET"
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "Sovenok-Android")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext null
            }
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").removePrefix("v").trim()
            if (tag.isEmpty()) return@withContext null
            val assets = json.optJSONArray("assets") ?: return@withContext null
            var apkUrl: String? = null
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                if (asset.optString("name").endsWith(".apk", ignoreCase = true)) {
                    apkUrl = asset.optString("browser_download_url")
                    break
                }
            }
            if (apkUrl.isNullOrBlank()) return@withContext null
            UpdateInfo(
                version = tag,
                apkUrl = apkUrl,
                notes = json.optString("body").replace("\r", "").trim().take(320)
            )
        } catch (_: Throwable) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    fun isNewer(remote: String, current: String): Boolean {
        val remoteParts = numbers(remote)
        val currentParts = numbers(current)
        val size = maxOf(remoteParts.size, currentParts.size)
        for (index in 0 until size) {
            val a = remoteParts.getOrElse(index) { 0 }
            val b = currentParts.getOrElse(index) { 0 }
            if (a != b) return a > b
        }
        return false
    }

    private fun numbers(value: String): List<Int> =
        Regex("\\d+").findAll(value).map { it.value.toIntOrNull() ?: 0 }.take(4).toList()

    fun downloadAndInstall(context: Context, info: UpdateInfo) {
        val app = context.applicationContext
        try {
            val manager = app.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            val fileName = "sovenok-${info.version}.apk"
            val request = DownloadManager.Request(Uri.parse(info.apkUrl))
                .setTitle("Совёнок ${info.version}")
                .setDescription("Загрузка обновления")
                .setMimeType(MIME)
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalFilesDir(app, Environment.DIRECTORY_DOWNLOADS, fileName)

            val id = manager.enqueue(request)
            Toast.makeText(app, "Скачиваю обновление…", Toast.LENGTH_SHORT).show()

            CoroutineScope(Dispatchers.IO).launch {
                repeat(240) {
                    delay(1000)
                    val cursor = manager.query(DownloadManager.Query().setFilterById(id))
                    if (cursor != null && cursor.moveToFirst()) {
                        val status = cursor.getInt(
                            cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS)
                        )
                        cursor.close()
                        if (status == DownloadManager.STATUS_SUCCESSFUL) {
                            install(app, manager, id, info)
                            return@launch
                        }
                        if (status == DownloadManager.STATUS_FAILED) {
                            withContext(Dispatchers.Main) {
                                Toast.makeText(
                                    app,
                                    "Не удалось скачать. Открываю ссылку.",
                                    Toast.LENGTH_LONG
                                ).show()
                                openUrl(app, info.apkUrl)
                            }
                            return@launch
                        }
                    } else {
                        cursor?.close()
                    }
                }
            }
        } catch (_: Throwable) {
            Toast.makeText(app, "Не удалось начать загрузку", Toast.LENGTH_SHORT).show()
            openUrl(app, info.apkUrl)
        }
    }

    private suspend fun install(
        app: Context,
        manager: DownloadManager,
        id: Long,
        info: UpdateInfo
    ) {
        withContext(Dispatchers.Main) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                    !app.packageManager.canRequestPackageInstalls()
                ) {
                    Toast.makeText(
                        app,
                        "Разрешите установку и нажмите «Обновить» ещё раз",
                        Toast.LENGTH_LONG
                    ).show()
                    val settings = Intent(
                        Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                        Uri.parse("package:${app.packageName}")
                    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    app.startActivity(settings)
                    return@withContext
                }
                val uri = manager.getUriForDownloadedFile(id)
                if (uri == null) {
                    openUrl(app, info.apkUrl)
                    return@withContext
                }
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, MIME)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                app.startActivity(intent)
            } catch (_: Throwable) {
                openUrl(app, info.apkUrl)
            }
        }
    }

    private fun openUrl(context: Context, url: String) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            )
        } catch (_: Throwable) {
        }
    }
}
