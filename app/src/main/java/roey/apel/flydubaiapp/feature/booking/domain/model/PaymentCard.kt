package roey.apel.flydubaiapp.feature.booking.domain.model

data class PaymentCard(
    val number: String,
    val holderName: String,
    val expiryMonth: Int,
    val expiryYear: Int,
    val cvv: String,
)
