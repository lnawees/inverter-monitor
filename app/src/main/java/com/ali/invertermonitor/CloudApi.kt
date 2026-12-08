package com.ali.invertermonitor

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class ApiException(val code: Int, message: String) : IOException(message)

/** Minimal client for the i.Solar cloud API. */
class CloudApi(private val session: Session) {

    companion object {
        const val BASE = "https://www.tumcapp.com/app"
        const val CODE_OK = 0
        const val CODE_LOGIN_EXPIRED = 450
    }

    /** Logs in with username + plain password; stores token, vrtKey and password hash. */
    suspend fun login(username: String, password: String) {
        loginWithHash(username, Signer.md5(password))
    }

    suspend fun loginWithHash(username: String, passwordMd5: String) {
        session.token = ""
        session.vrtKey = ""
        val res = call("POST", "/api/mobile/user/login", linkedMapOf("username" to username, "password" to passwordMd5))
        val data = res.getJSONObject("data")
        session.username = username
        session.passwordMd5 = passwordMd5
        session.token = data.optString("token")
        session.vrtKey = data.optString("vrtKey")
    }

    /** Devices on this account. Each item has at least "deviceSn". */
    suspend fun myDevices(): List<JSONObject> {
        val res = authed("POST", "/api/mobile/deviceUser/getMyDevice",
            linkedMapOf("openPage" to "1", "pageNum" to "1", "pageSize" to "50", "groupId" to "0"))
        val data = res.opt("data")
        val arr = when (data) {
            is JSONObject -> data.optJSONArray("list")
            is org.json.JSONArray -> data
            else -> null
        } ?: return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
    }

    /** Latest live values for one inverter. */
    suspend fun realData(deviceSn: String): JSONObject {
        val res = authed("POST", "/api/mobile/realData/getRealByDeviceSn", linkedMapOf("deviceSn" to deviceSn))
        return res.optJSONObject("data") ?: JSONObject()
    }

    /** Calls an endpoint, logging in again once if the token has expired. */
    private suspend fun authed(method: String, path: String, params: LinkedHashMap<String, String>): JSONObject {
        return try {
            call(method, path, params)
        } catch (e: ApiException) {
            if (e.code != CODE_LOGIN_EXPIRED || session.passwordMd5.isEmpty()) throw e
            loginWithHash(session.username, session.passwordMd5)
            call(method, path, params)
        }
    }

    private suspend fun call(method: String, path: String, params: LinkedHashMap<String, String>): JSONObject =
        withContext(Dispatchers.IO) {
            val encoded = params.entries.joinToString("&") {
                URLEncoder.encode(it.key, "UTF-8") + "=" + URLEncoder.encode(it.value, "UTF-8")
            }
            val url = if (method == "GET" && encoded.isNotEmpty()) "$BASE$path?$encoded" else "$BASE$path"
            val conn = URL(url).openConnection() as HttpURLConnection
            try {
                conn.requestMethod = method
                conn.connectTimeout = 20_000
                conn.readTimeout = 30_000
                conn.setRequestProperty("content-type", "application/x-www-form-urlencoded")
                conn.setRequestProperty("token", session.token)
                conn.setRequestProperty("vrt", Signer.vrt(params, session.vrtKey))
                if (method != "GET") {
                    conn.doOutput = true
                    conn.outputStream.use { it.write(encoded.toByteArray()) }
                }
                val status = conn.responseCode
                val body = (if (status in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader()?.use { it.readText() } ?: ""
                if (status !in 200..299) throw ApiException(status, "HTTP $status: ${body.take(200)}")
                val json = JSONObject(body)
                val code = json.optString("code").toIntOrNull() ?: -1
                if (code != CODE_OK) {
                    val msg = json.optString("msg").ifEmpty { json.optString("message") }
                    throw ApiException(code, "Server code $code${if (msg.isNotEmpty()) ": $msg" else ""}")
                }
                json
            } finally {
                conn.disconnect()
            }
        }
}
