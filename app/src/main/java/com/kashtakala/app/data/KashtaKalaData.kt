package com.kashtakala.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// ─── User entity (local auth) ────────────────────────────────────────────────
@Entity(tableName = "users", indices = [Index(value = ["username"], unique = true)])
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val username: String,
    val password: String,   // hashed with SHA-256
    val fullName: String,
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// ─── Quote entity (linked to user) ──────────────────────────────────────────
@Entity(tableName = "quotes")
data class Quote(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 0,
    val customerName: String,
    val materialCost: Double,
    val laborCost: Double,
    val totalCost: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val woodType: String,
    val dimensions: String
)

// ─── Furniture design entity ─────────────────────────────────────────────────
@Entity(tableName = "designs")
data class FurnitureDesign(
    @PrimaryKey val id: String,
    val name: String,
    val category: String,
    val imageUrl: String,
    val suggestedDimensions: String,
    val isFavourite: Boolean = false,
    val designStyle: String = "Classic straight-line design",
    val height: String = "3ft",
    val breadth: String = "2ft",
    val width: String = "2ft",
    val makerName: String = "Kashta Kala Workshop",
    val makerContact: String = "+91 98765 43210",
    val price: Int = 15000
)

// ─── Portfolio item entity ──────────────────────────────────────────────────
@Entity(tableName = "portfolio")
data class PortfolioItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int = 0,
    val imagePath: String,
    val title: String,
    val description: String?,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "carpenters")
data class CarpenterProfile(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val remoteId: String = "",
    val userId: Int = 0,
    val businessName: String,
    val ownerName: String,
    val phone: String,
    val whatsappNumber: String,
    val city: String,
    val area: String,
    val address: String,
    val skills: String,
    val upiId: String = "",
    val startingPrice: Int = 0,
    val isCurrentUser: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

// ─── DAO ─────────────────────────────────────────────────────────────────────
@Dao
interface KashtaKalaDao {

    // --- Auth ---
    @Insert
    suspend fun insertUser(user: User): Long

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun getUserById(userId: Int): User?

    @Query("UPDATE users SET fullName = :fullName, phone = :phone WHERE id = :userId")
    suspend fun updateUserProfile(userId: Int, fullName: String, phone: String)

    // --- Quotes (per user) ---
    @Query("SELECT * FROM quotes WHERE userId = :userId ORDER BY timestamp DESC")
    fun getQuotesForUser(userId: Int): Flow<List<Quote>>

    @Query("SELECT * FROM quotes ORDER BY timestamp DESC")
    fun getAllQuotes(): Flow<List<Quote>>

    @Insert
    suspend fun insertQuote(quote: Quote)

    @Delete
    suspend fun deleteQuote(quote: Quote)

    // --- Designs ---
    @Query("SELECT * FROM designs ORDER BY name ASC")
    fun getAllDesigns(): Flow<List<FurnitureDesign>>

    @Query("SELECT COUNT(*) FROM designs")
    suspend fun getDesignCount(): Int

    @Query("SELECT * FROM designs WHERE id = :designId LIMIT 1")
    suspend fun getDesignById(designId: String): FurnitureDesign?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDesign(design: FurnitureDesign): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDesigns(designs: List<FurnitureDesign>)

    @Update
    suspend fun updateDesign(design: FurnitureDesign)

    @Delete
    suspend fun deleteDesign(design: FurnitureDesign)

    // --- Portfolio (per user) ---
    @Query("SELECT * FROM portfolio WHERE userId = :userId ORDER BY timestamp DESC")
    fun getPortfolioForUser(userId: Int): Flow<List<PortfolioItem>>

    @Query("SELECT * FROM portfolio ORDER BY timestamp DESC")
    fun getPortfolio(): Flow<List<PortfolioItem>>

    @Insert
    suspend fun insertPortfolioItem(item: PortfolioItem): Long

    @Update
    suspend fun updatePortfolioItem(item: PortfolioItem)

    @Delete
    suspend fun deletePortfolioItem(item: PortfolioItem)

    // --- Carpenters ---
    @Query("SELECT * FROM carpenters ORDER BY isCurrentUser DESC, businessName ASC")
    fun getCarpenters(): Flow<List<CarpenterProfile>>

    @Query("SELECT COUNT(*) FROM carpenters")
    suspend fun getCarpenterCount(): Int

    @Query("SELECT * FROM carpenters WHERE remoteId = :remoteId LIMIT 1")
    suspend fun getCarpenterByRemoteId(remoteId: String): CarpenterProfile?

    @Insert
    suspend fun insertCarpenter(profile: CarpenterProfile): Long

    @Update
    suspend fun updateCarpenter(profile: CarpenterProfile)

    @Delete
    suspend fun deleteCarpenter(profile: CarpenterProfile)
}

// ─── Database ────────────────────────────────────────────────────────────────
@Database(
    entities = [User::class, Quote::class, FurnitureDesign::class, PortfolioItem::class, CarpenterProfile::class],
    version = 5,
    exportSchema = false
)
abstract class KashtaKalaDatabase : RoomDatabase() {
    abstract fun dao(): KashtaKalaDao
}
