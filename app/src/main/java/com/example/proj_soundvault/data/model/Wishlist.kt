package com.example.proj_soundvault.data.model

import com.google.gson.annotations.SerializedName
import java.text.NumberFormat
import java.util.Locale

data class WishlistItem(
    @SerializedName("id_wishlist") val idWishlist: Int,
    @SerializedName("user_id") val userId: Int,
    @SerializedName("item_id") val itemId: Int,
    @SerializedName("notes") val notes: String? = null,
    @SerializedName("created_at") val createdAt: String? = null,
    @SerializedName("item_name") val itemName: String,
    @SerializedName("category") val category: String,
    @SerializedName("item_condition") val itemCondition: String,
    @SerializedName("price") val price: String,
    @SerializedName("item_status") val itemStatus: String,
    @SerializedName("brand_name") val brandName: String,
    @SerializedName("seller_name") val sellerName: String
) {
    fun formattedPrice(): String {
        val value = price.toDoubleOrNull() ?: 0.0
        val formatter = NumberFormat.getNumberInstance(Locale("in", "ID"))
        formatter.maximumFractionDigits = 0
        return "Rp ${formatter.format(value)}"
    }
}

data class CreateWishlistRequest(
    @SerializedName("item_id") val itemId: Int,
    @SerializedName("notes") val notes: String? = null
)

data class UpdateWishlistNotesRequest(
    @SerializedName("notes") val notes: String
)
