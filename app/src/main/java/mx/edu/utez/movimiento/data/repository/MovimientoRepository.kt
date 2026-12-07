package mx.edu.utez.movimiento.data.repository

import kotlinx.coroutines.flow.Flow
import mx.edu.utez.movimiento.data.local.dao.MovimientoDao
import mx.edu.utez.movimiento.data.local.entity.MovimientoEntity
import mx.edu.utez.movimiento.data.remote.MovimientoApiService
import mx.edu.utez.movimiento.data.remote.dto.MovimientoRequestDto
import retrofit2.HttpException
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class PostResult {
    data object Exito : PostResult()
    data class Error(val mensaje: String) : PostResult()
}

class MovimientoRepository(
    private val movimientoDao: MovimientoDao,
    private val apiService: MovimientoApiService
) {

    val historialMovimientos: Flow<List<MovimientoEntity>> =
        movimientoDao.obtenerHistorial()

    suspend fun registrarUmbralSuperado(
        fuerzaG: Float,
        sensibilidad: Float
    ): PostResult {
        val fechaActual = SimpleDateFormat(
            "dd/MM/yyyy HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        val request = MovimientoRequestDto(
            fuerzaG = fuerzaG,
            umbral = sensibilidad,
            fecha = fechaActual
        )

        var enviadoConExito = false
        val resultadoApi: PostResult = try {
            val response = apiService.registrarMovimiento(request)
            if (response.isSuccessful) {
                enviadoConExito = true
                PostResult.Exito
            } else {
                PostResult.Error("Error del servidor (HTTP ${response.code()}). Guardado en Room.")
            }
        } catch (e: IOException) {
            PostResult.Error("Sin conexión al servidor (localhost:8080). Guardado localmente en Room.")
        } catch (e: HttpException) {
            PostResult.Error("Error HTTP ${e.code()}. Guardado localmente en Room.")
        } catch (e: Exception) {
            PostResult.Error("Error inesperado: ${e.localizedMessage ?: "desconocido"}. Guardado en Room.")
        }

        // Siempre se guarda en Room con la fecha, haya fallado o no el POST
        movimientoDao.insertarMovimiento(
            MovimientoEntity(
                fuerzaG = fuerzaG,
                sensibilidad = sensibilidad,
                fecha = fechaActual,
                enviadoApi = enviadoConExito
            )
        )

        return resultadoApi
    }

    suspend fun limpiarHistorial() {
        movimientoDao.limpiarHistorial()
    }
}