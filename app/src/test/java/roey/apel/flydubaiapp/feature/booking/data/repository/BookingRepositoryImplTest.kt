package roey.apel.flydubaiapp.feature.booking.data.repository

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import roey.apel.flydubaiapp.core.FakeSessionStorage
import roey.apel.flydubaiapp.core.TestUser
import roey.apel.flydubaiapp.core.domain.model.User
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.booking.TestBooking
import roey.apel.flydubaiapp.feature.booking.data.local.dao.BookingDao
import roey.apel.flydubaiapp.feature.booking.data.local.model.BookingEntity
import roey.apel.flydubaiapp.feature.booking.data.mapper.toBookingEntity
import roey.apel.flydubaiapp.feature.booking.data.remote.api.BookingApi

class BookingRepositoryImplTest {

    private val otherUser = User(id = 9, name = "Someone Else", email = "else@example.com")

    private val session = FakeSessionStorage(TestUser)
    private val dao = FakeBookingDao()

    // The history and confirmation reads never call the backend, so the client is never used.
    private fun repository() = BookingRepositoryImpl(BookingApi(HttpClient(OkHttp)), dao, session)

    @Test
    fun `history only shows the signed-in user's trips`() = runTest {
        dao.rows.value = listOf(
            TestBooking.toBookingEntity(userId = TestUser.id),
            TestBooking.copy(id = 99).toBookingEntity(userId = otherUser.id),
        )
        val repository = repository()

        assertEquals(listOf(TestBooking.id), repository.observeBookings().first().map { it.id })

        session.user.value = otherUser
        assertEquals(listOf(99), repository.observeBookings().first().map { it.id })
    }

    @Test
    fun `history is empty when logged out`() = runTest {
        dao.rows.value = listOf(TestBooking.toBookingEntity(userId = TestUser.id))
        session.user.value = null

        assertTrue(repository().observeBookings().first().isEmpty())
    }

    @Test
    fun `a booking of another user cannot be opened`() = runTest {
        dao.rows.value = listOf(TestBooking.toBookingEntity(userId = otherUser.id))
        val repository = repository()

        assertEquals(Result.Error(DataError.Local.NOT_FOUND), repository.getBooking(TestBooking.id))

        session.user.value = otherUser
        assertEquals(Result.Success(TestBooking), repository.getBooking(TestBooking.id))
    }
}

private class FakeBookingDao : BookingDao {
    val rows = MutableStateFlow<List<BookingEntity>>(emptyList())

    override suspend fun upsert(booking: BookingEntity) {
        rows.value = rows.value.filterNot { it.id == booking.id } + booking
    }

    override fun observeAll(userId: Int): Flow<List<BookingEntity>> =
        rows.map { all -> all.filter { it.userId == userId } }

    override suspend fun getById(userId: Int, bookingId: Int): BookingEntity? =
        rows.value.firstOrNull { it.userId == userId && it.id == bookingId }
}
