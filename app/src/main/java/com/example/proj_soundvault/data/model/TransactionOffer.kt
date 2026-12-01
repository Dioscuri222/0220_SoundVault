package com.example.proj_soundvault.data.model

import com.google.gson.annotations.SerializedName
import java.text.NumberFormat
import java.util.Locale

data class TransactionOffer(
    @SerializedName("id_offer")
    val idOffer: Int,

    @SerializedName("item_id")
    val itemId: Int,

    @SerializedName("buyer_id")
    val buyerId: Int,

    @SerializedName("offered_price")
    val offeredPrice: String, // PostgreSQL DECIMAL dikembalikan sebagai String ("210000.00")

    @SerializedName("offer_type")
    val offerType: String, // "NEGO", "DIRECT_BUY"

    @SerializedName("status")
    val status: String = "PENDING", // "PENDING", "ACCEPTED", "REJECTED", "CANCELLED", "COMPLETED"

    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("updated_at")
    val updatedAt: String? = null,

    // Kolom JOIN dari GET /api/offers (nullable karena POST/PATCH hanya mengembalikan RETURNING *)
    @SerializedName("seller_id")
    val sellerId: Int? = null,

    @SerializedName("item_name")
    val itemName: String? = null,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("item_condition")
    val itemCondition: String? = null,

    @SerializedName("listing_price")
    val listingPrice: String? = null,

    @SerializedName("listing_status")
    val listingStatus: String? = null,

    @SerializedName("brand_name")
    val brandName: String? = null,

    @SerializedName("buyer_name")
    val buyerName: String? = null,

    @SerializedName("buyer_phone")
    val buyerPhone: String? = null,

    @SerializedName("seller_name")
    val sellerName: String? = null,

    @SerializedName("seller_phone")
    val sellerPhone: String? = null
) {
    fun offeredPriceAsDouble(): Double = offeredPrice.toDoubleOrNull() ?: 0.0

    fun listingPriceAsDouble(): Double = listingPrice?.toDoubleOrNull() ?: 0.0

    fun formattedOfferedPrice(): String = formatRupiah(offeredPriceAsDouble())

    fun formattedListingPrice(): String = formatRupiah(listingPriceAsDouble())

    fun formattedOfferType(): String = when (offerType.uppercase()) {
        OfferConstants.TYPE_DIRECT_BUY -> "Beli Langsung"
        OfferConstants.TYPE_NEGO -> "Nego Harga"
        else -> offerType
    }

    fun formattedStatus(): String = when (status.uppercase()) {
        OfferConstants.STATUS_PENDING -> "Menunggu"
        OfferConstants.STATUS_ACCEPTED -> "Disetujui"
        OfferConstants.STATUS_REJECTED -> "Ditolak"
        OfferConstants.STATUS_CANCELLED -> "Dibatalkan"
        OfferConstants.STATUS_COMPLETED -> "Selesai"
        else -> status
    }

    companion object {
        fun formatRupiah(amount: Double): String {
            val formatter = NumberFormat.getNumberInstance(Locale("in", "ID")).apply {
                maximumFractionDigits = 0
                minimumFractionDigits = 0
            }
            return "Rp ${formatter.format(amount.toLong())}"
        }
    }
}

data class CreateOfferRequest(
    @SerializedName("item_id")
    val itemId: Int,

    @SerializedName("offer_type")
    val offerType: String, // "NEGO" atau "DIRECT_BUY"

    @SerializedName("offered_price")
    val offeredPrice: Double? = null
)

data class RespondOfferRequest(
    @SerializedName("action")
    val action: String // "ACCEPTED" atau "REJECTED"
)

object OfferConstants {
    const val TYPE_NEGO = "NEGO"
    const val TYPE_DIRECT_BUY = "DIRECT_BUY"

    const val TAB_OUTGOING = "outgoing"
    const val TAB_INCOMING = "incoming"

    const val STATUS_PENDING = "PENDING"
    const val STATUS_ACCEPTED = "ACCEPTED"
    const val STATUS_REJECTED = "REJECTED"
    const val STATUS_CANCELLED = "CANCELLED"
    const val STATUS_COMPLETED = "COMPLETED"

    val STATUSES = listOf(
        STATUS_PENDING,
        STATUS_ACCEPTED,
        STATUS_REJECTED,
        STATUS_CANCELLED,
        STATUS_COMPLETED
    )
}
