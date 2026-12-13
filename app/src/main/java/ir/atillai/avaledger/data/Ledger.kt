package ir.atillai.avaledger.data

import android.content.Context
import androidx.room.*

@Entity(tableName = "ledger")
data class LedgerEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amountToman: String,          // BigInteger as text: exact money
    val intent: String,               // INCOME / EXPENSE
    val category: String,
    val note: String,
    val createdAt: Long,
)

@Dao
interface LedgerDao {
    @Query("SELECT * FROM ledger ORDER BY createdAt DESC")
    suspend fun all(): List<LedgerEntry>
    @Insert suspend fun insert(entry: LedgerEntry)
    @Query("DELETE FROM ledger WHERE id = :id") suspend fun delete(id: Long)
}

@Database(entities = [LedgerEntry::class], version = 1, exportSchema = false)
abstract class LedgerDatabase : RoomDatabase() {
    abstract fun dao(): LedgerDao
    companion object {
        @Volatile private var instance: LedgerDatabase? = null
        fun get(context: Context): LedgerDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context, LedgerDatabase::class.java, "avaledger.db")
                .build().also { instance = it }
        }
    }
}
