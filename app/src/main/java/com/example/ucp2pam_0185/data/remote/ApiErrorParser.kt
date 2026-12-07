package com.example.ucp2pam_0185.data.remote

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException

object ApiErrorParser {
    fun parse(throwable: Throwable): String {
        return when (throwable) {
            is HttpException -> {
                val rawBody = try {
                    throwable.response()?.errorBody()?.string()
                } catch (_: Exception) {
                    null
                }
                parseErrorJson(rawBody, throwable.code())
            }
            is ConnectException ->
                "Gagal terhubung ke Server Backend (10.0.2.2:3000). Pastikan server Node.js & MySQL sudah berjalan."
            is SocketTimeoutException ->
                "Koneksi ke server timeout. Periksa jaringan atau status Backend API."
            is IOException ->
                "Gangguan jaringan: tidak dapat menghubungi server TernakKU."
            else ->
                throwable.localizedMessage ?: "Terjadi kesalahan yang tidak diketahui."
        }
    }

    fun parseErrorJson(rawBody: String?, httpCode: Int): String {
        if (!rawBody.isNullOrBlank()) {
            try {
                val json = JSONObject(rawBody)
                val message = json.optString("message")
                if (message.isNotBlank()) return message

                val errors = json.optJSONArray("errors")
                if (errors != null && errors.length() > 0) {
                    val firstErr = errors.optJSONObject(0)
                    val errMsg = firstErr?.optString("msg").orEmpty()
                    if (errMsg.isNotBlank()) return errMsg
                }
            } catch (_: Exception) {
                // ignore malformed json
            }
        }
        return when (httpCode) {
            400 -> "Data yang dikirim tidak valid (400)."
            401 -> "Autentikasi gagal atau token tidak ditemukan (401)."
            403 -> "Akses ditolak: token JWT tidak valid atau kadaluarsa (403)."
            404 -> "Data tidak ditemukan di server (404)."
            500, 503 -> "Terjadi gangguan pada server atau koneksi database MySQL ($httpCode)."
            else -> "Terjadi kesalahan server (HTTP $httpCode)."
        }
    }
}
