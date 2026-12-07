package mx.edu.utez.movimiento.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import mx.edu.utez.movimiento.data.local.entity.MovimientoEntity

@Dao
interface MovimientoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarMovimiento(movimiento: MovimientoEntity): Long

    @Query("SELECT * FROM movimientos ORDER BY id DESC")
    fun obtenerHistorial(): Flow<List<MovimientoEntity>>

    @Query("DELETE FROM movimientos")
    suspend fun limpiarHistorial()
}