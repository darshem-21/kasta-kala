package com.kashtakala.app.data

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

// ─── Seed data ───────────────────────────────────────────────────────────────
val SEED_DESIGNS = listOf(
    FurnitureDesign("1",  "Royal Sofa Set",       "Sofa",    "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=500",  "7ft x 3.5ft",
        designStyle = "Curved armrests with hand-carved floral motifs and tufted cushion back", height = "3.5ft", breadth = "7ft", width = "3ft",
        makerName = "Rajesh Suthar", makerContact = "+91 94261 78345", price = 45000),
    FurnitureDesign("2",  "Teak King Bed",         "Bed",     "https://images.unsplash.com/photo-1505691938895-1758d7eaa511?w=500", "6ft x 6.5ft",
        designStyle = "Traditional corner flower carvings with curved headboard and jali panel footboard", height = "4ft", breadth = "6.5ft", width = "6ft",
        makerName = "Mohan Vishwakarma", makerContact = "+91 98765 12340", price = 68000),
    FurnitureDesign("3",  "Modern Cabinet",        "Cabinet", "https://images.unsplash.com/photo-1595428774223-ef52624120ec?w=500", "4ft x 6ft",
        designStyle = "Clean geometric lines with rounded corner edges and brass handle accents", height = "6ft", breadth = "4ft", width = "1.5ft",
        makerName = "Sunil Lohar", makerContact = "+91 87654 23190", price = 28000),
    FurnitureDesign("4",  "Dining Master",         "Table",   "https://images.unsplash.com/photo-1534073828943-f801091bb18c?w=500", "5ft x 3ft",
        designStyle = "Oval-edge tabletop with carved pillar legs and floral apron design", height = "2.5ft", breadth = "5ft", width = "3ft",
        makerName = "Kailash Jangid", makerContact = "+91 99287 65410", price = 35000),
    FurnitureDesign("5",  "Study Desk",            "Table",   "https://images.unsplash.com/photo-1518455027359-f3f816b1a23a?w=500", "4ft x 2.5ft",
        designStyle = "Minimalist curve-edge desktop with single drawer and tapered legs", height = "2.5ft", breadth = "4ft", width = "2ft",
        makerName = "Arun Carpenter Works", makerContact = "+91 93145 67823", price = 18000),
    FurnitureDesign("6",  "L-Shape Sectional",     "Sofa",    "https://images.unsplash.com/photo-1493663284031-b7e3aefcae8e?w=500", "9ft x 6ft",
        designStyle = "Curved corner joint with scalloped back panel and rose carving on armrests", height = "3ft", breadth = "9ft", width = "6ft",
        makerName = "Vikram Suthar", makerContact = "+91 94140 88765", price = 72000),
    FurnitureDesign("7",  "Queen Sleigh Bed",      "Bed",     "https://images.unsplash.com/photo-1540518614846-7eded433c457?w=500", "5ft x 6ft",
        designStyle = "Sleigh-curve headboard with lotus petal corner carvings and turned legs", height = "3.5ft", breadth = "6ft", width = "5ft",
        makerName = "Prahlad Furniture", makerContact = "+91 97828 34521", price = 55000),
    FurnitureDesign("8",  "Wardrobe 3-Door",       "Cabinet", "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=500", "6ft x 7ft",
        designStyle = "Arch-top panel doors with sunflower corner carvings and mirror inlay", height = "7ft", breadth = "6ft", width = "2ft",
        makerName = "Bhagwan Das & Sons", makerContact = "+91 94142 56789", price = 52000),
    FurnitureDesign("9",  "Coffee Table Set",      "Table",   "https://images.unsplash.com/photo-1611967164521-abae8fba4668?w=500", "3.5ft x 2ft",
        designStyle = "Round-edge glass top with hand-turned wooden legs and grape vine carving", height = "1.5ft", breadth = "3.5ft", width = "2ft",
        makerName = "Govind Meena", makerContact = "+91 85278 90123", price = 12000),
    FurnitureDesign("10", "Bookcase Wall Unit",    "Cabinet", "https://images.unsplash.com/photo-1594620302200-9a762244a156?w=500", "8ft x 7ft",
        designStyle = "Crown molding top with ogee shelf edges and diamond lattice back panels", height = "7ft", breadth = "8ft", width = "1ft",
        makerName = "Shankar Wood Crafts", makerContact = "+91 99100 45678", price = 62000),
    FurnitureDesign("11", "Teak 2-Seater Sofa",   "Sofa",    "https://images.unsplash.com/photo-1506439773649-6e0eb8cfb237?w=500", "5ft x 3ft",
        designStyle = "Curved cane back with peacock feather carved armrest ends", height = "3ft", breadth = "5ft", width = "2.5ft",
        makerName = "Ramesh Kashyap", makerContact = "+91 98290 11234", price = 32000),
    FurnitureDesign("12", "Bunk Bed",              "Bed",     "https://images.unsplash.com/photo-1505693416388-ac5ce068fe85?w=500", "3.5ft x 6.5ft",
        designStyle = "Rounded safety rail corners with star-motif ladder panels", height = "5.5ft", breadth = "6.5ft", width = "3.5ft",
        makerName = "New Jaipur Furniture", makerContact = "+91 94602 33445", price = 38000),
    FurnitureDesign("13", "TV Entertainment Unit", "Cabinet", "https://images.unsplash.com/photo-1558618666-fcd25c85cd64?w=500", "6ft x 2ft",
        designStyle = "Floating shelf design with wave-cut front panels and LED groove edges", height = "2ft", breadth = "6ft", width = "1.5ft",
        makerName = "Modern Wood Studio", makerContact = "+91 88901 22334", price = 22000),
    FurnitureDesign("14", "Folding Dining Table",  "Table",   "https://images.unsplash.com/photo-1549497538-303791108f95?w=500", "4ft x 3ft",
        designStyle = "Butterfly-leaf mechanism with bullnose edge and simple turned legs", height = "2.5ft", breadth = "4ft", width = "3ft",
        makerName = "Kailash Jangid", makerContact = "+91 99287 65410", price = 25000),
    FurnitureDesign("15", "Rocking Chair",         "Chair",   "https://images.unsplash.com/photo-1598300042247-d088f8ab3a91?w=500", "2.5ft x 3ft",
        designStyle = "Steam-bent curved rockers with spindle back and hand-carved flower top-rail", height = "3.5ft", breadth = "2ft", width = "2.5ft",
        makerName = "Harish Lohar", makerContact = "+91 94141 77890", price = 16000),
    FurnitureDesign("16", "Office Chair",          "Chair",   "https://images.unsplash.com/photo-1589384267710-7a170981ca78?w=500", "2ft x 2ft",
        designStyle = "Ergonomic curved back with padded cushion and chrome swivel base", height = "3.5ft", breadth = "2ft", width = "2ft",
        makerName = "Comfort Seating Co.", makerContact = "+91 93520 44556", price = 14000),
    FurnitureDesign("17", "Shoe Rack",             "Cabinet", "https://images.unsplash.com/photo-1558618047-3c8c76ca7d13?w=500", "3ft x 4ft",
        designStyle = "Slanted shelves with scalloped front edge and carved side panel vines", height = "4ft", breadth = "3ft", width = "1ft",
        makerName = "Sunil Lohar", makerContact = "+91 87654 23190", price = 8500),
    FurnitureDesign("18", "Bench with Storage",    "Chair",   "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=500", "4ft x 1.5ft",
        designStyle = "Lift-top seat with dovetail joints and rope-twist edge moulding", height = "1.5ft", breadth = "4ft", width = "1.5ft",
        makerName = "Mahendra Kumhar", makerContact = "+91 97993 45678", price = 11000),
    FurnitureDesign("19", "Bedside Table Pair",    "Table",   "https://images.unsplash.com/photo-1555041469-a586c61ea9bc?w=500", "1.5ft x 1.5ft",
        designStyle = "Round-corner tops with single drawer featuring brass leaf-pull handle", height = "2ft", breadth = "1.5ft", width = "1.5ft",
        makerName = "Prahlad Furniture", makerContact = "+91 97828 34521", price = 9000),
    FurnitureDesign("20", "Pooja Mandir Cabinet",  "Cabinet", "https://images.unsplash.com/photo-1566977776052-6e61e35bf9be?w=500", "2ft x 4ft",
        designStyle = "Temple-arch dome top with intricate jali doors and lotus pillar carvings", height = "4ft", breadth = "2ft", width = "1.5ft",
        makerName = "Shri Ganesh Woodworks", makerContact = "+91 94143 88990", price = 35000),
    FurnitureDesign("21", "Corner Sofa",           "Sofa",    "https://images.unsplash.com/photo-1484101403633-562f891dc89a?w=500", "8ft x 8ft",
        designStyle = "Curved wrap-around design with button-tufted back and rolled armrests", height = "3ft", breadth = "8ft", width = "8ft",
        makerName = "Rajesh Suthar", makerContact = "+91 94261 78345", price = 85000),
    FurnitureDesign("22", "Platform Bed",          "Bed",     "https://images.unsplash.com/photo-1522771739844-6a9f6d5f14af?w=500", "6ft x 6ft",
        designStyle = "Low-profile floating frame with under-glow recess and clean waterfall edges", height = "1.5ft", breadth = "6ft", width = "6ft",
        makerName = "Modern Wood Studio", makerContact = "+91 88901 22334", price = 48000),
    FurnitureDesign("23", "Bar Stool Set",         "Chair",   "https://images.unsplash.com/photo-1503602642458-232111445657?w=500", "1.5ft x 3ft",
        designStyle = "Round swivel seat with curved bentwood back and metal footrest ring", height = "3ft", breadth = "1.5ft", width = "1.5ft",
        makerName = "Comfort Seating Co.", makerContact = "+91 93520 44556", price = 7500),
    FurnitureDesign("24", "Writing Bureau",        "Table",   "https://images.unsplash.com/photo-1593642632559-0c6d3fc62b89?w=500", "3ft x 2ft",
        designStyle = "Roll-top closure with pigeon-hole compartments and serpentine front curve", height = "3.5ft", breadth = "3ft", width = "2ft",
        makerName = "Bhagwan Das & Sons", makerContact = "+91 94142 56789", price = 42000),
)

val SEED_CARPENTERS = listOf(
    CarpenterProfile(
        businessName = "Rajesh Suthar Works",
        ownerName = "Rajesh Suthar",
        phone = "+919426178345",
        whatsappNumber = "+919426178345",
        city = "Jaipur",
        area = "Mansarovar",
        address = "Mansarovar, Jaipur",
        skills = "Sofa, bed, wardrobe, carving",
        upiId = "rajeshsuthar@upi",
        startingPrice = 12000
    ),
    CarpenterProfile(
        businessName = "Modern Wood Studio",
        ownerName = "Arun Carpenter",
        phone = "+918890122334",
        whatsappNumber = "+918890122334",
        city = "Jaipur",
        area = "Vaishali Nagar",
        address = "Vaishali Nagar, Jaipur",
        skills = "Modular cabinets, TV units, polish",
        upiId = "modernwood@upi",
        startingPrice = 8500
    ),
    CarpenterProfile(
        businessName = "Shri Ganesh Woodworks",
        ownerName = "Mahendra Sharma",
        phone = "+919414388990",
        whatsappNumber = "+919414388990",
        city = "Jodhpur",
        area = "Sardarpura",
        address = "Sardarpura, Jodhpur",
        skills = "Pooja mandir, doors, traditional carving",
        upiId = "ganeshwood@upi",
        startingPrice = 15000
    )
)


// ─── Auth state ──────────────────────────────────────────────────────────────
sealed class AuthState {
    object LoggedOut : AuthState()
    data class LoggedIn(val user: User) : AuthState()
}

data class AuthResult(val success: Boolean, val message: String)

sealed class DesignUploadState {
    object Idle : DesignUploadState()
    object Uploading : DesignUploadState()
    object Success : DesignUploadState()
    data class Error(val message: String) : DesignUploadState()
}

// ─── ViewModel ───────────────────────────────────────────────────────────────
class KashtaKalaViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Create users table
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS `users` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `username` TEXT NOT NULL,
                    `password` TEXT NOT NULL,
                    `fullName` TEXT NOT NULL,
                    `phone` TEXT NOT NULL DEFAULT '',
                    `createdAt` INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent())
            database.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_users_username` ON `users` (`username`)")

            // Add userId column to quotes
            database.execSQL("ALTER TABLE quotes ADD COLUMN userId INTEGER NOT NULL DEFAULT 0")

            // Add userId column to portfolio
            database.execSQL("ALTER TABLE portfolio ADD COLUMN userId INTEGER NOT NULL DEFAULT 0")
        }
    }

    private val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // Add new detail columns to designs table
            database.execSQL("ALTER TABLE designs ADD COLUMN designStyle TEXT NOT NULL DEFAULT 'Classic straight-line design'")
            database.execSQL("ALTER TABLE designs ADD COLUMN height TEXT NOT NULL DEFAULT '3ft'")
            database.execSQL("ALTER TABLE designs ADD COLUMN breadth TEXT NOT NULL DEFAULT '2ft'")
            database.execSQL("ALTER TABLE designs ADD COLUMN width TEXT NOT NULL DEFAULT '2ft'")
            database.execSQL("ALTER TABLE designs ADD COLUMN makerName TEXT NOT NULL DEFAULT 'Kashta Kala Workshop'")
            database.execSQL("ALTER TABLE designs ADD COLUMN makerContact TEXT NOT NULL DEFAULT '+91 98765 43210'")
            database.execSQL("ALTER TABLE designs ADD COLUMN price INTEGER NOT NULL DEFAULT 15000")
            // Clear old seed data so it gets re-seeded with rich details
            database.execSQL("DELETE FROM designs")
        }
    }

    private val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("""
                CREATE TABLE IF NOT EXISTS `carpenters` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `userId` INTEGER NOT NULL DEFAULT 0,
                    `businessName` TEXT NOT NULL,
                    `ownerName` TEXT NOT NULL,
                    `phone` TEXT NOT NULL,
                    `whatsappNumber` TEXT NOT NULL,
                    `city` TEXT NOT NULL,
                    `area` TEXT NOT NULL,
                    `address` TEXT NOT NULL,
                    `skills` TEXT NOT NULL,
                    `upiId` TEXT NOT NULL DEFAULT '',
                    `startingPrice` INTEGER NOT NULL DEFAULT 0,
                    `isCurrentUser` INTEGER NOT NULL DEFAULT 0,
                    `createdAt` INTEGER NOT NULL DEFAULT 0
                )
            """.trimIndent())
        }
    }

    private val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(database: SupportSQLiteDatabase) {
            database.execSQL("ALTER TABLE carpenters ADD COLUMN remoteId TEXT NOT NULL DEFAULT ''")
        }
    }

    private val db = Room.databaseBuilder(
        application,
        KashtaKalaDatabase::class.java, "kashtakala-db"
    )
        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
        .fallbackToDestructiveMigration()
        .build()

    val dao = db.dao()

    // ── Auth state ───────────────────────────────────────────────────────
    private val _authState = MutableStateFlow<AuthState>(AuthState.LoggedOut)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    val currentUser: User? get() = (_authState.value as? AuthState.LoggedIn)?.user
    val currentUserId: Int get() = currentUser?.id ?: 0

    // ── Data flows (scoped to current user) ──────────────────────────────
    val quotes: StateFlow<List<Quote>> = _authState.flatMapLatest { state ->
        when (state) {
            is AuthState.LoggedIn -> dao.getQuotesForUser(state.user.id)
            is AuthState.LoggedOut -> flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val designs: StateFlow<List<FurnitureDesign>> = dao.getAllDesigns()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val portfolio: StateFlow<List<PortfolioItem>> = _authState.flatMapLatest { state ->
        when (state) {
            is AuthState.LoggedIn -> dao.getPortfolioForUser(state.user.id)
            is AuthState.LoggedOut -> flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val carpenters: StateFlow<List<CarpenterProfile>> = dao.getCarpenters()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Design upload state for UI feedback ────────────────────────────
    private val _designUploadState = MutableStateFlow<DesignUploadState>(DesignUploadState.Idle)
    val designUploadState: StateFlow<DesignUploadState> = _designUploadState.asStateFlow()

    fun resetDesignUploadState() { _designUploadState.value = DesignUploadState.Idle }

    init {
        viewModelScope.launch {
            // Seed local DB on first launch
            if (dao.getDesignCount() == 0) {
                dao.insertDesigns(SEED_DESIGNS)
            }
            if (dao.getCarpenterCount() == 0) {
                SEED_CARPENTERS.forEach { dao.insertCarpenter(it) }
            }
            auth.currentUser?.let { firebaseUser ->
                val email = firebaseUser.email.orEmpty()
                val localUser = getOrCreateLocalUser(
                    email = email,
                    fullName = firebaseUser.displayName ?: email.substringBefore("@"),
                    phone = ""
                )
                _authState.value = AuthState.LoggedIn(localUser)
            }
            // Upload seed designs to Firestore if not done yet
            uploadSeedDesignsToFirestore()
            // Start real-time listeners
            listenForRemoteDesigns()
            listenForRemoteCarpenters()
        }
    }

    // ── Auth functions ───────────────────────────────────────────────────
    private suspend fun getOrCreateLocalUser(email: String, fullName: String, phone: String): User {
        val normalizedEmail = email.trim().lowercase()
        dao.getUserByUsername(normalizedEmail)?.let { return it }

        val id = dao.insertUser(
            User(
                username = normalizedEmail,
                password = "firebase-auth",
                fullName = fullName.trim().ifBlank { normalizedEmail.substringBefore("@") },
                phone = phone.trim()
            )
        )
        return dao.getUserById(id.toInt())!!
    }

    private suspend fun <T> awaitTask(
        start: () -> com.google.android.gms.tasks.Task<T>
    ): Result<T> = suspendCoroutine { continuation ->
        start().addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(Result.success(task.result))
            } else {
                continuation.resume(Result.failure(task.exception ?: RuntimeException("Firebase request failed")))
            }
        }
    }

    suspend fun register(email: String, password: String, fullName: String, phone: String): AuthResult {
        if (email.isBlank() || password.isBlank() || fullName.isBlank()) {
            return AuthResult(false, "Please fill all required fields")
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return AuthResult(false, "Please enter a valid email address")
        }
        if (password.length < 6) {
            return AuthResult(false, "Password must be at least 6 characters")
        }

        return try {
            val normalizedEmail = email.trim().lowercase()
            val authResult = awaitTask { auth.createUserWithEmailAndPassword(normalizedEmail, password) }
                .getOrThrow()
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(fullName.trim())
                .build()
            authResult.user?.let { firebaseUser ->
                awaitTask<Void> { firebaseUser.updateProfile(profileUpdates) }.getOrThrow()
            }
            val savedUser = getOrCreateLocalUser(normalizedEmail, fullName, phone)
            _authState.value = AuthState.LoggedIn(savedUser)
            AuthResult(true, "Account created successfully!")
        } catch (e: Exception) {
            AuthResult(false, "Registration failed: ${e.message}")
        }
    }

    suspend fun login(email: String, password: String): AuthResult {
        if (email.isBlank() || password.isBlank()) {
            return AuthResult(false, "Please enter email and password")
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            return AuthResult(false, "Please enter a valid email address")
        }

        return try {
            val normalizedEmail = email.trim().lowercase()
            val authResult = awaitTask { auth.signInWithEmailAndPassword(normalizedEmail, password) }
                .getOrThrow()
            val firebaseUser = authResult.user
            val savedUser = getOrCreateLocalUser(
                email = normalizedEmail,
                fullName = firebaseUser?.displayName ?: normalizedEmail.substringBefore("@"),
                phone = ""
            )
            _authState.value = AuthState.LoggedIn(savedUser)
            AuthResult(true, "Welcome back, ${savedUser.fullName}!")
        } catch (e: Exception) {
            AuthResult(false, "Login failed: ${e.message}")
        }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.LoggedOut
    }

    // ── Quote functions ──────────────────────────────────────────────────
    fun saveQuote(quote: Quote) {
        viewModelScope.launch {
            dao.insertQuote(quote.copy(userId = currentUserId))
        }
    }

    fun deleteQuote(quote: Quote) {
        viewModelScope.launch {
            dao.deleteQuote(quote)
        }
    }

    // ── Design functions ─────────────────────────────────────────────────
    fun toggleFavourite(design: FurnitureDesign) {
        viewModelScope.launch {
            dao.updateDesign(design.copy(isFavourite = !design.isFavourite))
        }
    }

    /**
     * Add a new design — saves locally FIRST (always works), then tries Firebase as best-effort.
     */
    fun addDesign(
        name: String,
        category: String,
        imageUri: String,
        height: String,
        breadth: String,
        width: String,
        designStyle: String,
        makerName: String,
        makerContact: String,
        price: Int
    ) {
        viewModelScope.launch {
            _designUploadState.value = DesignUploadState.Uploading
            try {
                val suggestedDims = "${breadth} x ${height}"
                val designId = "user_${System.currentTimeMillis()}"
                var finalImageUrl = imageUri

                // 1) Save locally FIRST so it always appears in the catalog
                dao.insertDesign(
                    FurnitureDesign(
                        id = designId,
                        name = name,
                        category = category,
                        imageUrl = finalImageUrl,
                        suggestedDimensions = suggestedDims,
                        designStyle = designStyle,
                        height = height,
                        breadth = breadth,
                        width = width,
                        makerName = makerName,
                        makerContact = makerContact,
                        price = price
                    )
                )

                // 2) Try uploading image to Firebase Storage (best-effort)
                val firebaseUser = auth.currentUser
                val sourceUri = Uri.parse(imageUri)
                try {
                    if (sourceUri.scheme != "http" && sourceUri.scheme != "https" && firebaseUser != null) {
                        val imageRef = storage.reference
                            .child("designs/${firebaseUser.uid}/${System.currentTimeMillis()}.jpg")
                        val metadata = StorageMetadata.Builder()
                            .setContentType("image/jpeg")
                            .build()
                        imageRef.putFile(sourceUri, metadata).await()
                        finalImageUrl = imageRef.downloadUrl.await().toString()
                        // Update local record with cloud URL
                        dao.insertDesign(
                            FurnitureDesign(
                                id = designId, name = name, category = category,
                                imageUrl = finalImageUrl, suggestedDimensions = suggestedDims,
                                designStyle = designStyle, height = height, breadth = breadth,
                                width = width, makerName = makerName, makerContact = makerContact,
                                price = price
                            )
                        )
                    }
                } catch (_: Exception) {
                    // Storage permission denied — local image path still works
                }

                // 3) Try saving to Firestore (best-effort)
                try {
                    val data = mapOf(
                        "id" to designId, "name" to name, "category" to category,
                        "imageUrl" to finalImageUrl, "suggestedDimensions" to suggestedDims,
                        "designStyle" to designStyle, "height" to height, "breadth" to breadth,
                        "width" to width, "makerName" to makerName, "makerContact" to makerContact,
                        "price" to price, "addedBy" to (firebaseUser?.uid ?: "local"),
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection("designs").document(designId).set(data).await()
                } catch (_: Exception) {
                    // Firestore permission denied — design is still saved locally
                }

                _designUploadState.value = DesignUploadState.Success
            } catch (e: Exception) {
                _designUploadState.value = DesignUploadState.Error(e.message ?: "Save failed")
            }
        }
    }

    fun deleteDesign(design: FurnitureDesign) {
        viewModelScope.launch {
            dao.deleteDesign(design)
            // Also delete from Firestore (best-effort)
            try {
                firestore.collection("designs").document(design.id).delete().await()
            } catch (_: Exception) { /* ignore if not in Firestore */ }
        }
    }

    /** Upload seed designs to Firestore if they haven't been uploaded yet. */
    private suspend fun uploadSeedDesignsToFirestore() {
        try {
            val snapshot = firestore.collection("designs").limit(1).get().await()
            if (snapshot.isEmpty) {
                // Firestore is empty — upload all seeds
                SEED_DESIGNS.forEach { design ->
                    val data = mapOf(
                        "id" to design.id,
                        "name" to design.name,
                        "category" to design.category,
                        "imageUrl" to design.imageUrl,
                        "suggestedDimensions" to design.suggestedDimensions,
                        "designStyle" to design.designStyle,
                        "height" to design.height,
                        "breadth" to design.breadth,
                        "width" to design.width,
                        "makerName" to design.makerName,
                        "makerContact" to design.makerContact,
                        "price" to design.price,
                        "addedBy" to "seed",
                        "createdAt" to System.currentTimeMillis()
                    )
                    firestore.collection("designs").document(design.id).set(data).await()
                }
            }
        } catch (_: Exception) {
            // Offline or Firestore not available — seed data already in Room, that's fine
        }
    }

    /** Listen for real-time design updates from Firestore and sync to local Room DB. */
    private fun listenForRemoteDesigns() {
        firestore.collection("designs").addSnapshotListener { snapshot, error ->
            if (error != null || snapshot == null) return@addSnapshotListener
            viewModelScope.launch {
                snapshot.documents.forEach { document ->
                    val data = document.data ?: return@forEach
                    val remoteId = data["id"] as? String ?: document.id
                    val design = FurnitureDesign(
                        id = remoteId,
                        name = data["name"] as? String ?: "",
                        category = data["category"] as? String ?: "Sofa",
                        imageUrl = data["imageUrl"] as? String ?: "",
                        suggestedDimensions = data["suggestedDimensions"] as? String ?: "",
                        designStyle = data["designStyle"] as? String ?: "Classic design",
                        height = data["height"] as? String ?: "3ft",
                        breadth = data["breadth"] as? String ?: "2ft",
                        width = data["width"] as? String ?: "2ft",
                        makerName = data["makerName"] as? String ?: "Unknown",
                        makerContact = data["makerContact"] as? String ?: "",
                        price = (data["price"] as? Number)?.toInt() ?: 15000
                    )
                    // Upsert — insertDesign uses REPLACE strategy
                    dao.insertDesign(design)
                }
            }
        }
    }

    // ── Portfolio functions ──────────────────────────────────────────────
    fun addPortfolioItem(path: String, title: String, description: String = "") {
        viewModelScope.launch {
            val localItem = PortfolioItem(
                userId = currentUserId,
                imagePath = path,
                title = title,
                description = description
            )
            val localId = dao.insertPortfolioItem(localItem).toInt()
            // Try cloud upload as best-effort — portfolio is saved locally regardless
            try {
                uploadPortfolioImageIfNeeded(
                    item = localItem.copy(id = localId),
                    originalPath = path
                )
            } catch (_: Exception) {
                // Firebase permission denied — portfolio saved locally with local path
            }
        }
    }

    private fun uploadPortfolioImageIfNeeded(item: PortfolioItem, originalPath: String) {
        val firebaseUser = auth.currentUser ?: return
        val sourceUri = Uri.parse(originalPath)
        if (sourceUri.scheme == "http" || sourceUri.scheme == "https") return

        val imageRef = storage.reference
            .child("users/${firebaseUser.uid}/portfolio/${System.currentTimeMillis()}.jpg")
        val imageMetadata = StorageMetadata.Builder()
            .setContentType("image/jpeg")
            .build()

        imageRef.putFile(sourceUri, imageMetadata)
            .continueWithTask { task ->
                if (!task.isSuccessful) {
                    throw task.exception ?: RuntimeException("Portfolio upload failed")
                }
                imageRef.downloadUrl
            }
            .addOnSuccessListener { downloadUri ->
                viewModelScope.launch {
                    dao.updatePortfolioItem(item.copy(imagePath = downloadUri.toString()))
                }
            }
            .addOnFailureListener {
                // Permission denied or upload failed — item stays with local path, that's fine
            }
    }

    fun deletePortfolioItem(item: PortfolioItem) {
        viewModelScope.launch {
            dao.deletePortfolioItem(item)
        }
    }

    fun addCarpenterProfile(profile: CarpenterProfile) {
        viewModelScope.launch {
            val localId = dao.insertCarpenter(
                profile.copy(
                    userId = currentUserId,
                    isCurrentUser = true
                )
            ).toInt()
            syncCarpenterProfile(profile.copy(id = localId, userId = currentUserId, isCurrentUser = true))
        }
    }

    fun deleteCarpenterProfile(profile: CarpenterProfile) {
        viewModelScope.launch {
            dao.deleteCarpenter(profile)
            if (profile.remoteId.isNotBlank()) {
                firestore.collection("carpenters").document(profile.remoteId).delete()
            }
        }
    }

    private fun syncCarpenterProfile(profile: CarpenterProfile) {
        val uid = auth.currentUser?.uid ?: return
        val data = mapOf(
            "userId" to uid,
            "businessName" to profile.businessName,
            "ownerName" to profile.ownerName,
            "phone" to profile.phone,
            "whatsappNumber" to profile.whatsappNumber,
            "city" to profile.city,
            "area" to profile.area,
            "address" to profile.address,
            "skills" to profile.skills,
            "upiId" to profile.upiId,
            "startingPrice" to profile.startingPrice,
            "createdAt" to profile.createdAt
        )

        firestore.collection("carpenters")
            .add(data)
            .addOnSuccessListener { document ->
                viewModelScope.launch {
                    dao.updateCarpenter(profile.copy(remoteId = document.id))
                }
            }
    }

    private fun listenForRemoteCarpenters() {
        firestore.collection("carpenters").addSnapshotListener { snapshot, _ ->
            val documents = snapshot?.documents ?: return@addSnapshotListener
            viewModelScope.launch {
                documents.forEach { document ->
                    if (dao.getCarpenterByRemoteId(document.id) == null) {
                        val data = document.data.orEmpty()
                        dao.insertCarpenter(
                            CarpenterProfile(
                                remoteId = document.id,
                                userId = 0,
                                businessName = data["businessName"] as? String ?: "",
                                ownerName = data["ownerName"] as? String ?: "",
                                phone = data["phone"] as? String ?: "",
                                whatsappNumber = data["whatsappNumber"] as? String ?: "",
                                city = data["city"] as? String ?: "",
                                area = data["area"] as? String ?: "",
                                address = data["address"] as? String ?: "",
                                skills = data["skills"] as? String ?: "",
                                upiId = data["upiId"] as? String ?: "",
                                startingPrice = (data["startingPrice"] as? Number)?.toInt() ?: 0,
                                isCurrentUser = data["userId"] == auth.currentUser?.uid,
                                createdAt = (data["createdAt"] as? Number)?.toLong() ?: System.currentTimeMillis()
                            )
                        )
                    }
                }
            }
        }
    }
}
