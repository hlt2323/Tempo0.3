package com.tempo.app.data.local

import com.tempo.app.data.local.entity.*
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.Dispatchers
import java.security.MessageDigest

object DatabaseSeeder {
    fun hash(value: String): String = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray()).joinToString("") { "%02x".format(it) }

    fun seed(db: TempoDatabase) = runBlocking(Dispatchers.IO) {
        val dao = db.dao()
        if (dao.userCount() == 0) {
            dao.insertUser(UserEntity(
                fullName = "Александр Александрович Циммер",
                login = "hlt",
                passwordHash = hash("123456"),
                role = "Модератор"
            ))
        }
        dao.insertExercises(listOf(
            ExerciseEntity(name="Жим штанги лёжа", muscleGroup="Грудь", equipment="Штанга",
                technique1="Лягте на скамью, сведите лопатки, поставьте стопы на пол. Опускайте гриф к нижней части груди и выжимайте вверх.",
                technique2="Используйте умеренный прогиб и более узкий хват, сохраняя запястья над локтями.",
                commonMistakes="Отрыв таза; отбив грифа от груди; чрезмерно широкий хват; потеря контроля лопаток."),
            ExerciseEntity(name="Приседания со штангой", muscleGroup="Ноги", equipment="Штанга",
                technique1="Поставьте ноги примерно на ширине плеч, отведите таз назад и опускайтесь подконтрольно.",
                technique2="Фронтальный вариант: держите гриф на передних дельтах, корпус сохраняйте более вертикальным.",
                commonMistakes="Сведение коленей; отрыв пяток; потеря нейтрального положения спины."),
            ExerciseEntity(name="Становая тяга", muscleGroup="Спина", equipment="Штанга",
                technique1="Подведите голени к грифу, напрягите корпус и поднимайте штангу за счёт разгибания ног и таза.",
                technique2="Румынская тяга: слегка согните колени и отводите таз назад, опуская гриф вдоль ног.",
                commonMistakes="Округление поясницы; рывок с пола; чрезмерное отклонение назад в верхней точке."),
            ExerciseEntity(name="Тяга верхнего блока", muscleGroup="Спина", equipment="Тренажёр",
                technique1="Тяните рукоять к верхней части груди, направляя локти вниз.",
                technique2="Используйте нейтральную рукоять и контролируйте возвращение веса.",
                commonMistakes="Раскачивание корпуса; тяга за голову; работа только руками."),
            ExerciseEntity(name="Жим гантелей на наклонной", muscleGroup="Грудь", equipment="Гантели",
                technique1="Установите наклон 20–30°, опускайте гантели к верхней части груди.",
                technique2="Нейтральный хват снижает дискомфорт в плечах и позволяет контролировать амплитуду.",
                commonMistakes="Слишком высокий наклон; столкновение гантелей; чрезмерная амплитуда."),
            ExerciseEntity(name="Разгибание рук на блоке", muscleGroup="Руки", equipment="Блок",
                technique1="Прижмите локти к корпусу и разгибайте руки без движения плеч.",
                technique2="Используйте канатную рукоять и слегка разводите концы в нижней точке.",
                commonMistakes="Раскачивание; уход локтей вперёд; использование инерции."),
            ExerciseEntity(name="Подъём гантелей на бицепс", muscleGroup="Руки", equipment="Гантели",
                technique1="Держите локти рядом с корпусом, поднимайте гантели без раскачивания.",
                technique2="Выполняйте попеременный подъём с супинацией кисти.",
                commonMistakes="Раскачивание корпуса; движение локтей; слишком большой вес."),
            ExerciseEntity(name="Планка", muscleGroup="Пресс", equipment="Собственный вес",
                technique1="Удерживайте прямую линию тела на предплечьях, напрягите пресс и ягодицы.",
                technique2="Боковая планка: опора на предплечье, таз удерживается на одной линии с корпусом.",
                commonMistakes="Провисание таза; задержка дыхания; поднятые слишком высоко плечи.")
        ))
        dao.insertAchievements(listOf(
            AchievementEntity(code="first", title="Первый шаг", description="Завершите первую тренировку"),
            AchievementEntity(code="five", title="В ритме", description="Завершите 5 тренировок"),
            AchievementEntity(code="volume", title="Сила", description="Наберите 10 000 кг тренировочного объёма")
        ))
    }
}
