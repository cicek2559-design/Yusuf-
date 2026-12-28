package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "completed_surahs")
data class CompletedSurahEntity(
    @PrimaryKey val surahNumber: Int,
    val completedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "reader_settings")
data class ReaderSettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)

@Entity(tableName = "cached_surah_words")
data class CachedSurahWordsEntity(
    @PrimaryKey val surahNumber: Int,
    val jsonPayload: String,
    val fetchedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "cached_audio")
data class CachedAudioEntity(
    @PrimaryKey val cacheKey: String, // "{reciterId}_{surahNumber}"
    val reciterId: Int,
    val surahNumber: Int,
    val localFilePath: String,
    val fileSizeBytes: Long,
    val timestampsJson: String,
    val downloadedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ayah_annotations")
data class AyahAnnotationEntity(
    @PrimaryKey val verseKey: String, // "{surahNumber}:{ayahNumber}"
    val surahNumber: Int,
    val ayahNumber: Int,
    val isBookmarked: Boolean,
    val noteText: String,
    val highlightColorIndex: Int,
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@Entity(tableName = "word_reviews")
data class WordReviewEntity(
    @PrimaryKey val wordKey: String, // "{surahNumber}:{ayahNumber}:{wordIndex}"
    val repetitions: Int,
    val intervalDays: Int,
    val easeFactor: Float,
    val nextReviewMillis: Long,
    val correctCount: Int,
    val wrongCount: Int,
)

@Dao
interface ProgressDao {
    @Query("SELECT surahNumber FROM completed_surahs ORDER BY surahNumber ASC")
    fun observeCompletedSurahNumbers(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun markCompleted(entity: CompletedSurahEntity)

    @Query("DELETE FROM completed_surahs WHERE surahNumber = :surahNumber")
    suspend fun unmarkCompleted(surahNumber: Int)

    @Query("SELECT * FROM reader_settings")
    fun observeAllSettings(): Flow<List<ReaderSettingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSetting(setting: ReaderSettingEntity)

    // Cached word-by-word surahs
    @Query("SELECT * FROM cached_surah_words ORDER BY surahNumber ASC")
    fun observeCachedSurahWords(): Flow<List<CachedSurahWordsEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCachedSurahWords(entity: CachedSurahWordsEntity)

    @Query("DELETE FROM cached_surah_words WHERE surahNumber = :surahNumber")
    suspend fun deleteCachedSurahWords(surahNumber: Int)

    // Cached offline audio
    @Query("SELECT * FROM cached_audio ORDER BY downloadedAtMillis DESC")
    fun observeCachedAudio(): Flow<List<CachedAudioEntity>>

    @Query("SELECT * FROM cached_audio WHERE cacheKey = :cacheKey LIMIT 1")
    suspend fun getCachedAudio(cacheKey: String): CachedAudioEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveCachedAudio(entity: CachedAudioEntity)

    @Query("DELETE FROM cached_audio WHERE cacheKey = :cacheKey")
    suspend fun deleteCachedAudio(cacheKey: String)

    // Bookmarks, notes & highlights
    @Query("SELECT * FROM ayah_annotations ORDER BY updatedAtMillis DESC")
    fun observeAnnotations(): Flow<List<AyahAnnotationEntity>>

    @Query("SELECT * FROM ayah_annotations WHERE verseKey = :verseKey LIMIT 1")
    suspend fun getAnnotation(verseKey: String): AyahAnnotationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveAnnotation(entity: AyahAnnotationEntity)

    @Query("DELETE FROM ayah_annotations WHERE verseKey = :verseKey")
    suspend fun deleteAnnotation(verseKey: String)

    // Spaced-repetition word reviews
    @Query("SELECT * FROM word_reviews")
    fun observeWordReviews(): Flow<List<WordReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveWordReview(entity: WordReviewEntity)

    @Query("DELETE FROM word_reviews")
    suspend fun resetAllWordReviews()
}

@Database(
    entities = [
        CompletedSurahEntity::class,
        ReaderSettingEntity::class,
        CachedSurahWordsEntity::class,
        CachedAudioEntity::class,
        AyahAnnotationEntity::class,
        WordReviewEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class QuranDatabase : RoomDatabase() {
    abstract fun progressDao(): ProgressDao

    companion object {
        @Volatile
        private var instance: QuranDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_surah_words` (
                        `surahNumber` INTEGER NOT NULL,
                        `jsonPayload` TEXT NOT NULL,
                        `fetchedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`surahNumber`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `cached_audio` (
                        `cacheKey` TEXT NOT NULL,
                        `reciterId` INTEGER NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `localFilePath` TEXT NOT NULL,
                        `fileSizeBytes` INTEGER NOT NULL,
                        `timestampsJson` TEXT NOT NULL,
                        `downloadedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`cacheKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ayah_annotations` (
                        `verseKey` TEXT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `isBookmarked` INTEGER NOT NULL,
                        `noteText` TEXT NOT NULL,
                        `highlightColorIndex` INTEGER NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`verseKey`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `word_reviews` (
                        `wordKey` TEXT NOT NULL,
                        `repetitions` INTEGER NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `easeFactor` REAL NOT NULL,
                        `nextReviewMillis` INTEGER NOT NULL,
                        `correctCount` INTEGER NOT NULL,
                        `wrongCount` INTEGER NOT NULL,
                        PRIMARY KEY(`wordKey`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): QuranDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    QuranDatabase::class.java,
                    "kuran_anlam.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
