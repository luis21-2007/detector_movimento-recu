package mx.edu.utez.movimiento.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movimientos")
data class MovimientoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fuerzaG: Float,
    val sensibilidad: Float,
    val fecha: String,
    val enviadoApi: Boolean
)