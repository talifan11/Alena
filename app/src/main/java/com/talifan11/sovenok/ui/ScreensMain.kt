package com.talifan11.sovenok.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.R
import com.talifan11.sovenok.data.Content
import com.talifan11.sovenok.data.TaskContext
import com.talifan11.sovenok.data.TaskItem
import com.talifan11.sovenok.data.TaskStatus
import com.talifan11.sovenok.state.AppState
import com.talifan11.sovenok.state.ChatMessage
import com.talifan11.sovenok.state.Screen
import kotlinx.coroutines.launch

@Composable
fun OnboardingScreen(state: AppState) {
    var name by remember { mutableStateOf(state.name) }
    var grade by remember { mutableIntStateOf((state.grade - 1).coerceIn(0, 3)) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Dots(3, 0)
            Spacer(Modifier.weight(1f))
            Text(
                "Пропустить",
                style = Txt.small.copy(color = Color(0xFF8B7A64), fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.clickable { state.finishOnboarding(name, grade + 1) }
            )
        }
        Spacer(Modifier.height(10.dp))
        HeroCard(
            kicker = "ЗНАКОМСТВО",
            title = "Привет! Я Сова",
            subtitle = "Помогу с домашкой, объясню непонятное и вовремя остановлю."
        )
        Spacer(Modifier.height(14.dp))
        Text("ТВОЙ КЛАСС", style = Txt.caps)
        Spacer(Modifier.height(6.dp))
        Segmented(
            options = listOf("1 класс", "2 класс", "3 класс", "4 класс"),
            selected = grade,
            modifier = Modifier.fillMaxWidth()
        ) { grade = it }
        Spacer(Modifier.height(12.dp))
        Text("КАК ТЕБЯ ЗОВУТ", style = Txt.caps)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(Paper.card)
                .border(1.5.dp, Paper.line, RoundedCornerShape(13.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = name,
                onValueChange = { if (it.length <= 20) name = it },
                singleLine = true,
                textStyle = Txt.body.copy(
                    color = Paper.ink,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                ),
                cursorBrush = SolidColor(Paper.green),
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.Edit,
                contentDescription = null,
                tint = Color(0xFFA2917A),
                modifier = Modifier.size(15.dp)
            )
        }
        Spacer(Modifier.height(16.dp))
        PrimaryButton("Начать") { state.finishOnboarding(name, grade + 1) }
        Spacer(Modifier.height(10.dp))
        Text(
            "Класс и имя можно поменять в профиле",
            style = Txt.micro,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun HomeScreen(state: AppState) {
    ScreenColumn(topPadding = 4.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().height(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OwlImage(Modifier.size(40.dp))
            Spacer(Modifier.width(9.dp))
            Text("Совёнок", style = Txt.brand)
            Spacer(Modifier.weight(1f))
            RoundBtn(Icons.Filled.Info, { state.push(Screen.Tutorial) })
            Spacer(Modifier.width(4.dp))
            RoundBtn(Icons.Filled.Settings, { state.push(Screen.Settings) })
        }
        Spacer(Modifier.height(9.dp))
        HeroCard(
            kicker = "ПРИВЕТ, ${state.name.ifBlank { "ДРУГ" }.uppercase()}!",
            title = "Учиться можно с\u00A0удовольствием!",
            buttonText = "Начать обучение"
        ) { state.push(Screen.Tasks) }
        Spacer(Modifier.height(20.dp))
        SectionHead("Разделы")
        Spacer(Modifier.height(8.dp))
        SectionRow(
            "Мои задания",
            "От учителя и репетитора",
            R.drawable.card_tasks,
            "${Content.tasks.size} задания",
            Paper.amber,
            Color(0xFF8A5B12)
        ) { state.push(Screen.Tasks) }
        Spacer(Modifier.height(10.dp))
        SectionRow(
            "Работа над ошибками",
            "Похожие задания",
            R.drawable.card_mistakes,
            "${Content.mistakeTopics.size} темы",
            Paper.clayBg,
            Color(0xFFA34E2E)
        ) { state.push(Screen.Mistakes) }
        Spacer(Modifier.height(10.dp))
        SectionRow(
            "Марафон",
            "Зимний марафон",
            R.drawable.card_marathon,
            "Декабрь",
            Paper.sage,
            Paper.green
        ) { state.push(Screen.Marathon) }
        Spacer(Modifier.height(10.dp))
        SectionRow(
            "Справочник",
            "Правила и материалы",
            R.drawable.card_reference,
            "${state.grade} класс",
            Color(0xFFEFE7D6),
            Color(0xFF6B5A43)
        ) { state.push(Screen.Reference) }
        Spacer(Modifier.height(10.dp))
        SectionRow(
            "Вопрос-ответ",
            "Спроси Сову",
            R.drawable.card_qa,
            "Чат",
            Paper.sage,
            Paper.green
        ) { state.root(Screen.Chat) }
        Spacer(Modifier.height(10.dp))
        SectionRow(
            "Почемучка",
            "Логика и почему",
            R.drawable.card_why,
            "Вопрос дня",
            Paper.amber,
            Color(0xFF8A5B12)
        ) { state.push(Screen.Pochemuchka) }
        Spacer(Modifier.height(6.dp))
    }

    var offer by remember { mutableStateOf(!state.tutorialSeen) }
    if (offer) {
        AlertDialog(
            onDismissRequest = {
                offer = false
                state.markTutorialSeen()
            },
            containerColor = Paper.card,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    "Показать, как всё устроено?",
                    style = Txt.title.copy(fontSize = 20.sp)
                )
            },
            text = {
                Text(
                    "Короткая экскурсия по разделам и демо-задания. Займёт минуту.",
                    style = Txt.bodySoft.copy(lineHeight = 17.sp)
                )
            },
            confirmButton = {
                Text(
                    "Показать",
                    style = Txt.body.copy(fontWeight = FontWeight.Black, color = Paper.green),
                    modifier = Modifier
                        .clickable {
                            offer = false
                            state.push(Screen.Tutorial)
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            },
            dismissButton = {
                Text(
                    "Я разберусь",
                    style = Txt.body.copy(fontWeight = FontWeight.Bold, color = Paper.muted),
                    modifier = Modifier
                        .clickable {
                            offer = false
                            state.markTutorialSeen()
                        }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        )
    }
}

@Composable
private fun SectionRow(
    title: String,
    subtitle: String,
    @DrawableRes image: Int,
    badge: String,
    badgeBg: Color,
    badgeFg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1083f / 456f)
            .clip(shape)
            .clickable(onClick = onClick)
    ) {
        Image(
            painter = painterResource(image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.56f)
                .padding(start = 15.dp, end = 3.dp, top = 12.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Pill(badge, badgeBg, badgeFg)
            Spacer(Modifier.height(6.dp))
            Text(
                title,
                style = Txt.title.copy(fontSize = 17.sp, lineHeight = 20.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                subtitle,
                style = Txt.small.copy(
                    fontSize = 10.5.sp,
                    lineHeight = 14.sp,
                    color = Paper.ink2
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TasksScreen(state: AppState) {
    var filter by remember { mutableIntStateOf(0) }
    val labels = listOf("Все", "Новые", "В процессе", "Ожидают")
    val statuses = listOf(null, TaskStatus.NEW, TaskStatus.PROGRESS, TaskStatus.WAIT)

    ScreenColumn {
        TopBar(
            title = "Задания",
            onBack = { state.back() },
            trailing = {
                RoundBtn(Icons.Filled.DateRange, { state.push(Screen.Day) })
            }
        )
        Image(
            painter = painterResource(R.drawable.tasks_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(288f / 168f)
                .clip(RoundedCornerShape(18.dp))
        )
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Мои задания", style = Txt.section)
            Spacer(Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(9.dp))
                    .clickable { filter = (filter + 1) % labels.size }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    labels[filter],
                    style = Txt.small.copy(color = Paper.ink2, fontWeight = FontWeight.ExtraBold)
                )
                Icon(
                    Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = Paper.ink2,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Content.tasks
            .filter { statuses[filter] == null || it.status == statuses[filter] }
            .forEach { task ->
                TaskRow(task) { state.push(Screen.Lesson(task.id)) }
                Spacer(Modifier.height(8.dp))
            }
        Spacer(Modifier.height(3.dp))
        MotivationCard()
    }
}

@Composable
private fun TaskRow(task: TaskItem, onClick: () -> Unit) {
    PaperCard(
        modifier = Modifier.fillMaxWidth().height(70.dp),
        padding = PaddingValues(horizontal = 9.dp, vertical = 8.dp),
        onClick = onClick
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(task.icon),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.subject,
                    style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.5.sp),
                    maxLines = 1
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    task.topic,
                    style = Txt.micro.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            StatusPill(task.status)
            Spacer(Modifier.width(5.dp))
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Paper.ink2,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun StatusPill(status: TaskStatus) {
    when (status) {
        TaskStatus.NEW -> Pill("Новое", Paper.sage, Color(0xFF55734D))
        TaskStatus.PROGRESS -> Pill("В процессе", Color(0xFFFAE3B1), Color(0xFF95671F))
        TaskStatus.WAIT -> Pill("Ожидает", Color(0xFFEEE5D8), Color(0xFF7F7160))
    }
}

@Composable
private fun MotivationCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Paper.amber)
            .padding(horizontal = 10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        Image(
            painter = painterResource(R.drawable.owl_avatar),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp))
        )
        Spacer(Modifier.width(8.dp))
        Column(Modifier.padding(bottom = 10.dp)) {
            Text("Пять минут в день", style = Txt.micro.copy(color = Paper.ink2, fontWeight = FontWeight.Black))
            Text("Этого хватит, чтобы не забыть.", style = Txt.micro.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun TopicLessonScreen(state: AppState, taskId: Int) {
    val task = Content.tasks.firstOrNull { it.id == taskId } ?: return
    val prompt = when (task.id) {
        2 -> "Прочитай сказку про лес. Кто главный герой и что с ним случилось?"
        else -> "Назови времена года по порядку. Чем осень отличается от лета?"
    }
    val taskContext = remember(task.id, state.grade) {
        TaskContext(
            id = "lesson-${task.id}",
            title = task.topic,
            subject = task.subject,
            prompt = prompt,
            grade = state.grade,
            hint = null
        )
    }
    LaunchedEffect(taskContext.id) { state.setTaskContext(taskContext) }
    DisposableEffect(taskContext.id) {
        onDispose { state.clearActiveTask(taskContext.id) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        TopBar(
            title = task.topic,
            onBack = { state.back() },
            trailing = { StatusPill(task.status) }
        )
        Spacer(Modifier.height(16.dp))
        PaperCard(Modifier.fillMaxWidth(), padding = PaddingValues(14.dp)) {
            Text("ЗАДАНИЕ", style = Txt.caps)
            Spacer(Modifier.height(6.dp))
            Text(
                prompt,
                style = Txt.body.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 18.sp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Разбор этого задания появится в следующем обновлении. Пока можно обсудить тему с Совёнком.",
            style = Txt.small.copy(color = Paper.ink2, lineHeight = 16.sp)
        )
        Spacer(Modifier.height(14.dp))
        PrimaryButton("Спросить Совёнка") { state.openHelper() }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
fun LessonScreen(state: AppState, taskId: Int = 1) {
    if (taskId != 1) {
        TopicLessonScreen(state, taskId)
        return
    }
    var answer by remember { mutableStateOf("") }
    var hint by remember { mutableStateOf(false) }
    var solved by remember { mutableStateOf(false) }
    val taskContext = remember {
        TaskContext(
            id = "lesson-addition",
            title = "Сложение и вычитание",
            subject = "Математика",
            prompt = "У Алисы было 7 яблок. Мама дала ещё 5. Сколько яблок стало?",
            grade = state.grade,
            hint = "Сначала добери до десяти: 7 + 3 = 10. Осталось прибавить 2."
        )
    }
    LaunchedEffect(taskContext.id) { state.setTaskContext(taskContext) }
    DisposableEffect(taskContext.id) {
        onDispose { state.clearActiveTask(taskContext.id) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        TopBar(
            title = "Сложение и вычитание",
            onBack = { state.back() },
            trailing = { Pill("3 / 8", Color(0xFFF2E8D6), Color(0xFF7B6A55)) }
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(CircleShape)
                .background(Color(0xFFEEE0C8))
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.37f)
                    .clip(CircleShape)
                    .background(Paper.gold)
            )
        }
        Spacer(Modifier.height(11.dp))

        PaperCard(Modifier.fillMaxWidth(), padding = PaddingValues(12.dp)) {
            Text("ЗАДАЧА", style = Txt.caps)
            Spacer(Modifier.height(5.dp))
            Text(
                "У Алисы было 7 яблок. Мама дала ещё 5. Сколько яблок стало?",
                style = Txt.body.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 17.sp)
            )
            Spacer(Modifier.height(9.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                repeat(7) {
                    Apple(false)
                    Spacer(Modifier.width(1.5.dp))
                }
                Spacer(Modifier.width(2.dp))
                Text("+", style = Txt.small.copy(color = Paper.ink2, fontWeight = FontWeight.Black))
                Spacer(Modifier.width(2.dp))
                repeat(5) {
                    Apple(true)
                    Spacer(Modifier.width(1.5.dp))
                }
            }
        }
        Spacer(Modifier.height(9.dp))

        Box(
            Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Paper.card)
                .border(1.5.dp, Paper.line, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                answer.ifEmpty { "?" },
                style = Txt.title.copy(
                    fontSize = 30.sp,
                    letterSpacing = 1.sp,
                    color = if (answer.isEmpty()) Color(0xFFCBB99D) else Paper.ink
                )
            )
        }
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Paper.hintBg)
                .border(1.5.dp, Color(0xFFE2CEAC), RoundedCornerShape(12.dp))
                .clickable { hint = !hint }
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OwlImage(Modifier.size(20.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                if (hint) "Подсказка открыта" else "Подсказка от Совы",
                style = Txt.micro.copy(
                    fontSize = 10.5.sp,
                    color = Color(0xFF8B6A3A),
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
        if (hint) {
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Paper.sage)
                    .border(1.dp, Color(0xFFDBE7D2), RoundedCornerShape(12.dp))
                    .padding(10.dp)
            ) {
                Text(
                    "Сначала добери до десяти: 7 + 3 = 10. Осталось прибавить 2.",
                    style = Txt.small.copy(color = Color(0xFF4C6449), lineHeight = 15.sp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))

        val rows = listOf(listOf("1", "2", "3"), listOf("4", "5", "6"), listOf("7", "8", "9"))
        rows.forEach { keys ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                keys.forEach { key ->
                    Key(key) { if (answer.length < 3) answer += key }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Key("←", small = true) { answer = answer.dropLast(1) }
            Key("0") { if (answer.length < 3) answer += "0" }
            Key("Сброс", small = true) { answer = "" }
        }
        Spacer(Modifier.height(10.dp))
        PrimaryButton("Проверить ответ") {
            if (answer == "12") {
                state.addStars(1)
                solved = true
            } else {
                state.push(Screen.Mistake(answer.ifBlank { "—" }))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Прогресс сохранится — можно вернуться позже",
            style = Txt.micro,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.height(70.dp))
    }

    if (solved) {
        AlertDialog(
            onDismissRequest = { solved = false },
            containerColor = Paper.card,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Верно!", style = Txt.title.copy(fontSize = 20.sp)) },
            text = {
                Column {
                    Text(
                        "7 + 5 = 12",
                        style = Txt.title.copy(fontSize = 24.sp, color = Paper.green)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("+1 звезда за задание без ошибки.", style = Txt.small)
                }
            },
            confirmButton = {
                PrimaryButton("Дальше", Modifier.width(140.dp)) {
                    solved = false
                    state.push(Screen.Quiz)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    solved = false
                    state.root(Screen.Home)
                }) {
                    Text("На главную", style = Txt.small.copy(color = Paper.muted))
                }
            }
        )
    }
}

@Composable
private fun RowScope.Key(label: String, small: Boolean = false, onClick: () -> Unit) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .weight(1f)
            .height(42.dp)
            .clip(shape)
            .background(Paper.card)
            .border(1.dp, Paper.line2, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            style = Txt.body.copy(
                fontWeight = FontWeight.Black,
                fontSize = if (small) 12.5.sp else 17.sp,
                color = if (small) Paper.muted else Paper.ink
            )
        )
    }
}

@Composable
fun QuizScreen(state: AppState) {
    var index by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    var score by remember { mutableIntStateOf(0) }
    val question = Content.quiz[index]
    val last = Content.quiz.lastIndex
    val taskContext = remember(question.text, state.grade) {
        TaskContext(
            id = "quiz-${question.text.hashCode()}",
            title = "Викторина",
            subject = "Викторина",
            prompt = question.text,
            grade = state.grade
        )
    }
    LaunchedEffect(taskContext.id) { state.setTaskContext(taskContext) }
    DisposableEffect(taskContext.id) {
        onDispose { state.clearActiveTask(taskContext.id) }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        TopBar(
            title = "Викторина",
            onBack = { state.back() },
            trailing = { StarPill(state.stars) }
        )
        Spacer(Modifier.height(2.dp))
        Dots(Content.quiz.size, index, Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(12.dp))
        Text(
            question.text,
            style = Txt.screen.copy(fontSize = 15.sp, lineHeight = 19.sp),
            modifier = Modifier.padding(horizontal = 1.dp)
        )
        Spacer(Modifier.height(12.dp))
        question.options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                rowOptions.forEachIndexed { columnIndex, option ->
                    val optionIndex = rowIndex * 2 + columnIndex
                    QuizOption(
                        letter = listOf("А", "Б", "В", "Г")[optionIndex],
                        text = option,
                        selected = selected == optionIndex,
                        checked = checked,
                        correct = optionIndex == question.correct,
                        modifier = Modifier.weight(1f)
                    ) { if (!checked) selected = optionIndex }
                }
            }
            Spacer(Modifier.height(7.dp))
        }
        Spacer(Modifier.height(4.dp))
        GreenButton(
            text = when {
                !checked -> "Ответить"
                index < last -> "Дальше"
                else -> "Завершить"
            },
            enabled = selected >= 0
        ) {
            if (!checked) {
                checked = true
                if (selected == question.correct) score++
            } else if (index < last) {
                index++
                selected = -1
                checked = false
            } else {
                state.addStars(score * 2)
                state.replace(Screen.QuizResult(score, Content.quiz.size))
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Ошибка не отнимает звёзды — только подсказку.",
            style = Txt.micro,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(70.dp))
    }
}

@Composable
private fun QuizOption(
    letter: String,
    text: String,
    selected: Boolean,
    checked: Boolean,
    correct: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    val showCorrect = checked && correct
    val showWrong = checked && selected && !correct
    val border = when {
        showCorrect -> Paper.green
        showWrong -> Color(0xFFCF8F76)
        selected -> Paper.green
        else -> Paper.line
    }
    val bg = when {
        showCorrect -> Color(0xFFE9F2E3)
        showWrong -> Color(0xFFFAEEE7)
        selected -> Color(0xFFEEF4E9)
        else -> Paper.card
    }
    val badge = when {
        showWrong -> Paper.clay
        showCorrect || selected -> Paper.green
        else -> Color(0xFFF6ECD9)
    }
    Row(
        modifier = modifier
            .height(50.dp)
            .clip(shape)
            .background(bg)
            .border(1.5.dp, border, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(21.dp)
                .clip(CircleShape)
                .background(badge),
            contentAlignment = Alignment.Center
        ) {
            if (showCorrect) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            } else {
                Text(
                    letter,
                    style = Txt.micro.copy(
                        fontSize = 10.sp,
                        color = if (selected) Color.White else Color(0xFF8B7A64),
                        fontWeight = FontWeight.Black
                    )
                )
            }
        }
        Spacer(Modifier.width(7.dp))
        Text(
            text,
            style = Txt.body.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp,
                lineHeight = 13.sp
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun QuizResultScreen(state: AppState, score: Int, total: Int) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Image(
            painter = painterResource(R.drawable.quiz_art),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(301f / 304f)
                .clip(RoundedCornerShape(22.dp))
        )
        Spacer(Modifier.height(10.dp))
        PaperCard(
            modifier = Modifier.fillMaxWidth(),
            color = Color(0xFFFFF9EB),
            padding = PaddingValues(vertical = 14.dp),
            borderColor = Paper.line2
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = Paper.gold,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("+${score * 2}", style = Txt.title.copy(fontSize = 26.sp))
            }
            Spacer(Modifier.height(5.dp))
            Text(
                "Правильных ответов: $score из $total",
                style = Txt.small.copy(color = Color(0xFF6D5B45)),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton("К следующей викторине") { state.replace(Screen.Quiz) }
        Spacer(Modifier.height(8.dp))
        GhostButton("На главную", Modifier.fillMaxWidth()) { state.root(Screen.Home) }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
fun MaterialsScreen(state: AppState) {
    var filter by remember { mutableStateOf("all") }
    val filters = listOf("all" to "Все", "lesson" to "Уроки", "book" to "Книги", "fun" to "Развивающее")
    val visible = Content.materials.filter { filter == "all" || it.kind == filter }

    ScreenColumn {
        TopBar(
            title = "Материалы",
            onBack = { state.back() },
            trailing = { RoundBtn(Icons.Filled.Search, { state.toast = "Поиск появится в следующей версии" }) }
        )
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            filters.forEach { (key, label) ->
                val active = filter == key
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(if (active) Paper.dark else Color(0xFFF7ECD9))
                        .clickable { filter = key }
                        .padding(horizontal = 13.dp, vertical = 8.dp)
                ) {
                    Text(
                        label,
                        style = Txt.micro.copy(
                            fontSize = 10.5.sp,
                            color = if (active) Color.White else Color(0xFF7B6A55),
                            fontWeight = FontWeight.ExtraBold
                        )
                    )
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        visible.forEach { item ->
            PaperCard(
                modifier = Modifier.fillMaxWidth().height(73.dp),
                padding = PaddingValues(horizontal = 9.dp, vertical = 7.dp),
                onClick = { state.toast = "«${item.title}» откроется в следующей версии" }
            ) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(item.image),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(width = 85.dp, height = 59.dp)
                            .clip(RoundedCornerShape(13.dp))
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            item.title,
                            style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.5.sp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(item.meta, style = Txt.micro.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold))
                    }
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Paper.ink2,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(2.dp))
        Image(
            painter = painterResource(R.drawable.footer_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(RoundedCornerShape(15.dp))
        )
    }
}

@Composable
fun ChatScreen(state: AppState) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }

    fun send() {
        val text = input.trim()
        if (text.isEmpty() || state.chatLoading) return
        input = ""
        scope.launch { state.sendChatMessage(text) }
    }

    LaunchedEffect(state.messages.size, state.chatLoading) {
        val count = state.messages.size + if (state.chatLoading) 1 else 0
        if (count > 0) {
            listState.animateScrollToItem(count - 1)
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TopBar(
                title = "Спроси Сову",
                modifier = Modifier.weight(1f),
                trailing = { RoundBtn(Icons.Filled.MoreVert, {}) }
            )
        }
        if (state.chatOffline) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Paper.amber)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    "Нет связи с Совёнком — отвечаю офлайн",
                    style = Txt.micro.copy(
                        color = Color(0xFF6D4A12),
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            state = listState,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(state.messages.size) { index ->
                ChatRow(state.messages[index])
            }
            if (state.chatLoading) {
                item { ChatTypingRow() }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .height(48.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Paper.paper)
                .border(1.dp, Paper.line2, RoundedCornerShape(18.dp))
                .padding(start = 12.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BasicTextField(
                value = input,
                onValueChange = { if (it.length <= 300) input = it },
                singleLine = true,
                textStyle = Txt.body.copy(fontSize = 11.5.sp, color = Paper.ink),
                cursorBrush = SolidColor(Paper.green),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { send() }),
                modifier = Modifier.weight(1f),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (input.isEmpty()) {
                            Text("Написать сообщение…", style = Txt.micro.copy(fontSize = 11.sp))
                        }
                        inner()
                    }
                }
            )
            Box(
                Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (state.chatLoading) Paper.line2 else Paper.gold)
                    .clickable(enabled = !state.chatLoading) { send() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Send,
                    contentDescription = null,
                    tint = Color(0xFF4A3420),
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@Composable
private fun ChatRow(message: ChatMessage) {
    if (message.fromUser) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                Modifier
                    .widthIn(max = 268.dp)
                    .clip(RoundedCornerShape(16.dp, 16.dp, 5.dp, 16.dp))
                    .background(Color(0xFFF6C75D))
                    .padding(10.dp)
            ) {
                Text(message.text, style = Txt.body.copy(fontSize = 11.5.sp, lineHeight = 15.sp))
            }
        }
    } else {
        Row(verticalAlignment = Alignment.Top) {
            AssistantOwl(Modifier.size(34.dp))
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .widthIn(max = 268.dp)
                    .clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp))
                    .background(Paper.card)
                    .border(1.dp, Paper.line2, RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp))
                    .padding(10.dp)
            ) {
                Text(message.text, style = Txt.body.copy(fontSize = 11.5.sp, lineHeight = 15.sp))
            }
        }
    }
}

@Composable
private fun ChatTypingRow() {
    Row(verticalAlignment = Alignment.Top) {
        AssistantOwl(Modifier.size(34.dp))
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp))
                .background(Paper.card)
                .border(1.dp, Paper.line2, RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp))
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Text(
                "Совёнок думает…",
                style = Txt.small.copy(fontSize = 10.5.sp, color = Paper.muted)
            )
        }
    }
}
