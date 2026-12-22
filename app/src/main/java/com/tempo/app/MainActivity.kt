package com.tempo.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.*
import androidx.lifecycle.lifecycleScope
import com.tempo.app.data.local.entity.*
import com.tempo.app.ui.theme.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val app get() = application as TempoApplication
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch {
            val saved = app.session.current()
            setContent { TempoTheme { TempoRoot(app, saved) } }
        }
    }
}

@Composable
private fun TempoRoot(app: TempoApplication, savedUser: Long?) {
    var userId by remember { mutableStateOf(savedUser) }
    var selected by remember { mutableStateOf("Сегодня") }
    var authRegister by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val user by (userId?.let { app.repository.user(it) } ?: kotlinx.coroutines.flow.flowOf(null))
        .collectAsState(initial = null)

    if (userId == null || user == null) {
        AuthScreen(
            register = authRegister,
            onToggle = { authRegister = !authRegister },
            onSubmit = { name, login, password ->
                scope.launch {
                    try {
                        val found = if (authRegister) {
                            val id = app.repository.register(name, login, password)
                            app.session.save(id); id
                        } else {
                            val account = app.repository.login(login, password)
                            if (account == null) throw IllegalArgumentException("Неверный логин или пароль")
                            app.session.save(account.id); account.id
                        }
                        userId = found
                        message = ""
                    } catch (e: Exception) { message = e.message ?: "Не удалось выполнить операцию" }
                }
            },
            message = message
        )
    } else {
        Scaffold(
            containerColor = Canvas,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    listOf("Сегодня" to Icons.Default.Home, "Тренировки" to Icons.Default.FitnessCenter,
                        "Прогресс" to Icons.Default.ShowChart, "Профиль" to Icons.Default.Person).forEach { (label, icon) ->
                        NavigationBarItem(
                            selected = selected == label,
                            onClick = { selected = label },
                            icon = { Icon(icon, null) },
                            label = { Text(label, fontSize = 10.sp) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Ink, selectedTextColor = Ink,
                                indicatorColor = Lime, unselectedIconColor = Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selected) {
                "Сегодня" -> TodayScreen(app, userId!!, user!!.fullName, Modifier.padding(padding),
                    onWorkout = { selected = "Тренировки" }, onGoals = { selected = "Прогресс" })
                "Тренировки" -> WorkoutsScreen(app, userId!!, Modifier.padding(padding))
                "Прогресс" -> ProgressScreen(app, userId!!, Modifier.padding(padding))
                else -> ProfileScreen(app, user!!, userId!!, Modifier.padding(padding), onLogout = {
                    scope.launch { app.session.clear(); userId = null }
                })
            }
        }
    }
}

@Composable
private fun AuthScreen(register: Boolean, onToggle: () -> Unit,
                       onSubmit: (String, String, String) -> Unit, message: String) {
    var name by remember { mutableStateOf("Александр Александрович Циммер") }
    var login by remember { mutableStateOf("hlt") }
    var password by remember { mutableStateOf("123456") }
    Column(Modifier.fillMaxSize().background(Canvas).padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("TEMPO", color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(if (register) "Создать аккаунт" else "В своём темпе.", fontSize = 32.sp, fontWeight = FontWeight.Bold, color = TextMain)
        Text("Тренировки. Прогресс. Результат.", color = Muted)
        Spacer(Modifier.height(28.dp))
        if (register) InputField("ФИО", name, { name = it })
        InputField("Логин", login, { login = it })
        OutlinedTextField(password, { password = it }, label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp), singleLine = true)
        if (message.isNotBlank()) Text(message, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(18.dp))
        Button(onClick = { onSubmit(name, login, password) }, modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink),
            shape = RoundedCornerShape(18.dp)) { Text(if (register) "Зарегистрироваться" else "Войти", fontWeight = FontWeight.Bold) }
        TextButton(onClick = onToggle, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(if (register) "Уже есть аккаунт? Войти" else "Создать аккаунт")
        }
        Text("Тестовый вход: hlt / 123456", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun InputField(label: String, value: String, onChange: (String) -> Unit) {
    OutlinedTextField(value, onChange, label = { Text(label) }, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp), singleLine = true)
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun Page(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxSize().background(Canvas).verticalScroll(rememberScrollState()).padding(20.dp), content = content)
}

@Composable
private fun CardBlock(content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp), content = content) }
}

@Composable
private fun DarkCard(content: @Composable ColumnScope.() -> Unit) {
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Ink),
        modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp), content = content) }
}

@Composable
private fun TodayScreen(app: TempoApplication, userId: Long, fullName: String, modifier: Modifier,
                        onWorkout: () -> Unit, onGoals: () -> Unit) {
    val workouts by app.repository.workouts(userId).collectAsState(initial = emptyList())
    val goals by app.repository.goals(userId).collectAsState(initial = emptyList())
    val first = fullName.substringBefore(" ")
    Page(modifier) {
        Text("ТВОЙ РИТМ • СЕГОДНЯ", color = Muted, fontSize = 11.sp)
        Text("В своём темпе.", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Text("$first, отличная работа. Продолжай!", color = Muted)
        Spacer(Modifier.height(18.dp))
        DarkCard {
            Text("СЛЕДУЮЩАЯ ТРЕНИРОВКА", color = Lime, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("Сила и прогресс", color = Color.White, fontSize = 25.sp)
            Text("Добавь упражнения и начни занятие", color = Color.LightGray)
            Spacer(Modifier.height(14.dp))
            Button(onClick = onWorkout, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink),
                modifier = Modifier.fillMaxWidth()) { Text("Начать тренировку") }
        }
        Spacer(Modifier.height(14.dp))
        CardBlock {
            Text("Твой прогресс", fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Завершено тренировок: ${workouts.count { it.endedAt != null }}", color = Muted)
            Text("Активных целей: ${goals.count { !it.achieved }}", color = Muted)
            TextButton(onClick = onGoals) { Text("Посмотреть цели") }
        }
        Spacer(Modifier.height(14.dp))
        CardBlock {
            Text("Последние тренировки", fontWeight = FontWeight.Bold)
            if (workouts.isEmpty()) Text("Здесь появятся твои результаты после первой тренировки.", color = Muted)
            workouts.take(3).forEach { Text("• ${it.title}", modifier = Modifier.padding(top = 8.dp)) }
        }
    }
}

@Composable
private fun WorkoutsScreen(app: TempoApplication, userId: Long, modifier: Modifier) {
    val exercises by app.repository.exercises.collectAsState(initial = emptyList())
    val workouts by app.repository.workouts(userId).collectAsState(initial = emptyList())
    var title by remember { mutableStateOf("Силовая тренировка") }
    var activeId by remember { mutableStateOf<Long?>(null) }
    var started by remember { mutableLongStateOf(0L) }
    var chosen by remember { mutableStateOf<ExerciseEntity?>(null) }
    var weight by remember { mutableStateOf("40") }
    var reps by remember { mutableStateOf("10") }
    var setCount by remember { mutableIntStateOf(1) }
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("Все") }
    var restSeconds by remember { mutableIntStateOf(90) }
    val scope = rememberCoroutineScope()

    Page(modifier) {
        Text("ТВОЙ ПЛАН", color = Muted, fontSize = 11.sp)
        Text("Мои тренировки", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        if (activeId == null) {
            InputField("Название тренировки", title, { title = it })
            Button(onClick = {
                scope.launch { started = System.currentTimeMillis(); activeId = app.repository.startWorkout(userId, title) }
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)) {
                Text("＋ Начать тренировку")
            }
        } else {
            DarkCard {
                Text("ТРЕНИРОВКА ИДЁТ", color = Lime, fontSize = 11.sp)
                Text(title, color = Color.White, fontSize = 22.sp)
                val elapsed by produceState(0L) {
                    while (true) { value = (System.currentTimeMillis() - started) / 1000; kotlinx.coroutines.delay(1000) }
                }
                Text(String.format("%02d:%02d", elapsed / 60, elapsed % 60), color = Color.White, fontSize = 32.sp)
            }
            Text("Записать подход", fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text("Упражнение", color = Muted)
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }) { Text(chosen?.name ?: "Выбрать упражнение") }
                DropdownMenu(expanded, { expanded = false }) {
                    exercises.forEach { ex -> DropdownMenuItem(text = { Text(ex.name) }, onClick = { chosen = ex; expanded = false }) }
                }
            }
            InputField("Рабочий вес, кг", weight, { weight = it })
            InputField("Повторения", reps, { reps = it })
            Button(onClick = {
                val ex = chosen
                if (ex != null) scope.launch {
                    app.repository.addSet(activeId!!, ex.id, setCount++, weight.toDoubleOrNull() ?: 0.0, reps.toIntOrNull() ?: 0)
                    restSeconds = 90
                }
            }, enabled = chosen != null, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink),
                modifier = Modifier.fillMaxWidth()) { Text("✓ Сохранить подход") }
            var rest by remember { mutableStateOf(false) }
            OutlinedButton(onClick = { rest = true }) { Text("Таймер отдыха · 90 секунд") }
            if (rest) {
                LaunchedEffect(rest) { kotlinx.coroutines.delay(90000); rest = false }
                Text("Идёт отдых. Можно продолжать.")
            }
            Button(onClick = {
                scope.launch { app.repository.finishWorkout(activeId!!, userId, started); activeId = null; setCount = 1 }
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Ink)) {
                Text("Завершить тренировку", color = Color.White)
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Библиотека упражнений", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        InputField("Поиск упражнения", search, { search = it })
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Все", "Грудь", "Спина", "Ноги", "Руки", "Пресс").forEach {
                FilterChip(selected = filter == it, onClick = { filter = it }, label = { Text(it) })
            }
        }
        exercises.filter { (filter == "Все" || it.muscleGroup == filter) && it.name.contains(search, true) }.forEach { ex ->
            CardBlock {
                Text(ex.name, fontWeight = FontWeight.Bold)
                Text("${ex.muscleGroup} · ${ex.equipment}", color = Muted)
                TextButton(onClick = { chosen = ex }) { Text("Выбрать для тренировки") }
                var details by remember { mutableStateOf(false) }
                TextButton(onClick = { details = !details }) { Text(if (details) "Скрыть технику" else "Посмотреть технику") }
                if (details) {
                    Text("Вариант 1", fontWeight = FontWeight.Bold); Text(ex.technique1)
                    Text("Вариант 2", fontWeight = FontWeight.Bold); Text(ex.technique2)
                    Text("Частые ошибки", fontWeight = FontWeight.Bold); Text(ex.commonMistakes, color = Muted)
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Text("История", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        workouts.forEach { Text("• ${it.title} · ${if (it.endedAt == null) "в процессе" else "завершена"}") }
    }
}

@Composable
private fun ProgressScreen(app: TempoApplication, userId: Long, modifier: Modifier) {
    val goals by app.repository.goals(userId).collectAsState(initial = emptyList())
    val workouts by app.repository.workouts(userId).collectAsState(initial = emptyList())
    val cardio by app.repository.cardio(userId).collectAsState(initial = emptyList())
    val weights by app.repository.weights(userId).collectAsState(initial = emptyList())
    var goalTitle by remember { mutableStateOf("Жим лёжа 65 кг") }
    var start by remember { mutableStateOf("60") }
    var target by remember { mutableStateOf("65") }
    var current by remember { mutableStateOf("60") }
    var weight by remember { mutableStateOf("") }
    var cardioType by remember { mutableStateOf("Бег") }
    var minutes by remember { mutableStateOf("30") }
    var distance by remember { mutableStateOf("5") }
    val scope = rememberCoroutineScope()
    Page(modifier) {
        Text("ТВОИ ПОКАЗАТЕЛИ", color = Muted, fontSize = 11.sp)
        Text("Прогресс", fontSize = 29.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CardBlock { Text("${workouts.count { it.endedAt != null }}", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Тренировок", color = Muted) }
            CardBlock { Text("${cardio.size}", fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Кардио", color = Muted) }
        }
        CardBlock {
            Text("Вес тела", fontWeight = FontWeight.Bold)
            Text(if (weights.isEmpty()) "Добавь первое измерение" else "${weights.last().weightKg} кг", fontSize = 25.sp)
            InputField("Новый вес, кг", weight, { weight = it })
            Button(onClick = { scope.launch { weight.toDoubleOrNull()?.let { app.repository.addWeight(BodyWeightEntity(userId=userId, weightKg=it)); weight="" } } },
                colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)) { Text("Записать вес") }
        }
        Text("Личные цели", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        goals.forEach { goal ->
            CardBlock {
                Text(goal.title, fontWeight = FontWeight.Bold)
                Text("${goal.currentValue} / ${goal.targetValue}", fontSize = 23.sp)
                val progress = if (goal.targetValue == goal.startValue) 1f else
                    ((goal.currentValue - goal.startValue) / (goal.targetValue - goal.startValue)).toFloat().coerceIn(0f,1f)
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = Lime)
                Text(if (goal.achieved) "Цель достигнута" else "В процессе", color = Muted)
            }
        }
        CardBlock {
            Text("Новая цель", fontWeight = FontWeight.Bold)
            InputField("Название", goalTitle, { goalTitle = it })
            InputField("Начальное значение", start, { start = it })
            InputField("Целевое значение", target, { target = it })
            InputField("Текущее значение", current, { current = it })
            Button(onClick = {
                scope.launch {
                    val s=start.toDoubleOrNull() ?: 0.0; val t=target.toDoubleOrNull() ?: 0.0; val c=current.toDoubleOrNull() ?: s
                    app.repository.addGoal(GoalEntity(userId=userId,title=goalTitle,goalType="Результат",
                        startValue=s,targetValue=t,currentValue=c,deadline=System.currentTimeMillis()+30L*86400000))
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)) { Text("Создать цель") }
        }
        Text("Добавить кардио", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        CardBlock {
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded=true }) { Text(cardioType) }
                DropdownMenu(expanded, { expanded=false }) {
                    listOf("Бег","Ходьба","Велосипед","Бассейн","Эллипс").forEach { DropdownMenuItem(text={Text(it)},onClick={cardioType=it;expanded=false}) }
                }
            }
            InputField("Продолжительность, мин", minutes, { minutes=it })
            InputField("Дистанция, км", distance, { distance=it })
            val min = minutes.toIntOrNull() ?: 0
            val km = distance.toDoubleOrNull() ?: 0.0
            val factor = when(cardioType) { "Бег" -> 10.0; "Ходьба" -> 4.0; "Велосипед" -> 7.0; "Бассейн" -> 8.0; else -> 6.0 }
            Text("Примерный расход: ${((min/60.0)*factor*70).toInt()} ккал", color = Muted)
            Button(onClick = {
                scope.launch { app.repository.addCardio(CardioLogEntity(userId=userId,type=cardioType,durationMinutes=min,distanceKm=km,calories=((min/60.0)*factor*70).toInt())) }
            }, colors = ButtonDefaults.buttonColors(containerColor = Lime, contentColor = Ink)) { Text("Сохранить кардио") }
        }
        Text("История кардио", fontWeight = FontWeight.Bold)
        cardio.forEach { Text("• ${it.type}: ${it.durationMinutes} мин · ${it.calories} ккал") }
    }
}

@Composable
private fun ProfileScreen(app: TempoApplication, user: UserEntity, userId: Long, modifier: Modifier, onLogout: () -> Unit) {
    val achievements by app.repository.achievements(userId).collectAsState(initial = emptyList())
    val workouts by app.repository.workouts(userId).collectAsState(initial = emptyList())
    Page(modifier) {
        Text("ТВОЙ АККАУНТ", color = Muted, fontSize = 11.sp)
        Text("Мой профиль", fontSize = 29.sp, fontWeight = FontWeight.Bold)
        CardBlock {
            Text(user.fullName, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("@${user.login} · ${user.role}", color = Muted)
            Text("В Tempo с ${java.text.SimpleDateFormat("dd.MM.yyyy", java.util.Locale.getDefault()).format(user.createdAt)}", color = Muted)
        }
        DarkCard {
            Text("ТВОЯ АКТИВНОСТЬ", color = Lime)
            Text("${workouts.count { it.endedAt != null }} тренировок", color = Color.White, fontSize = 25.sp)
            Text("Продолжай поддерживать свой ритм.", color = Color.LightGray)
        }
        Text("Достижения", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        if (achievements.isEmpty()) Text("Пока нет достижений. Первая тренировка откроет первое!", color = Muted)
        achievements.forEach { CardBlock { Text("🏆 ${it.title}", fontWeight = FontWeight.Bold); Text(it.description, color = Muted) } }
        Spacer(Modifier.height(16.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Выйти из аккаунта") }
    }
}
