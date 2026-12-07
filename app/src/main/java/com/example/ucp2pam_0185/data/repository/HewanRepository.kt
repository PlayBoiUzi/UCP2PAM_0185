package com.example.ucp2pam_0185.data.repository

import com.example.ucp2pam_0185.data.model.Hewan
import com.example.ucp2pam_0185.data.model.HewanRequest
import com.example.ucp2pam_0185.data.remote.ApiErrorParser
import com.example.ucp2pam_0185.data.remote.TernakApiService

interface HewanRepository {
    suspend fun getAllHewan(search: String? = null, status: String? = null): Result<List<Hewan>>
    suspend fun getHewanById(id: Int): Result<Hewan>
    suspend fun createHewan(request: HewanRequest): Result<Hewan>
    suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan>
    suspend fun deleteHewan(id: Int): Result<String>
}

class NetworkHewanRepository(
    private val apiService: TernakApiService
) : HewanRepository {

    override suspend fun getAllHewan(search: String?, status: String?): Result<List<Hewan>> {
        return try {
            val cleanSearch = search?.trim()?.takeIf { it.isNotEmpty() }
            val cleanStatus = status?.takeIf { it == "tersedia" || it == "terjual" }
            val response = apiService.getAllHewan(search = cleanSearch, status = cleanStatus)
            Result.success(response.data)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parse(e)))
        }
    }

    override suspend fun getHewanById(id: Int): Result<Hewan> {
        return try {
            val response = apiService.getHewanById(id)
            val data = response.data
                ?: return Result.failure(Exception("Data hewan tidak ditemukan"))
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parse(e)))
        }
    }

    override suspend fun createHewan(request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.createHewan(request)
            val data = response.data
                ?: return Result.failure(Exception(response.message))
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parse(e)))
        }
    }

    override suspend fun updateHewan(id: Int, request: HewanRequest): Result<Hewan> {
        return try {
            val response = apiService.updateHewan(id, request)
            val data = response.data
                ?: return Result.failure(Exception(response.message))
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parse(e)))
        }
    }

    override suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(id)
            Result.success(response.message.ifBlank { "Data hewan berhasil dihapus" })
        } catch (e: Exception) {
            Result.failure(Exception(ApiErrorParser.parse(e)))
        }
    }
}
