package roey.apel.flydubaiapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import roey.apel.flydubaiapp.core.presentation.main.MainViewModel
import roey.apel.flydubaiapp.core.presentation.theme.FlyDubaiTheme
import roey.apel.flydubaiapp.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FlyDubaiTheme {
                val viewModel = koinViewModel<MainViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()

                // Reading the token takes a few milliseconds; wait so the wrong first screen never flashes.
                if (!state.isCheckingSession) {
                    AppNavGraph(isLoggedIn = state.isLoggedIn)
                }
            }
        }
    }
}
