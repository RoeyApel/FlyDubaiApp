package roey.apel.flydubaiapp.core.domain.util

// doesn't belong in util, even put it in a new folder called result.

/** Marker for every typed error that can travel inside a [Result]. */
interface Error

/** Typed success/failure wrapper used across all layers instead of throwing for expected failures. */
sealed interface Result<out D, out E : Error> {
    data class Success<out D>(val data: D) : Result<D, Nothing>
    data class Error<out E : roey.apel.flydubaiapp.core.domain.util.Error>(val error: E) : Result<Nothing, E>
}

typealias EmptyResult<E> = Result<Unit, E>

inline fun <T, E : Error, R> Result<T, E>.map(map: (T) -> R): Result<R, E> = when (this) {
    is Result.Error -> Result.Error(error)
    is Result.Success -> Result.Success(map(data))
}

inline fun <T, E : Error> Result<T, E>.onSuccess(action: (T) -> Unit): Result<T, E> = when (this) {
    is Result.Error -> this
    is Result.Success -> {
        action(data)
        this
    }
}

inline fun <T, E : Error> Result<T, E>.onFailure(action: (E) -> Unit): Result<T, E> = when (this) {
    is Result.Error -> {
        action(error)
        this
    }
    is Result.Success -> this
}

fun <T, E : Error> Result<T, E>.asEmptyResult(): EmptyResult<E> = map { }

fun <T, E : Error> Result<T, E>.errorOrNull(): E? = (this as? Result.Error)?.error
