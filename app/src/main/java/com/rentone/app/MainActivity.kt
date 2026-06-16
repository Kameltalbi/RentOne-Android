package com.rentone.app

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rentone.app.ui.navigation.RentOneNavHost
import com.rentone.app.ui.theme.RentOneTheme
import com.rentone.app.ui.viewmodel.RentOneViewModel
import com.rentone.app.ui.viewmodel.RentOneViewModelFactory

class MainActivity : FragmentActivity() {
    private val container by lazy { AppContainer(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: RentOneViewModel = viewModel(
                factory = RentOneViewModelFactory(container)
            )
            val state by viewModel.uiState.collectAsState()

            // Verrouiller uniquement quand l'app quitte le premier plan,
            // pas quand un picker système (photos, fichiers) s'ouvre.
            DisposableEffect(viewModel) {
                val owner = ProcessLifecycleOwner.get()
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP) {
                        viewModel.lockApp()
                    }
                }
                owner.lifecycle.addObserver(observer)
                onDispose { owner.lifecycle.removeObserver(observer) }
            }

            RentOneTheme(darkTheme = state.darkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RentOneNavHost(
                        viewModel = viewModel,
                        activity = this@MainActivity
                    )
                }
            }
        }
    }
}
