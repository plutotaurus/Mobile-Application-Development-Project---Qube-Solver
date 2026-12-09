package metropolia.myapplication.data.local

import metropolia.myapplication.algorithms.AlgorithmStatus

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

internal data class ProfileStats(
    val solvingMethod: String?,
    val cubeBrand: String?,
    val bestTime: Long?,
    val algorithmCount: Int,
    val learning: Int,
    val learned: Int,
    val races: Int,
    val wins: Int,
    val friends: Int,
)

@Dao
internal abstract class UserDao {
    @Query("SELECT EXISTS(SELECT 1 FROM trigger_preferences WHERE profile = :profile AND enabled = 1)")
    abstract fun observeTriggers(profile: String): Flow<Boolean>

    @Upsert
    abstract suspend fun saveTriggers(preference: TriggerPreference)

    @Transaction
    open suspend fun saveProfileAndTriggers(id: String, method: String?, brand: String?, email: String?, preference: TriggerPreference) {
        check(updateProfile(id, method, brand, email) == 1)
        saveTriggers(preference)
    }


    @Query("""
        SELECT u.solvingMethod, u.cubeBrand,
            (SELECT MIN(timeMs) FROM solve_times
             WHERE userId IS u.userId AND cubeType = '3x3' AND timeMs >= 0) AS bestTime,
            (SELECT COUNT(*) FROM algorithms) AS algorithmCount,
            (SELECT COUNT(*) FROM algorithm_progress WHERE profile = :profile AND status = 'Learning') AS learning,
            (SELECT COUNT(*) FROM algorithm_progress WHERE profile = :profile AND status = 'Learned') AS learned,
            (SELECT COUNT(*) FROM race_participants WHERE userId = u.userId AND position IS NOT NULL) AS races,
            (SELECT COUNT(*) FROM race_participants WHERE userId = u.userId AND position = 1) AS wins,
            (SELECT COUNT(*) FROM (
                SELECT receiverUserId FROM friendships WHERE requesterUserId = u.userId AND LOWER(status) = 'accepted'
                UNION
                SELECT requesterUserId FROM friendships WHERE receiverUserId = u.userId AND LOWER(status) = 'accepted'
            )) AS friends
        FROM (SELECT 1) LEFT JOIN users u ON u.username = :username
        WHERE :username IS NULL OR u.userId IS NOT NULL
    """)
    abstract fun observeProfileStats(username: String?, profile: String): Flow<ProfileStats?>

    @Query("""
        UPDATE users SET solvingMethod = :method, cubeBrand = :brand, email = :email
        WHERE userId = :userId
    """)
    abstract suspend fun updateProfile(userId: String, method: String?, brand: String?, email: String?): Int

    @Upsert
    abstract suspend fun save(user: UserEntity)

    @Query("SELECT * FROM users WHERE userId = :userId")
    abstract fun observe(userId: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insertAll(users: List<UserEntity>)

    @Query("SELECT * FROM users ORDER BY username ASC")
    abstract suspend fun getAll(): List<UserEntity>

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    abstract suspend fun findByUsername(username: String): UserEntity?

    @Transaction
    open suspend fun seedUser(user: UserEntity) {
        if (findByUsername(user.username) == null) {
            save(user)
        }
    }

    @Transaction
    open suspend fun changePassword(user: String, password: String, newPassword: String): Boolean {
        val userEntity = findByUsername(user)
        if (userEntity != null && PasswordHasher.verifyPassword(password, userEntity.passwordHash)) {
            save(userEntity.copy(passwordHash = PasswordHasher.hashPassword(newPassword)))
            return true
        }
        return false
    }
}

@Dao
internal abstract class AlgorithmDao {
    @Upsert
    abstract suspend fun save(algorithm: AlgorithmEntity)

    @Query("SELECT * FROM algorithms WHERE userId = :userId ORDER BY type, algorithmId")
    abstract fun observeForUser(userId: String): Flow<List<AlgorithmEntity>>

    @Query("""
        SELECT algorithms.*, algorithm_favourites.algorithmText AS favouriteText,
               COALESCE(algorithm_progress.status, 'Unlearned') AS status
        FROM algorithms
        LEFT JOIN algorithm_favourites USING (algorithmId)
        LEFT JOIN algorithm_progress ON algorithm_progress.algorithmId = algorithms.algorithmId
            AND algorithm_progress.profile = :profile
        ORDER BY algorithms.type,
                 CASE WHEN algorithms.type = 'OLL' THEN CAST(algorithms.algorithmId AS INTEGER) END,
                 algorithms.algorithmId
    """)
    abstract fun observeAll(profile: String = ""): Flow<List<AlgorithmWithFavourite>>

    @Query("SELECT status FROM algorithm_progress WHERE profile = :profile AND algorithmId = :id")
    protected abstract suspend fun readStatus(profile: String, id: String): AlgorithmStatus?

    @Upsert
    protected abstract suspend fun saveProgress(progress: AlgorithmProgressEntity)

    @Transaction
    open suspend fun cycleStatus(profile: String, id: String) {
        val current = readStatus(profile, id) ?: AlgorithmStatus.Unlearned
        saveProgress(AlgorithmProgressEntity(profile, id, current.next()))
    }

    @Query("""
        INSERT OR IGNORE INTO algorithm_progress (profile, algorithmId, status)
        SELECT :profile, algorithmId, :status FROM algorithms WHERE algorithmId = :id
    """)
    protected abstract suspend fun importStatus(profile: String, id: String, status: AlgorithmStatus)

    @Transaction
    open suspend fun importLegacyProgress(profile: String, statuses: Map<String, AlgorithmStatus>) {
        if (statuses.isEmpty()) return
        if (markCatalogImported(HistoryImportEntity("algorithm_progress:$profile")) != -1L) {
            for ((id, status) in statuses) importStatus(profile, id, status)
        }
    }

    @Upsert
    abstract suspend fun saveFavourite(favourite: AlgorithmFavouriteEntity)

    @Query("DELETE FROM algorithm_favourites WHERE algorithmId = :algorithmId")
    abstract suspend fun clearFavourite(algorithmId: String)

    @Query("""
        INSERT OR IGNORE INTO algorithm_favourites (algorithmId, algorithmText)
        SELECT algorithmId, algorithmText FROM algorithm_variants
        WHERE algorithmId = :algorithmId AND algorithmText = :moves
    """)
    protected abstract suspend fun importFavourite(algorithmId: String, moves: String)

    @Transaction
    open suspend fun importLegacyFavourites(favourites: Map<String, String>) {
        if (favourites.isEmpty()) return
        if (markCatalogImported(HistoryImportEntity("algorithm_favourites_preferences")) != -1L) {
            for ((algorithmId, moves) in favourites) {
                importFavourite(algorithmId, moves)
            }
        }
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun addVariant(variant: AlgorithmVariantEntity): Long

    @Query("DELETE FROM algorithm_variants WHERE algorithmId = :algorithmId AND algorithmText = :moves")
    abstract suspend fun deleteVariant(algorithmId: String, moves: String)

    @Query("SELECT algorithmText FROM algorithm_variants WHERE algorithmId = :algorithmId ORDER BY algorithmText")
    abstract fun observeVariants(algorithmId: String): Flow<List<String>>

    @Query("""
        INSERT OR IGNORE INTO algorithm_variants (algorithmId, algorithmText)
        SELECT algorithmId, :moves FROM algorithms
        WHERE algorithmId = :algorithmId AND userId = :ownerId
    """)
    protected abstract suspend fun insertStarterVariant(algorithmId: String, ownerId: String, moves: String)

    @Transaction
    open suspend fun importStarterVariants(ownerId: String, variants: List<AlgorithmVariantEntity>) {
        if (markCatalogImported(HistoryImportEntity("algorithm_variants_v1")) != -1L) {
            for ((algorithmId, algorithmText) in variants) {
                insertStarterVariant(algorithmId, ownerId, algorithmText)
            }
        }
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertCatalogOwner(user: UserEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun insertStarterAlgorithms(algorithms: List<AlgorithmEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    protected abstract suspend fun markCatalogImported(import: HistoryImportEntity): Long

    @Transaction
    open suspend fun importStarterCatalog(
        versionKey: String,
        owner: UserEntity,
        algorithms: List<AlgorithmEntity>,
    ) {
        if (markCatalogImported(HistoryImportEntity(versionKey)) != -1L) {
            insertCatalogOwner(owner)
            insertStarterAlgorithms(algorithms)
        }
    }
}

@Dao
internal interface RaceDao {
    @Upsert
    suspend fun save(race: RaceEntity)

    @Upsert
    suspend fun saveParticipant(participant: RaceParticipantEntity)

    @Query("SELECT * FROM races WHERE raceId = :raceId")
    fun observe(raceId: String): Flow<RaceEntity?>

    @Query("SELECT * FROM race_participants WHERE raceId = :raceId ORDER BY position IS NULL, position, userId")
    fun observeParticipants(raceId: String): Flow<List<RaceParticipantEntity>>
}

@Dao
internal abstract class SocialDao {
    @Insert
    abstract suspend fun shareSolve(share: SharedSolveEntity)

    @Query("""
        SELECT solve_times.* FROM solve_times
        JOIN shared_solves ON shared_solves.solveId = solve_times.solveId
        WHERE sharedWithUserId = :userId
        ORDER BY solve_times.localOrder DESC
    """)
    abstract fun observeSharedSolves(userId: String): Flow<List<SolveTimeEntity>>

    @Query("SELECT * FROM friendships WHERE requesterUserId = :userId OR receiverUserId = :userId")
    abstract fun observeFriendships(userId: String): Flow<List<FriendshipEntity>>

    @Query("""
        SELECT EXISTS(SELECT 1 FROM friendships
        WHERE (requesterUserId = :first AND receiverUserId = :second)
        OR (requesterUserId = :second AND receiverUserId = :first))
    """)
    abstract suspend fun hasFriendship(first: String, second: String): Boolean

    @Insert
    protected abstract suspend fun insertFriendship(friendship: FriendshipEntity)

    @Transaction
    open suspend fun requestFriendship(friendship: FriendshipEntity) {
        require(friendship.requesterUserId != friendship.receiverUserId)
        if (!hasFriendship(friendship.requesterUserId, friendship.receiverUserId)) {
            insertFriendship(friendship)
        }
    }

    @Query("UPDATE friendships SET status = :status WHERE friendId = :friendId")
    abstract suspend fun updateFriendshipStatus(friendId: String, status: String)
}

@Dao
internal interface BadgeDao {
    @Query("""
        SELECT b.* FROM badges b JOIN user_badges ub USING (badgeId)
        JOIN users u ON u.userId = ub.userId
        WHERE u.username = :username ORDER BY b.title
    """)
    fun observeProfileBadges(username: String?): Flow<List<BadgeEntity>>

    @Upsert
    suspend fun save(badge: BadgeEntity)

    @Insert
    suspend fun award(badge: UserBadgeEntity)

    @Query("""
        SELECT badges.* FROM badges
        JOIN user_badges ON badges.badgeId = user_badges.badgeId
        WHERE user_badges.userId = :userId
        ORDER BY badges.title
    """)
    fun observeEarned(userId: String): Flow<List<BadgeEntity>>
}
