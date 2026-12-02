package roey.apel.flydubaiapp.feature.booking.presentation.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

// put it in transformations folder instead, or as private objects inside the relevant textfields e.g CardNumberTextField
/** Shows a digits-only card number in groups of four ("4242 4242 4242 4242"). The state keeps only the digits. */
object CardNumberVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = digits.chunked(GROUP_SIZE).joinToString(separator = " ")

        val offsetMapping = object : OffsetMapping {
            // A space comes before every group except the first, so the cursor shifts by one per completed group.
            override fun originalToTransformed(offset: Int): Int =
                if (offset == 0) 0 else offset + (offset - 1) / GROUP_SIZE

            override fun transformedToOriginal(offset: Int): Int =
                (offset - offset / (GROUP_SIZE + 1)).coerceIn(0, digits.length)
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }

    private const val GROUP_SIZE = 4
}

/** Shows digits-only "MMYY" as "MM/YY". The state keeps only the digits. */
object ExpiryVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formatted = if (digits.length > MONTH_LENGTH) {
            "${digits.take(MONTH_LENGTH)}/${digits.drop(MONTH_LENGTH)}"
        } else {
            digits
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int =
                if (offset <= MONTH_LENGTH) offset else offset + 1

            override fun transformedToOriginal(offset: Int): Int =
                (if (offset <= MONTH_LENGTH) offset else offset - 1).coerceIn(0, digits.length)
        }
        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }

    private const val MONTH_LENGTH = 2
}
