package com.batterywidget.clone.data

import android.content.Context
import androidx.room.*
import com.batterywidget.clone.model.MyBluetoothDevice
import com.batterywidget.clone.model.WidgetConfiguration
import kotlinx.coroutines.flow.Flow

class StringListConverter {
    @TypeConverter
    fun fromList(list: List<String>): String = list.joinToString(",")

    @TypeConverter
    fun toList(data: String): List<String> =
        if (data.isBlank()) emptyList() else data.split(",").map { it.trim() }
}

@Dao
interface WidgetConfigDao {
    @Query("SELECT * FROM widget_configurations ORDER BY widgetId ASC")
    fun observeAll(): Flow<List<WidgetConfiguration>>

    @Query("SELECT * FROM widget_configurations ORDER BY widgetId ASC")
    suspend fun getAll(): List<WidgetConfiguration>

    @Query("SELECT * FROM widget_configurations WHERE widgetId = :widgetId")
    suspend fun getById(widgetId: Int): WidgetConfiguration?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(config: WidgetConfiguration)

    @Query("DELETE FROM widget_configurations WHERE widgetId = :widgetId")
    suspend fun deleteById(widgetId: Int)
}

@Dao
interface DeviceDao {
    @Query("SELECT * FROM bluetooth_devices WHERE isHidden = 0 ORDER BY isPinned DESC, deviceType DESC, isConnected DESC, sortOrder ASC, name ASC")
    fun observeAll(): Flow<List<MyBluetoothDevice>>

    @Query("SELECT * FROM bluetooth_devices WHERE isHidden = 0 ORDER BY isPinned DESC, deviceType DESC, isConnected DESC, sortOrder ASC, name ASC")
    suspend fun getAll(): List<MyBluetoothDevice>

    @Query("SELECT * FROM bluetooth_devices")
    suspend fun getAllIncludingHidden(): List<MyBluetoothDevice>

    @Query("SELECT COUNT(*) FROM bluetooth_devices WHERE isHidden = 1")
    fun observeHiddenCount(): Flow<Int>

    @Query("UPDATE bluetooth_devices SET isHidden = 0 WHERE isHidden = 1")
    suspend fun unhideAll()

    @Query("SELECT * FROM bluetooth_devices WHERE address = :address")
    suspend fun getByAddress(address: String): MyBluetoothDevice?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(device: MyBluetoothDevice)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(devices: List<MyBluetoothDevice>)

    @Query("DELETE FROM bluetooth_devices WHERE address = :address")
    suspend fun deleteByAddress(address: String)
}

@Database(
    entities = [WidgetConfiguration::class, MyBluetoothDevice::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(StringListConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun widgetConfigDao(): WidgetConfigDao
    abstract fun deviceDao(): DeviceDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "battery_widget_db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }
    }
}
