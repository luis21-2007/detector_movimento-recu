package mx.edu.utez.movimiento
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import mx.edu.utez.movimiento.ui.screens.DetectorScreen
import mx.edu.utez.movimiento.ui.theme.MovimientoTheme
import mx.edu.utez.movimiento.ui.viewmodels.DetectorViewModel
import mx.edu.utez.movimiento.ui.viewmodels.DetectorViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)


        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        val appContainer = AppContainer(applicationContext)

        setContent {
            MovimientoTheme {
                val viewModel: DetectorViewModel = viewModel(
                    factory = DetectorViewModelFactory(
                        repository = appContainer.movimientoRepository,
                        sensorManager = appContainer.sensorManager
                    )
                )
                DetectorScreen(viewModel = viewModel)
            }
        }
    }
}