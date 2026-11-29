package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

import kotlin.time.Instant
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import roey.apel.flydubaiapp.core.domain.model.BusType
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.core.domain.model.Ride
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.search.domain.model.RideSearchResult
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository
import roey.apel.flydubaiapp.feature.search.presentation.navigation.SearchRoute

@OptIn(ExperimentalCoroutinesApi::class)
class ResultsViewModelTest {

    private val pune = City(1, "Pune")
    private val mumbai = City(2, "Mumbai")
    private val route = SearchRoute.Results(originCityId = 1, destinationCityId = 2, date = "2026-12-02")
    private val ride = Ride(
        id = 7,
        origin = pune,
        destination = mumbai,
        departureAt = Instant.parse("2026-12-02T09:00:00Z"),
        arrivalAt = Instant.parse("2026-12-02T12:30:00Z"),
        durationMinutes = 210,
        price = 600.0,
        busCompanyName = "Expo bus service",
        busType = BusType.AC_SLEEPER_2_2,
    )

    private lateinit var repository: FakeRidesRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeRidesRepository(Result.Success(RideSearchResult(pune, mumbai, LocalDate.of(2026, 12, 2), listOf(ride))))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun viewModel() = ResultsViewModel(route, repository)

    @Test
    fun `loads rides for the route and formats them`() {
        val viewModel = viewModel()

        val state = viewModel.state.value
        assertEquals(LocalDate.of(2026, 12, 2), repository.lastDate)
        assertEquals("Pune", state.originCityName)
        assertEquals("Mumbai", state.destinationCityName)
        assertEquals(1, state.rides.size)
        assertEquals("$600.00", state.rides.single().formattedPrice)
        assertEquals("3h 30m", state.rides.single().formattedDuration)
        assertFalse(state.isLoading)
        assertFalse(state.isEmpty)
    }

    @Test
    fun `no rides is an empty state, not an error`() {
        repository.result = Result.Success(RideSearchResult(pune, mumbai, LocalDate.of(2026, 12, 2), emptyList()))

        val state = viewModel().state.value

        assertTrue(state.isEmpty)
        assertEquals("Pune", state.originCityName)
        assertFalse(state.hasLoadFailed)
    }

    @Test
    fun `failure flags the error and retry recovers`() {
        repository.result = Result.Error(DataError.Network.NO_INTERNET)
        val viewModel = viewModel()
        assertTrue(viewModel.state.value.hasLoadFailed)
        assertFalse(viewModel.state.value.isLoading)

        repository.result = Result.Success(RideSearchResult(pune, mumbai, LocalDate.of(2026, 12, 2), listOf(ride)))
        viewModel.onAction(ResultsAction.OnRetryClick)

        assertFalse(viewModel.state.value.hasLoadFailed)
        assertEquals(1, viewModel.state.value.rides.size)
    }

    @Test
    fun `ride click navigates to seat selection`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(ResultsAction.OnRideClick(7))

        assertEquals(ResultsEvent.NavigateToSeatSelection(7), viewModel.events.first())
    }

    @Test
    fun `back click navigates back`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(ResultsAction.OnBackClick)

        assertEquals(ResultsEvent.NavigateBack, viewModel.events.first())
    }
}

private class FakeRidesRepository(
    var result: Result<RideSearchResult, DataError.Network>,
) : SearchRepository {
    var lastDate: LocalDate? = null

    override suspend fun getCities(): Result<List<City>, DataError.Network> = Result.Success(emptyList())

    override suspend fun searchRides(
        originCityId: Int,
        destinationCityId: Int,
        date: LocalDate,
    ): Result<RideSearchResult, DataError.Network> {
        lastDate = date
        return result
    }
}
