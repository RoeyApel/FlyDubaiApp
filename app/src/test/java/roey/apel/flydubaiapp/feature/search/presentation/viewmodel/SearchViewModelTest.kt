package roey.apel.flydubaiapp.feature.search.presentation.viewmodel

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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import roey.apel.flydubaiapp.core.FakeSessionStorage
import roey.apel.flydubaiapp.core.TestUser
import roey.apel.flydubaiapp.core.domain.model.City
import roey.apel.flydubaiapp.feature.search.domain.model.RideSearchResult
import roey.apel.flydubaiapp.core.domain.util.DataError
import roey.apel.flydubaiapp.core.domain.util.Result
import roey.apel.flydubaiapp.feature.search.domain.repository.SearchRepository

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val pune = City(1, "Pune")
    private val mumbai = City(2, "Mumbai")
    private val date = LocalDate.of(2026, 12, 2)

    private lateinit var repository: FakeSearchRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repository = FakeSearchRepository(Result.Success(listOf(pune, mumbai)))
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private val session = FakeSessionStorage(TestUser)

    private fun viewModel() = SearchViewModel(repository, session)

    @Test
    fun `greets the signed-in user by first name`() {
        val viewModel = viewModel()
        assertEquals("Roey", viewModel.state.value.userFirstName)

        session.user.value = TestUser.copy(name = "  Dana  ")
        assertEquals("Dana", viewModel.state.value.userFirstName)

        session.user.value = null
        assertNull(viewModel.state.value.userFirstName)
    }

    @Test
    fun `logout asks first and only clears the session once confirmed`() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(SearchAction.OnLogoutClick)
        assertTrue(viewModel.state.value.isLogoutDialogVisible)

        viewModel.onAction(SearchAction.OnLogoutDismiss)
        assertFalse(viewModel.state.value.isLogoutDialogVisible)
        assertEquals(0, session.clearSessionCalls)

        viewModel.onAction(SearchAction.OnLogoutClick)
        viewModel.onAction(SearchAction.OnLogoutConfirm)
        assertFalse(viewModel.state.value.isLogoutDialogVisible)
        assertEquals(1, session.clearSessionCalls)
        assertNull(session.user.value)
    }

    @Test
    fun `loads cities on creation`() {
        val viewModel = viewModel()

        assertEquals(listOf(pune, mumbai), viewModel.state.value.cities)
        assertFalse(viewModel.state.value.isLoadingCities)
        assertFalse(viewModel.state.value.hasCitiesLoadFailed)
    }

    @Test
    fun `failed city load flags the error and retry recovers`() = runTest {
        repository.cities = Result.Error(DataError.Network.NO_INTERNET)
        val viewModel = viewModel()

        assertTrue(viewModel.state.value.hasCitiesLoadFailed)
        assertFalse(viewModel.state.value.isLoadingCities)

        repository.cities = Result.Success(listOf(pune))
        viewModel.onAction(SearchAction.OnRetryLoadCitiesClick)

        assertEquals(listOf(pune), viewModel.state.value.cities)
        assertFalse(viewModel.state.value.hasCitiesLoadFailed)
    }

    @Test
    fun `search is only possible once origin, destination and date are chosen`() {
        val viewModel = viewModel()
        assertFalse(viewModel.state.value.canSearch)

        viewModel.onAction(SearchAction.OnOriginCitySelect(pune))
        viewModel.onAction(SearchAction.OnDestinationCitySelect(mumbai))
        assertFalse(viewModel.state.value.canSearch)

        viewModel.onAction(SearchAction.OnDateSelect(date))
        assertTrue(viewModel.state.value.canSearch)
    }

    @Test
    fun `picking the destination city as origin clears the destination`() {
        val viewModel = viewModel()
        viewModel.onAction(SearchAction.OnOriginCitySelect(pune))
        viewModel.onAction(SearchAction.OnDestinationCitySelect(mumbai))

        viewModel.onAction(SearchAction.OnOriginCitySelect(mumbai))

        assertEquals(mumbai, viewModel.state.value.originCity)
        assertNull(viewModel.state.value.destinationCity)
    }

    @Test
    fun `picking the origin city as destination clears the origin`() {
        val viewModel = viewModel()
        viewModel.onAction(SearchAction.OnOriginCitySelect(pune))

        viewModel.onAction(SearchAction.OnDestinationCitySelect(pune))

        assertEquals(pune, viewModel.state.value.destinationCity)
        assertNull(viewModel.state.value.originCity)
    }

    @Test
    fun `swap exchanges origin and destination`() {
        val viewModel = viewModel()
        viewModel.onAction(SearchAction.OnOriginCitySelect(pune))
        viewModel.onAction(SearchAction.OnDestinationCitySelect(mumbai))

        viewModel.onAction(SearchAction.OnSwapCitiesClick)

        assertEquals(mumbai, viewModel.state.value.originCity)
        assertEquals(pune, viewModel.state.value.destinationCity)
    }

    @Test
    fun `search click navigates to results with an ISO date`() = runTest {
        val viewModel = viewModel()
        viewModel.onAction(SearchAction.OnOriginCitySelect(pune))
        viewModel.onAction(SearchAction.OnDestinationCitySelect(mumbai))
        viewModel.onAction(SearchAction.OnDateSelect(date))

        viewModel.onAction(SearchAction.OnSearchClick)

        assertEquals(
            SearchEvent.NavigateToResults(originCityId = 1, destinationCityId = 2, date = "2026-12-02"),
            viewModel.events.first(),
        )
    }
}

private class FakeSearchRepository(
    var cities: Result<List<City>, DataError.Network>,
) : SearchRepository {
    override suspend fun getCities(): Result<List<City>, DataError.Network> = cities

    override suspend fun searchRides(
        originCityId: Int,
        destinationCityId: Int,
        date: LocalDate,
    ): Result<RideSearchResult, DataError.Network> =
        Result.Success(RideSearchResult(City(originCityId, "origin"), City(destinationCityId, "destination"), date, emptyList()))
}
