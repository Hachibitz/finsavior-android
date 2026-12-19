package br.com.finsavior.data.model

import kotlinx.serialization.Serializable

@Serializable
enum class SubscriptionStatusEnum {
    ACTIVE,
    CANCELED_AT_PERIOD_END,
    INACTIVE,
    PAST_DUE
}

@Serializable
data class Plan(
    val planId: String = "FREE",
    val planDs: String = "Free",
    val subscriptionStatus: SubscriptionStatusEnum? = null,
    val subscriptionProvider: String? = null
)

@Serializable
data class UserProfile(
    val id: Long = 0L,
    val username: String = "",
    val email: String = "",
    val firstName: String = "",
    val lastName: String = "",
    val name: String = "",
    val profilePicture: String? = null,
    val plan: Plan = Plan(),
    val coins: Int = 0,
    val phoneNumber: String? = null,
    val isWhatsappEnabled: Boolean = false,
    val roles: List<String> = emptyList(),
    val isAdmin: Boolean = false
)

@Serializable
data class Category(
    val id: String,
    val name: String,
    val icon: String,
    val color: String
)

@Serializable
data class Goal(
    val id: String,
    val name: String,
    val targetAmount: Double,
    val currentAmount: Double,
    val deadline: String,
    val category: String? = null
)

@Serializable
data class EnableWhatsappRequest(
    val isEnabled: Boolean,
    val phoneNumber: String
)

@Serializable
data class ChangePasswordRequest(
    val username: String,
    val currentPassword: String,
    val newPassword: String
)

@Serializable
data class DeleteAccountRequest(
    val username: String,
    val password: String,
    val confirmation: Boolean
)
