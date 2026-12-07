package mx.edu.utez.movimiento.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.edu.utez.movimiento.data.local.entity.MovimientoEntity
import mx.edu.utez.movimiento.data.repository.MovimientoRepository
import mx.edu.utez.movimiento.data.repository.PostResult
import mx.edu.utez.movimiento.data.sensor.AccelerometerSensorManager

data class DetectorUiState(
    val fuerzaG: Float = 0f,
    val sensibilidad: Float = 15.0f,
    val umbralSuperado: Boolean = false,
    val mensajeEstadoApi: String? = null,
    val esErrorApi: Boolean = false,
    val mostrarHistorial: Boolean = false
)

class DetectorViewModel(
    private val repository: MovimientoRepository,
    private val sensorManager: AccelerometerSensorManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetectorUiState())
    val uiState: StateFlow<DetectorUiState> = _uiState.asStateFlow()

    val historial: StateFlow<List<MovimientoEntity>> =
        repository.historialMovimientos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    private var ultimoDisparoMillis: Long = 0L
    private val cooldownMillis: Long = 1500L

    init {
        iniciarLecturaSensor()
    }

    private fun iniciarLecturaSensor() {
        viewModelScope.launch {
            sensorManager.observeFuerzaG().collect { gActual ->
                val sensibilidadActual = _uiState.value.sensibilidad
                val superado = gActual > sensibilidadActual

                _uiState.update {
                    it.copy(
                        fuerzaG = gActual,
                        umbralSuperado = superado
                    )
                }

                if (superado) {
                    val ahora = System.currentTimeMillis()
                    if (ahora - ultimoDisparoMillis >= cooldownMillis) {
                        ultimoDisparoMillis = ahora
                        procesarDeteccion(gActual, sensibilidadActual)
                    }
                }
            }
        }
    }

    private fun procesarDeteccion(fuerzaG: Float, sensibilidad: Float) {
        viewModelScope.launch {
            when (val resultado = repository.registrarUmbralSuperado(fuerzaG, sensibilidad)) {
                is PostResult.Exito -> {
                    _uiState.update {
                        it.copy(
                            mensajeEstadoApi = "POST enviado (${String.format("%.2f", fuerzaG)} m/s²) y guardado en Room",
                            esErrorApi = false
                        )
                    }
                }
                is PostResult.Error -> {
                    _uiState.update {
                        it.copy(
                            mensajeEstadoApi = resultado.mensaje,
                            esErrorApi = true
                        )
                    }
                }
            }
        }
    }

    fun actualizarSensibilidad(nuevoValor: Float) {
        _uiState.update { it.copy(sensibilidad = nuevoValor) }
    }

    fun toggleHistorial(mostrar: Boolean) {
        _uiState.update { it.copy(mostrarHistorial = mostrar) }
    }

    fun limpiarMensajeApi() {
        _uiState.update { it.copy(mensajeEstadoApi = null) }
    }

    fun limpiarHistorial() {
        viewModelScope.launch {
            repository.limpiarHistorial()
        }
    }
}

class DetectorViewModelFactory(
    private val repository: MovimientoRepository,
    private val sensorManager: AccelerometerSensorManager
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetectorViewModel::class.java)) {
            return DetectorViewModel(repository, sensorManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}