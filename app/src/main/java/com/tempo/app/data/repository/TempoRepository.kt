package com.tempo.app.data.repository

import com.tempo.app.data.local.TempoDatabase
import com.tempo.app.data.local.DatabaseSeeder
import com.tempo.app.data.local.entity.*

class TempoRepository(private val db: TempoDatabase) {
    private val dao = db.dao()
    val exercises = dao.exercises()
    suspend fun login(login: String, password: String) =
        dao.userByLogin(login.trim())?.takeIf { it.passwordHash == DatabaseSeeder.hash(password) }
    suspend fun register(name: String, login: String, password: String): Long =
        dao.insertUser(UserEntity(fullName=name.trim(), login=login.trim(),
            passwordHash=DatabaseSeeder.hash(password)))
    fun user(id: Long) = dao.user(id)
    fun workouts(id: Long) = dao.workouts(id)
    fun goals(id: Long) = dao.goals(id)
    fun cardio(id: Long) = dao.cardio(id)
    fun weights(id: Long) = dao.weights(id)
    fun achievements(id: Long) = dao.userAchievements(id)
    suspend fun startWorkout(userId: Long, title: String) =
        dao.insertWorkout(WorkoutEntity(userId=userId, title=title, startedAt=System.currentTimeMillis()))
    suspend fun addSet(workoutId: Long, exerciseId: Long, number: Int, weight: Double, reps: Int) =
        dao.insertSet(WorkoutSetEntity(workoutId=workoutId, exerciseId=exerciseId,
            setNumber=number, weightKg=weight, reps=reps))
    suspend fun finishWorkout(workoutId: Long, userId: Long, started: Long) {
        dao.updateWorkout(WorkoutEntity(id=workoutId, userId=userId, title="Тренировка",
            startedAt=started, endedAt=System.currentTimeMillis(),
            durationSeconds=((System.currentTimeMillis()-started)/1000).toInt()))
        val all = dao.achievements()
        val first = all.firstOrNull { it.code == "first" }
        if (first != null) dao.award(UserAchievementEntity(userId=userId, achievementId=first.id))
    }
    suspend fun addGoal(goal: GoalEntity) = dao.insertGoal(goal)
    suspend fun addCardio(item: CardioLogEntity) = dao.insertCardio(item)
    suspend fun addWeight(item: BodyWeightEntity) = dao.insertWeight(item)
    suspend fun exercise(id: Long) = dao.exercise(id)
    suspend fun award(userId: Long, code: String) {
        val item = dao.achievements().firstOrNull { it.code == code } ?: return
        dao.award(UserAchievementEntity(userId=userId, achievementId=item.id))
    }
}
