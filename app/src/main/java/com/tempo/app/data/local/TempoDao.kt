package com.tempo.app.data.local

import androidx.room.*
import com.tempo.app.data.local.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TempoDao {
    @Query("SELECT * FROM users WHERE login = :login LIMIT 1") suspend fun userByLogin(login: String): UserEntity?
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1") fun user(id: Long): Flow<UserEntity?>
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertUser(user: UserEntity): Long
    @Query("SELECT COUNT(*) FROM users") suspend fun userCount(): Int

    @Query("SELECT * FROM exercises ORDER BY muscleGroup, name") fun exercises(): Flow<List<ExerciseEntity>>
    @Query("SELECT * FROM exercises WHERE id = :id") suspend fun exercise(id: Long): ExerciseEntity?
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertExercises(items: List<ExerciseEntity>)
    @Insert suspend fun insertExercise(item: ExerciseEntity): Long

    @Insert suspend fun insertWorkout(item: WorkoutEntity): Long
    @Update suspend fun updateWorkout(item: WorkoutEntity)
    @Query("SELECT * FROM workouts WHERE userId = :userId ORDER BY startedAt DESC") fun workouts(userId: Long): Flow<List<WorkoutEntity>>
    @Insert suspend fun insertSet(item: WorkoutSetEntity)
    @Query("SELECT * FROM workout_sets WHERE workoutId = :id ORDER BY id") fun sets(id: Long): Flow<List<WorkoutSetEntity>>

    @Insert suspend fun insertGoal(item: GoalEntity)
    @Query("SELECT * FROM goals WHERE userId = :userId ORDER BY achieved, deadline") fun goals(userId: Long): Flow<List<GoalEntity>>
    @Update suspend fun updateGoal(item: GoalEntity)

    @Insert suspend fun insertCardio(item: CardioLogEntity)
    @Query("SELECT * FROM cardio_logs WHERE userId = :userId ORDER BY createdAt DESC") fun cardio(userId: Long): Flow<List<CardioLogEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun insertAchievements(items: List<AchievementEntity>)
    @Query("SELECT * FROM achievements") suspend fun achievements(): List<AchievementEntity>
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun award(item: UserAchievementEntity)
    @Query("SELECT a.* FROM achievements a INNER JOIN user_achievements ua ON a.id=ua.achievementId WHERE ua.userId=:userId") fun userAchievements(userId: Long): Flow<List<AchievementEntity>>

    @Insert suspend fun insertWeight(item: BodyWeightEntity)
    @Query("SELECT * FROM body_weight_logs WHERE userId=:userId ORDER BY createdAt") fun weights(userId: Long): Flow<List<BodyWeightEntity>>
}

@Database(
    entities = [UserEntity::class, ExerciseEntity::class, WorkoutProgramEntity::class,
        WorkoutDayEntity::class, ProgramExerciseEntity::class, WorkoutEntity::class,
        WorkoutSetEntity::class, GoalEntity::class, CardioLogEntity::class,
        AchievementEntity::class, UserAchievementEntity::class, BodyWeightEntity::class],
    version = 1, exportSchema = true
)
abstract class TempoDatabase : RoomDatabase() {
    abstract fun dao(): TempoDao
    companion object {
        fun create(context: android.content.Context) =
            Room.databaseBuilder(context, TempoDatabase::class.java, "tempo.db").build()
    }
}
