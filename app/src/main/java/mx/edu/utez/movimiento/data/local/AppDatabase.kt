package mx.edu.utez.movimiento.data.local
import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import mx.edu.utez.movimiento.data.local.dao.MovimientoDao
import mx.edu.utez.movimiento.data.local.entity.MovimientoEntity

@Database(
    entities = [MovimientoEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun movimientoDao(): MovimientoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "detector_movimiento_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}