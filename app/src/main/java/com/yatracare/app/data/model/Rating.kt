package com.yatracare.app.data.model

data class Rating(
    val id: Long = 0,
    val bookingId: String = "",
    val userId: String = "",
    val mechanicId: String = "",
    val rating: Float = 0f, // 1-5 stars
    val review: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val ratedBy: RatedBy = RatedBy.USER
)

enum class RatedBy {
    USER,      // User rating the mechanic
    MECHANIC   // Mechanic rating the user
}

data class MechanicProfile(
    val mechanicId: String = "",
    val name: String = "",
    val phone: String = "",
    val averageRating: Float = 0f,
    val totalRatings: Int = 0,
    val services: List<String> = emptyList(),
    val isOnline: Boolean = false,
    val walletBalance: Int = 500
)

data class Booking(
    val id: String = "",
    val userId: String = "",
    val mechanicId: String = "",
    val serviceType: String = "",
    val price: Int = 0,
    val status: BookingStatus = BookingStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis(),
    val location: String = "",
    val otp: String = "",
    val isRated: Boolean = false
)

enum class BookingStatus {
    PENDING,
    ACCEPTED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
