package com.example.proj_soundvault.data.repository

import com.example.proj_soundvault.data.model.CreateOfferRequest
import com.example.proj_soundvault.data.model.OfferConstants
import com.example.proj_soundvault.data.model.RespondOfferRequest
import com.example.proj_soundvault.data.model.TransactionOffer
import com.example.proj_soundvault.data.remote.ApiService
import org.json.JSONObject

class OfferRepository(private val apiService: ApiService) {

    suspend fun getOffers(
        type: String = OfferConstants.TAB_OUTGOING,
        status: String? = null,
        search: String? = null
    ): Result<List<TransactionOffer>> {
        return try {
            val response = apiService.getOffers(
                type = type,
                status = status?.takeIf { it.isNotBlank() },
                search = search?.trim()?.takeIf { it.isNotEmpty() }
            )
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(
                    Exception(
                        parseErrorMessage(
                            response.errorBody()?.string(),
                            "Gagal memuat daftar penawaran"
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    suspend fun createOffer(
        itemId: Int,
        offerType: String,
        offeredPrice: Double? = null
    ): Result<String> {
        return try {
            val request = CreateOfferRequest(
                itemId = itemId,
                offerType = offerType,
                offeredPrice = offeredPrice
            )
            val response = apiService.createOffer(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Penawaran berhasil dikirim")
            } else {
                Result.failure(
                    Exception(
                        parseErrorMessage(
                            response.errorBody()?.string(),
                            "Gagal mengajukan penawaran"
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    suspend fun respondOffer(offerId: Int, action: String): Result<String> {
        return try {
            val response = apiService.respondOffer(offerId, RespondOfferRequest(action = action))
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Respon penawaran berhasil diproses")
            } else {
                Result.failure(
                    Exception(
                        parseErrorMessage(
                            response.errorBody()?.string(),
                            "Gagal memproses respon penawaran"
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    suspend fun cancelOffer(offerId: Int): Result<String> {
        return try {
            val response = apiService.cancelOffer(offerId)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Penawaran berhasil dibatalkan")
            } else {
                Result.failure(
                    Exception(
                        parseErrorMessage(
                            response.errorBody()?.string(),
                            "Gagal membatalkan penawaran"
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    suspend fun completeOffer(offerId: Int): Result<String> {
        return try {
            val response = apiService.completeOffer(offerId)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Transaksi berhasil diselesaikan")
            } else {
                Result.failure(
                    Exception(
                        parseErrorMessage(
                            response.errorBody()?.string(),
                            "Gagal menyelesaikan transaksi"
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    private fun parseErrorMessage(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            JSONObject(errorBody).optString("message").takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
