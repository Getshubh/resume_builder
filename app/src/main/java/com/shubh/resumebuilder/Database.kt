package com.shubh.resumebuilder

import androidx.room.*
import androidx.lifecycle.LiveData

// Data Models
@Entity(tableName = "resumes")
data class Resume(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val templateId: Int = 1,
    val photo: String? = null,
    val headline: String? = null,
    val summary: String? = null,
    val location: String? = null,
    val linkedin: String? = null,
    val github: String? = null,
    val portfolio: String? = null,
    val skills: String? = null,
    val hobbies: String? = null,
    val education: String? = null,
    val experience: String? = null,
    val projects: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

data class ResumeTemplate(
    val id: Int,
    val name: String,
    val description: String,
    val primaryColor: Int,
    val accentColor: Int
)

// DAOs
@Dao
interface ResumeDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(resume: Resume): Long
    
    @Update
    suspend fun update(resume: Resume)
    
    @Query("SELECT * FROM resumes ORDER BY createdAt DESC LIMIT 1")
    suspend fun getLatest(): Resume?
    
    @Query("SELECT * FROM resumes WHERE id = :id")
    suspend fun getById(id: Long): Resume?
    
    @Query("SELECT * FROM resumes ORDER BY createdAt DESC")
    fun getAllLive(): LiveData<List<Resume>>
}

// Database
@Database(entities = [Resume::class], version = 1, exportSchema = false)
abstract class ResumeDatabase : RoomDatabase() {
    abstract fun resumeDao(): ResumeDao
    
    companion object {
        @Volatile
        private var INSTANCE: ResumeDatabase? = null
        
        fun getDatabase(context: android.content.Context): ResumeDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ResumeDatabase::class.java,
                    "resume_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
