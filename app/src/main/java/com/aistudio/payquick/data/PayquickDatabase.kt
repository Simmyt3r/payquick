package com.aistudio.payquick.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Index
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)],
)
data class UserEntity(
    @PrimaryKey val id: String,
    val name: String,
    val email: String,
    val passwordHash: String,
    val balanceKobo: Long = 0L,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "meter_profiles",
    indices = [Index(value = ["userId", "discoId", "meterNumber"], unique = true)],
)
data class MeterEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val nickname: String,
    val discoId: String,
    val meterNumber: String,
    val meterType: String,
    val remoteLoadingVerified: Boolean = false,
    val verifiedCustomerName: String? = null,
    val minimumPurchaseKobo: Long? = null,
    val verifiedAtMillis: Long? = null,
    val createdAtMillis: Long,
)

@Entity(
    tableName = "activity_records",
    indices = [Index(value = ["userId", "createdAtMillis"])],
)
data class ActivityEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: String,
    val title: String,
    val subtitle: String,
    val reference: String,
    val status: String,
    val amountKobo: Long,
    val isCredit: Boolean,
    val tokenValue: String? = null,
    val providerNote: String,
    val createdAtMillis: Long,
)

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<UserEntity?>

    @Query("UPDATE users SET balanceKobo = balanceKobo + :deltaKobo WHERE id = :userId AND balanceKobo + :deltaKobo >= 0")
    suspend fun applyBalanceDelta(userId: String, deltaKobo: Long): Int
}

@Dao
interface MeterDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(meter: MeterEntity)

    @Query("SELECT * FROM meter_profiles WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeForUser(userId: String): Flow<List<MeterEntity>>

    @Query("SELECT * FROM meter_profiles WHERE id = :meterId AND userId = :userId LIMIT 1")
    suspend fun findById(userId: String, meterId: String): MeterEntity?

    @Query(
        "UPDATE meter_profiles SET verifiedCustomerName = :customerName, " +
            "minimumPurchaseKobo = :minKobo, verifiedAtMillis = :verifiedAt " +
            "WHERE id = :meterId AND userId = :userId",
    )
    suspend fun markVerified(
        userId: String,
        meterId: String,
        customerName: String,
        minKobo: Long,
        verifiedAt: Long,
    )

    @Query("DELETE FROM meter_profiles WHERE id = :meterId AND userId = :userId")
    suspend fun delete(userId: String, meterId: String)
}

@Dao
interface ActivityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: ActivityEntity)

    @Query("SELECT * FROM activity_records WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeForUser(userId: String): Flow<List<ActivityEntity>>
}

@Database(
    entities = [UserEntity::class, MeterEntity::class, ActivityEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class PayquickDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun meterDao(): MeterDao
    abstract fun activityDao(): ActivityDao

    companion object {
        @Volatile
        private var instance: PayquickDatabase? = null

        fun getInstance(context: Context): PayquickDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    PayquickDatabase::class.java,
                    "payquick_preview.db",
                ).build().also { instance = it }
            }
    }
}
