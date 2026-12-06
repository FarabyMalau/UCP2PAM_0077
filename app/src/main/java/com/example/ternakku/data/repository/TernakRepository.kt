package com.example.ternakku.data.repository

import com.example.ternakku.data.local.SessionManager
import com.example.ternakku.data.model.*
import com.example.ternakku.data.remote.ApiService
import com.google.gson.Gson
import retrofit2.Response

class TernakRepository(
    private val apiService: ApiService,
    private val sessionManager: SessionManager
) {
    private val gson = Gson()

    private fun <T> parseError(response: Response<T>): NetworkResult.Error {
        val code = response.code()
        val isUnauthorized = code == 401 || code == 403
        val errorBody = response.errorBody()?.string()

        val parsedMessage = try {
            val errObj = gson.fromJson(errorBody, ErrorResponse::class.java)
            errObj?.errors?.firstOrNull()?.message
                ?: errObj?.message
                ?: "Terjadi kesalahan pada server (Kode: $code)"
        } catch (e: Exception) {
            "Gagal memproses respons server (Kode: $code)"
        }

        return NetworkResult.Error(message = parsedMessage, isUnauthorized = isUnauthorized)
    }

    suspend fun login(email: String, password: String): NetworkResult<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                sessionManager.saveSession(body.token, body.user.id, body.user.username)
                NetworkResult.Success(body)
            } else {
                parseError(response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Koneksi gagal: Pastikan server backend berjalan (${e.localizedMessage})")
        }
    }

    suspend fun register(username: String, email: String, password: String): NetworkResult<RegisterResponse> {
        return try {
            val response = apiService.register(RegisterRequest(username.trim(), email.trim(), password))
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!)
            } else {
                parseError(response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Koneksi gagal: ${e.localizedMessage}")
        }
    }

    suspend fun getAllHewan(): NetworkResult<List<HewanDto>> {
        return try {
            val response = apiService.getAllHewan()
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!.data)
            } else {
                parseError(response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Gagal memuat data ternak: ${e.localizedMessage}")
        }
    }

    suspend fun createHewan(request: HewanRequest): NetworkResult<HewanDto> {
        return try {
            val response = apiService.createHewan(request)
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!.data)
            } else {
                parseError(response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Gagal menambah data ternak: ${e.localizedMessage}")
        }
    }

    suspend fun updateHewan(id: Int, request: HewanRequest): NetworkResult<HewanDto> {
        return try {
            val response = apiService.updateHewan(id, request)
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!.data)
            } else {
                parseError(response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Gagal memperbarui data ternak: ${e.localizedMessage}")
        }
    }

    suspend fun deleteHewan(id: Int): NetworkResult<String> {
        return try {
            val response = apiService.deleteHewan(id)
            if (response.isSuccessful && response.body() != null) {
                NetworkResult.Success(response.body()!!.message)
            } else {
                parseError(response)
            }
        } catch (e: Exception) {
            NetworkResult.Error("Gagal menghapus data ternak: ${e.localizedMessage}")
        }
    }

    fun logout() {
        sessionManager.clearSession()
    }
}