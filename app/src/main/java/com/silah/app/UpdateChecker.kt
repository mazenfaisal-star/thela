package com.silah.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object UpdateChecker {
    const val RELEASE_PAGE = "https://github.com/mazenfaisal-star/thela/releases/latest"
    private const val API = "https://api.github.com/repos/mazenfaisal-star/thela/releases/latest"
    private const val INTERVAL = 24 * 60 * 60_000L
    private fun prefs(c: Context) = c.getSharedPreferences("silah_updates", Context.MODE_PRIVATE)
    fun automatic(c: Context) = prefs(c).getBoolean("automatic", true)
    fun setAutomatic(c: Context, enabled: Boolean) { prefs(c).edit().putBoolean("automatic",enabled).apply() }

    fun newer(candidate: String, current: String): Boolean {
        fun parts(s: String): List<Long>? {
            val match = Regex("^v?(\\d+)\\.(\\d+)\\.(\\d+)$").matchEntire(s.trim()) ?: return null
            return match.groupValues.drop(1).map { it.toLongOrNull() ?: return null }
        }
        val a=parts(candidate) ?: return false
        val b=parts(current) ?: return false
        for (i in 0..2) if (a[i] != b[i]) return a[i] > b[i]
        return false
    }
    data class Result(val success: Boolean, val version: String? = null)
    suspend fun check(c: Context, force: Boolean = false): Result = withContext(Dispatchers.IO) {
        val p=prefs(c)
        val last=p.getLong("last",0)
        fun result(tag: String) = Result(true,tag.takeIf { newer(it,BuildConfig.VERSION_NAME) })
        if (!force && last > 0 && System.currentTimeMillis()-last in 0 until INTERVAL)
            return@withContext result(p.getString("tag","") ?: "")
        var connection: HttpURLConnection? = null
        try {
            connection=(URL(API).openConnection() as HttpURLConnection).apply {
                connectTimeout=8000
                readTimeout=8000
                setRequestProperty("Accept","application/vnd.github+json")
                setRequestProperty("User-Agent","Silah-Android")
            }
            if (connection.responseCode != 200) return@withContext Result(false)
            val json=connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
            val tag=json.optString("tag_name")
            if (!Regex("^v?\\d+\\.\\d+\\.\\d+$").matches(tag)) return@withContext Result(false)
            p.edit().putString("tag",tag).putLong("last",System.currentTimeMillis()).apply()
            result(tag)
        } catch (_: Exception) { Result(false) }
        finally { connection?.disconnect() }
    }
    fun open(c: Context) {
        try { c.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(RELEASE_PAGE))) }
        catch (_: Exception) { Toast.makeText(c,"تعذر فتح صفحة التحديث",Toast.LENGTH_SHORT).show() }
    }
}
