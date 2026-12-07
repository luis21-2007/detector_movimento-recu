package mx.edu.utez.movimiento.data.remote.dto

data class MovimientoRequestDto(
    val fuerzaG: Float,
    val umbral: Float,
    val fecha: String
)