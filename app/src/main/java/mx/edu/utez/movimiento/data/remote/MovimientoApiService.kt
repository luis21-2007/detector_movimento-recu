package mx.edu.utez.movimiento.data.remote

import mx.edu.utez.movimiento.data.remote.dto.MovimientoRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface MovimientoApiService {

    // Ajusta "movimientos" al endpoint exacto de tu backend Spring/Node/etc.
    @POST("movimientos")
    suspend fun registrarMovimiento(
        @Body request: MovimientoRequestDto
    ): Response<Unit>
}