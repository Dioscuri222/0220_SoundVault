package com.example.proj_soundvault.data.repository

import com.example.proj_soundvault.data.model.CreateWishlistRequest
import com.example.proj_soundvault.data.model.UpdateWishlistNotesRequest
import com.example.proj_soundvault.data.model.WishlistItem
import com.example.proj_soundvault.data.remote.ApiService
import org.json.JSONObject

class WishlistRepository(private val apiService: ApiService) {

    suspend fun getWishlists(search: String? = null): Result<List<WishlistItem>> {
        return try {
            val response = apiService.getWishlists(search?.trim()?.takeIf { it.isNotEmpty() })
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.data ?: emptyList())
            } else {
                Result.failure(
                    Exception(parseError(response.errorBody()?.string(), "Gagal memuat daftar wishlist"))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    suspend fun addWishlist(itemId: Int, notes: String? = null): Result<WishlistItem> {
        return try {
            val response = apiService.addWishlist(CreateWishlistRequest(itemId = itemId, notes = notes))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(parseError(response.errorBody()?.string(), "Gagal menambahkan ke wishlist"))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    suspend fun updateNotes(idWishlist: Int, notes: String): Result<WishlistItem> {
        return try {
            val response = apiService.updateWishlistNotes(idWishlist, UpdateWishlistNotesRequest(notes = notes))
            val body = response.body()
            if (response.isSuccessful && body?.success == true && body.data != null) {
                Result.success(body.data)
            } else {
                Result.failure(
                    Exception(parseError(response.errorBody()?.string(), "Gagal memperbarui catatan"))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    suspend fun deleteWishlist(idWishlist: Int): Result<String> {
        return try {
            val response = apiService.deleteWishlist(idWishlist)
            if (response.isSuccessful && response.body()?.success == true) {
                Result.success(response.body()?.message ?: "Produk dihapus dari wishlist")
            } else {
                Result.failure(
                    Exception(parseError(response.errorBody()?.string(), "Gagal menghapus wishlist"))
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Koneksi gagal: ${e.localizedMessage ?: "Periksa jaringan Anda"}"))
        }
    }

    private fun parseError(rawBody: String?, fallback: String): String {
        if (rawBody.isNullOrBlank()) return fallback
        return try {
            JSONObject(rawBody).optString("message").takeIf { it.isNotBlank() } ?: fallback
        } catch (_: Exception) {
            fallback
        }
    }
}
