package mx.edu.utez.movimiento
import android.content.Context
import mx.edu.utez.movimiento.data.local.AppDatabase
import mx.edu.utez.movimiento.data.remote.RetrofitClient
import mx.edu.utez.movimiento.data.repository.MovimientoRepository
import mx.edu.utez.movimiento.data.sensor.AccelerometerSensorManager

class AppContainer(context: Context) {

    private val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    val sensorManager: AccelerometerSensorManager by lazy {
        AccelerometerSensorManager(context)
    }

    val movimientoRepository: MovimientoRepository by lazy {
        MovimientoRepository(
            movimientoDao = database.movimientoDao(),
            apiService = RetrofitClient.apiService
        )
    }
}