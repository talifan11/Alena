package com.talifan11.sovenok.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.R
import com.talifan11.sovenok.data.AwardItem
import com.talifan11.sovenok.data.Content
import com.talifan11.sovenok.data.TaskContext
import com.talifan11.sovenok.state.AppState
import com.talifan11.sovenok.state.Screen
import kotlinx.coroutines.launch

@Composable
fun AchievementsScreen(state: AppState) {
    ScreenColumn {
        TopBar(
            title = "Достижения",
            trailing = { RoundBtn(Icons.Filled.Star, { state.toast = "9 наград — так держать" }) }
        )
        ProfileHeader(state)
        Spacer(Modifier.height(10.dp))
        SectionHead("Мои награды")
        Spacer(Modifier.height(8.dp))
        AwardGrid()
        Spacer(Modifier.height(10.dp))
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
private fun ProfileHeader(state: AppState) {
    PaperCard(Modifier.fillMaxWidth(), padding = PaddingValues(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.profile_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(64.dp).clip(RoundedCornerShape(16.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    state.name,
                    style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 15.sp)
                )
                Text(
                    "${state.grade} класс · 12 уровень",
                    style = Txt.micro.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                )
                Spacer(Modifier.height(6.dp))
                Meter(0.71f, Modifier.fillMaxWidth())
                Spacer(Modifier.height(3.dp))
                Row {
                    Text("640 XP", style = Txt.micro.copy(fontSize = 9.sp))
                    Spacer(Modifier.weight(1f))
                    Text("260 XP до 13", style = Txt.micro.copy(fontSize = 9.sp))
                }
            }
        }
    }
}

@Composable
private fun AwardGrid() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Content.awards.take(3).forEach { award ->
                AwardCell(award, Modifier.weight(1f))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Content.awards.drop(3).forEach { award ->
                AwardCell(award, Modifier.weight(1f))
            }
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun AwardCell(award: AwardItem, modifier: Modifier = Modifier) {
    PaperCard(
        modifier = modifier.height(82.dp),
        radius = 15.dp,
        padding = PaddingValues(4.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(award.image),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(width = 54.dp, height = 46.dp)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                award.name,
                style = Txt.micro.copy(fontSize = 9.sp, color = Paper.ink2, fontWeight = FontWeight.Black),
                maxLines = 1
            )
        }
    }
}

@Composable
fun ProfileScreen(state: AppState) {
    ScreenColumn {
        TopBar(
            title = "Профиль",
            trailing = { RoundBtn(Icons.Filled.MoreVert, { state.push(Screen.Settings) }) }
        )
        ProfileHeader(state)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            StatTile("5", "дней подряд", Modifier.weight(1f))
            StatTile(state.stars.toString(), "звёзд", Modifier.weight(1f))
            StatTile("9", "наград", Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        SectionHead("Мои награды", "Все 5 →") { state.push(Screen.Achievements) }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Content.awards.take(4).forEach { award ->
                AwardMini(award, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(12.dp))
        NavRow("Моя неделя", Icons.Filled.DateRange) { state.push(Screen.Day) }
        Spacer(Modifier.height(6.dp))
        NavRow("Родительский доступ", Icons.Filled.Lock) { state.push(Screen.Report) }
        Spacer(Modifier.height(6.dp))
        NavRow("Отчёт для родителей", Icons.Filled.Star) { state.push(Screen.Report) }
        Spacer(Modifier.height(6.dp))
        NavRow("Настройки", Icons.Filled.Settings) { state.push(Screen.Settings) }
        Spacer(Modifier.height(6.dp))
        NavRow("Лавка Совы", Icons.Filled.ShoppingCart) { state.push(Screen.Shop) }
        Spacer(Modifier.height(10.dp))
        Image(
            painter = painterResource(R.drawable.footer_banner),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(62.dp)
                .clip(RoundedCornerShape(14.dp))
        )
    }
}

@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    PaperCard(
        modifier = modifier.height(58.dp),
        radius = 15.dp,
        padding = PaddingValues(4.dp)
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(value, style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 15.sp))
            Text(
                label,
                style = Txt.micro.copy(fontSize = 8.5.sp, lineHeight = 10.sp),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AwardMini(award: AwardItem, modifier: Modifier = Modifier) {
    PaperCard(
        modifier = modifier.height(62.dp),
        radius = 14.dp,
        padding = PaddingValues(3.dp)
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(award.image),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(34.dp)
            )
            Text(
                award.name,
                style = Txt.micro.copy(fontSize = 8.sp, color = Paper.ink2, fontWeight = FontWeight.Black),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NavRow(title: String, icon: ImageVector, onClick: () -> Unit) {
    PaperCard(
        modifier = Modifier.fillMaxWidth().height(43.dp),
        radius = 14.dp,
        padding = PaddingValues(horizontal = 11.dp),
        onClick = onClick
    ) {
        Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Paper.muted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(9.dp))
            Text(
                title,
                style = Txt.body.copy(fontWeight = FontWeight.ExtraBold, fontSize = 11.5.sp)
            )
            Spacer(Modifier.weight(1f))
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFB3A48E),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun DayScreen(state: AppState) {
    val days = listOf(
        "Пн" to "30", "Вт" to "1", "Ср" to "2", "Чт" to "3",
        "Пт" to "4", "Сб" to "5", "Вс" to "6"
    )
    ScreenColumn {
        TopBar(
            title = "Мой день",
            onBack = { state.back() },
            trailing = { RoundBtn(Icons.Filled.DateRange, { state.toast = "Календарь — в следующей версии" }) }
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            days.forEachIndexed { index, pair ->
                DayCell(pair.second, pair.first, index == 2, index < 2, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(11.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFEAF0E1))
                .border(1.dp, Color(0xFFD9E3CD), RoundedCornerShape(16.dp))
                .padding(horizontal = 11.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(30.dp).clip(RoundedCornerShape(10.dp)).background(Paper.card),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color(0xFFB5762C),
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column {
                Text(
                    "5 дней подряд",
                    style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 11.5.sp, color = Color(0xFF3F5A3F))
                )
                Text(
                    "Ещё 10 минут сегодня — и будет неделя.",
                    style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF6C8467), fontWeight = FontWeight.Bold)
                )
            }
        }
        Spacer(Modifier.height(13.dp))
        SectionHead("Сегодня", "40 минут")
        Spacer(Modifier.height(7.dp))
        TimelineRow("09:00", "Математика", "Сложение до 20 · 8 заданий", "Готово", 0) {
            state.push(Screen.Lesson())
        }
        Spacer(Modifier.height(7.dp))
        TimelineRow("15:30", "Чтение", "Сказка про лес · глава 2", "Сейчас", 1) {
            state.push(Screen.Lesson())
        }
        Spacer(Modifier.height(7.dp))
        TimelineRow("18:00", "Окружающий мир", "Времена года · 5 заданий", "Дальше", 2) {
            state.push(Screen.Lesson())
        }
        Spacer(Modifier.height(9.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Paper.amber)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.owl_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(9.dp))
            Column {
                Text(
                    "Сова напомнит в 15:20",
                    style = Txt.micro.copy(fontSize = 10.5.sp, color = Paper.ink2, fontWeight = FontWeight.Black)
                )
                Text(
                    "Тихим пушем, без звука — чтобы не отвлекать.",
                    style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF6B5A42), fontWeight = FontWeight.Bold)
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        PaperCard(Modifier.fillMaxWidth(), radius = 14.dp, padding = PaddingValues(11.dp)) {
            Text("ЗАВТРА", style = Txt.caps.copy(fontSize = 8.5.sp))
            Spacer(Modifier.height(4.dp))
            Row {
                Text("Чтение · глава 3", style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF6B5A42)))
                Spacer(Modifier.weight(1f))
                Text("15:30", style = Txt.micro.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black))
            }
            Spacer(Modifier.height(3.dp))
            Row {
                Text("Окружающий мир · тест", style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF6B5A42)))
                Spacer(Modifier.weight(1f))
                Text("18:00", style = Txt.micro.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Black))
            }
        }
    }
}

@Composable
private fun DayCell(
    number: String,
    label: String,
    today: Boolean,
    done: Boolean,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .height(52.dp)
            .clip(shape)
            .background(if (today) Paper.dark else Paper.card.copy(alpha = 0.8f))
            .border(1.dp, if (today) Paper.dark else Paper.line2, shape),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            number,
            style = Txt.micro.copy(
                fontSize = 11.5.sp,
                color = if (today) Color.White else Paper.ink2,
                fontWeight = FontWeight.Black
            )
        )
        Text(
            label,
            style = Txt.micro.copy(
                fontSize = 8.5.sp,
                color = if (today) Color(0xFFCBB89E) else Paper.muted2,
                fontWeight = FontWeight.Bold
            )
        )
        Spacer(Modifier.height(2.dp))
        Box(
            Modifier
                .size(4.dp)
                .clip(CircleShape)
                .background(
                    when {
                        today -> Paper.gold
                        done -> Paper.moss
                        else -> Color.Transparent
                    }
                )
        )
    }
}

@Composable
private fun TimelineRow(
    time: String,
    title: String,
    subtitle: String,
    badge: String,
    status: Int,
    onClick: () -> Unit
) {
    val bg = if (status == 1) Color(0xFFFFF6E2) else Paper.card
    val border = if (status == 1) Color(0xFFF0DCB2) else Paper.line2
    PaperCard(
        modifier = Modifier.fillMaxWidth(),
        color = bg,
        borderColor = border,
        radius = 14.dp,
        padding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
        onClick = onClick
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                time,
                style = Txt.micro.copy(fontSize = 10.sp, fontWeight = FontWeight.Black),
                modifier = Modifier.width(34.dp)
            )
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(
                        when (status) {
                            0 -> Paper.moss
                            1 -> Paper.gold
                            else -> Color(0xFFE0D3BD)
                        }
                    )
            )
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 11.5.sp),
                    maxLines = 1
                )
                Text(
                    subtitle,
                    style = Txt.micro.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Pill(
                badge,
                when (status) {
                    0 -> Color(0xFFE6EEDD)
                    1 -> Color(0xFFF8DDAB)
                    else -> Color(0xFFF2E8D6)
                },
                when (status) {
                    0 -> Color(0xFF5B7A52)
                    1 -> Color(0xFF8F5D16)
                    else -> Color(0xFF7B6A55)
                }
            )
        }
    }
}

@Composable
fun MistakeScreen(state: AppState, answer: String) {
    var picked by remember { mutableIntStateOf(-1) }
    val taskContext = remember(answer, state.grade) {
        TaskContext(
            id = "mistake-$answer",
            title = "Разбор ошибки",
            subject = "Математика",
            prompt = "В задаче «7 + 5» получился ответ $answer, а верный — 12. Помоги разобраться, где ошибка.",
            grade = state.grade,
            hint = "Сначала добери до десяти: 7 + 3 = 10, осталось прибавить 2."
        )
    }
    LaunchedEffect(taskContext.id) { state.setTaskContext(taskContext) }
    DisposableEffect(taskContext.id) {
        onDispose { state.clearActiveTask(taskContext.id) }
    }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            TopBar(title = "Разбор ошибки", onBack = { state.back() })
            Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                AnswerCard("ТВОЙ ОТВЕТ", answer, false, Modifier.weight(1f))
                AnswerCard("ВЕРНО", "12", true, Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.Top) {
                OwlImage(Modifier.size(32.dp))
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp, 14.dp, 14.dp, 5.dp))
                        .background(Paper.card)
                        .border(1.dp, Paper.line2, RoundedCornerShape(14.dp, 14.dp, 14.dp, 5.dp))
                        .padding(10.dp)
                ) {
                    Text(
                        "Почти! Ты прибавил 4 вместо 5. Давай по шагам — такую задачу больше не перепутаешь.",
                        style = Txt.small.copy(color = Paper.ink2, lineHeight = 15.sp)
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Content.steps.forEachIndexed { index, step ->
                PaperCard(
                    modifier = Modifier.fillMaxWidth(),
                    radius = 13.dp,
                    padding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF6E7C8)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                (index + 1).toString(),
                                style = Txt.micro.copy(
                                    fontSize = 10.sp,
                                    color = Color(0xFF8A6A2F),
                                    fontWeight = FontWeight.Black
                                )
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                step.first,
                                style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                            )
                            Text(step.second, style = Txt.micro.copy(fontSize = 9.sp))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                "Похожая задача вернётся через 2 дня — проверим, что запомнилось.",
                style = Txt.micro.copy(fontSize = 9.5.sp, color = Paper.muted2),
                modifier = Modifier.padding(horizontal = 3.dp)
            )
            Spacer(Modifier.height(10.dp))
            PaperCard(Modifier.fillMaxWidth(), radius = 14.dp, padding = PaddingValues(10.dp)) {
                Text("ПРОВЕРЬ СЕБЯ", style = Txt.caps.copy(fontSize = 8.5.sp))
                Spacer(Modifier.height(3.dp))
                Text("Сколько будет 8 + 6?", style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.sp))
                Spacer(Modifier.height(7.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("13", "14", "15").forEachIndexed { index, value ->
                        val chosen = picked == index
                        val correct = value == "14"
                        val border = when {
                            !chosen -> Paper.line
                            correct -> Paper.green
                            else -> Paper.clay
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    when {
                                        !chosen -> Paper.card
                                        correct -> Paper.sage
                                        else -> Paper.clayBg
                                    }
                                )
                                .border(1.5.dp, border, RoundedCornerShape(10.dp))
                                .clickable { picked = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                value,
                                style = Txt.body.copy(
                                    fontWeight = FontWeight.Black,
                                    fontSize = 11.5.sp,
                                    color = if (chosen && !correct) Paper.clay else Paper.ink
                                )
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            GreenButton("Понятно", Modifier.fillMaxWidth()) { state.back() }
            Spacer(Modifier.height(7.dp))
            GhostButton("Спросить Сову", Modifier.fillMaxWidth()) { state.openHelper() }
        }
    }
}

@Composable
private fun AnswerCard(
    label: String,
    value: String,
    correct: Boolean,
    modifier: Modifier = Modifier
) {
    val bg = if (correct) Paper.sage else Paper.clayBg
    val border = if (correct) Color(0xFFCFE0C4) else Color(0xFFEED4C7)
    PaperCard(
        modifier = modifier,
        color = bg,
        borderColor = border,
        radius = 14.dp,
        padding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, style = Txt.caps.copy(fontSize = 8.5.sp, color = Paper.muted2))
        Spacer(Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                value,
                style = Txt.title.copy(
                    fontSize = 21.sp,
                    color = if (correct) Color(0xFF41603F) else Color(0xFF9C4A30)
                )
            )
            Spacer(Modifier.width(5.dp))
            Icon(
                if (correct) Icons.Filled.Check else Icons.Filled.Close,
                contentDescription = null,
                tint = if (correct) Color(0xFF41603F) else Color(0xFF9C4A30),
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
fun ReportScreen(state: AppState) {
    val values = listOf(0.25f, 0.45f, 0.92f, 0.72f, 0.52f, 0.16f, 0.32f)
    val labels = listOf("пн", "вт", "ср", "чт", "пт", "сб", "вс")

    ScreenColumn {
        TopBar(
            title = "Отчёт",
            onBack = { state.back() },
            trailing = { RoundBtn(Icons.Filled.Lock, { state.toast = "Отчёт защищён PIN-кодом" }) }
        )
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(13.dp))
                .background(Color(0xFFFFF9ED))
                .border(1.dp, Color(0xFFEFE2CD), RoundedCornerShape(13.dp))
                .padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.owl_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(28.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Text(state.name, style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 11.5.sp))
            Text(
                " · ${state.grade} класс",
                style = Txt.micro.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
            )
            Spacer(Modifier.weight(1f))
            Pill("неделя 12", Paper.sage, Color(0xFF4F6F52))
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
            StatTile("84", "минуты", Modifier.weight(1f))
            StatTile("12", "заданий", Modifier.weight(1f))
            StatTile("78%", "с первого раза", Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        PaperCard(Modifier.fillMaxWidth(), radius = 15.dp, padding = PaddingValues(11.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text("Занятия по дням", style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 11.sp))
                Spacer(Modifier.weight(1f))
                Text("ср — самый длинный", style = Txt.micro.copy(fontSize = 9.sp))
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth().height(64.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                values.forEachIndexed { index, value ->
                    Column(
                        Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth(0.68f)
                                .height((46f * value).dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(if (index == 2) Paper.gold else Color(0xFFEFE0C5))
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(labels[index], style = Txt.micro.copy(fontSize = 7.5.sp))
                    }
                }
            }
        }
        Spacer(Modifier.height(11.dp))
        SectionHead("Что подтянуть", "Все темы")
        Spacer(Modifier.height(8.dp))
        TopicRow("Сложение", 82, true)
        Spacer(Modifier.height(7.dp))
        TopicRow("Вычитание", 54, false)
        Spacer(Modifier.height(7.dp))
        TopicRow("Чтение", 71, null)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            StrengthChip("Сложение — сильно")
            StrengthChip("Внимание — сильно")
        }
        Spacer(Modifier.height(5.dp))
        Row {
            StrengthChip("Память — растёт")
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Paper.amber)
                .padding(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Image(
                painter = painterResource(R.drawable.owl_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(30.dp).clip(RoundedCornerShape(9.dp))
            )
            Spacer(Modifier.width(9.dp))
            Column {
                Text("Совет", style = Txt.micro.copy(color = Paper.ink2, fontWeight = FontWeight.Black))
                Text(
                    "Вычитание проседает после 18:00. Десять минут утром дадут больше, чем полчаса вечером.",
                    style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF6B5A42), lineHeight = 13.sp)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        GhostButton("Отправить на почту", Modifier.fillMaxWidth()) {
            state.toast = "Отчёт отправлен на почту родителя"
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Приходит по воскресеньям в 19:00",
            style = Txt.micro,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TopicRow(title: String, value: Int, good: Boolean?) {
    Column {
        Row(Modifier.fillMaxWidth()) {
            Text(
                title,
                style = Txt.micro.copy(fontSize = 10.5.sp, color = Paper.ink, fontWeight = FontWeight.Black)
            )
            Spacer(Modifier.weight(1f))
            Text("$value%", style = Txt.micro.copy(fontSize = 10.sp, fontWeight = FontWeight.ExtraBold))
        }
        Spacer(Modifier.height(4.dp))
        Meter(
            progress = value / 100f,
            modifier = Modifier.fillMaxWidth(),
            brush = when (good) {
                true -> androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(Color(0xFF93B187), Color(0xFF56795A))
                )
                false -> androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(Color(0xFFD98D67), Color(0xFFB4553A))
                )
                else -> androidx.compose.ui.graphics.Brush.horizontalGradient(
                    listOf(Color(0xFFF4C04B), Color(0xFFEF9F24))
                )
            }
        )
    }
}

@Composable
private fun StrengthChip(text: String) {
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Paper.sage)
            .border(1.dp, Color(0xFFD8E5CD), RoundedCornerShape(8.dp))
            .padding(horizontal = 7.dp, vertical = 4.dp)
    ) {
        Text(
            text,
            style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF5B7A52), fontWeight = FontWeight.ExtraBold)
        )
    }
}

@Composable
fun SettingsScreen(state: AppState) {
    val scope = rememberCoroutineScope()

    ScreenColumn {
        TopBar(title = "Настройки", onBack = { state.back() })
        Text("ЗВУК И ВИД", style = Txt.caps.copy(fontSize = 9.sp))
        Spacer(Modifier.height(6.dp))
        SettingRow("Звуки", "клики, верно, ошибка") {
            SoftSwitch(state.sound) { state.updateSound(it) }
        }
        Spacer(Modifier.height(6.dp))
        SettingRow("Музыка", "только на экране наград") {
            SoftSwitch(state.music) { state.updateMusic(it) }
        }
        Spacer(Modifier.height(6.dp))
        SettingRow("Крупный шрифт", "на 2 pt больше во всех заданиях") {
            SoftSwitch(state.bigFont) { state.updateBigFont(it) }
        }
        Spacer(Modifier.height(12.dp))
        Text("НАПОМИНАНИЯ", style = Txt.caps.copy(fontSize = 9.sp))
        Spacer(Modifier.height(6.dp))
        SettingRow("Напоминать о занятиях", "будни, 19:00 · тихий пуш") {
            SoftSwitch(state.reminders) { state.updateReminders(it) }
        }
        Spacer(Modifier.height(12.dp))
        Text("РОДИТЕЛЬСКИЙ КОНТРОЛЬ", style = Txt.caps.copy(fontSize = 9.sp))
        Spacer(Modifier.height(6.dp))
        SettingRow("Экранное время", "после лимита — только чтение") {
            Text("40 мин", style = Txt.micro.copy(fontSize = 10.sp, fontWeight = FontWeight.Black))
        }
        Spacer(Modifier.height(6.dp))
        SettingRow("PIN-код", "нужен для отчёта и настроек") {
            Text("••••", style = Txt.micro.copy(fontSize = 10.sp, fontWeight = FontWeight.Black))
        }
        Spacer(Modifier.height(12.dp))
        Text("ПОМОЩЬ", style = Txt.caps.copy(fontSize = 9.sp))
        Spacer(Modifier.height(6.dp))
        SettingRow(
            title = "Как всё устроено",
            subtitle = "экскурсия по разделам и демо",
            onClick = { state.push(Screen.Tutorial) }
        ) {
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFB3A48E),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        Text("АККАУНТ", style = Txt.caps.copy(fontSize = 9.sp))
        Spacer(Modifier.height(6.dp))
        SettingRow("Профиль ребёнка", "имя, класс, аватар") {
            Icon(
                Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFB3A48E),
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        SettingRow(
            title = "Проверить обновление",
            subtitle = if (state.checking) "проверяю…" else "версия ${com.talifan11.sovenok.BuildConfig.VERSION_NAME}",
            onClick = { scope.launch { state.checkUpdates(true) } }
        ) {
            Icon(
                Icons.Filled.Refresh,
                contentDescription = null,
                tint = Paper.muted,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.height(6.dp))
        SettingRow("Выйти из аккаунта", warn = true, onClick = { state.logout() }) {}
        Spacer(Modifier.height(12.dp))
        Text(
            "Версия ${com.talifan11.sovenok.BuildConfig.VERSION_NAME} · работает офлайн",
            style = Txt.micro.copy(fontSize = 9.sp, color = Paper.muted2),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun SettingRow(
    title: String,
    subtitle: String? = null,
    warn: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    PaperCard(
        modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp),
        radius = 14.dp,
        padding = PaddingValues(horizontal = 11.dp, vertical = 9.dp),
        onClick = onClick
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    title,
                    style = Txt.body.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp,
                        color = if (warn) Paper.clay else Paper.ink
                    )
                )
                if (subtitle != null) {
                    Text(subtitle, style = Txt.micro.copy(fontSize = 9.sp))
                }
            }
            trailing()
        }
    }
}

private data class ShopItem(
    val id: Int,
    val title: String,
    val subtitle: String,
    val price: Int,
    @DrawableRes val icon: Int,
    val locked: Boolean = false
)

@Composable
fun ShopScreen(state: AppState) {
    val items = listOf(
        ShopItem(1, "Шляпа выпускника", "образ для Совы", 120, R.drawable.ic_cap),
        ShopItem(2, "Полосатый шарф", "зимняя коллекция", 90, R.drawable.ic_scarf),
        ShopItem(3, "Очки в звёздах", "образ для Совы", 150, R.drawable.ic_glasses),
        ShopItem(4, "Шапка-невидимка", "откроется в январе", 0, R.drawable.ic_cap, true)
    )

    ScreenColumn {
        TopBar(
            title = "Лавка Совы",
            onBack = { state.back() },
            trailing = { StarPill(state.stars) }
        )
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Paper.amber)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.owl_avatar),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(34.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(9.dp))
            Column {
                Text(
                    "Звёзды — только за учёбу",
                    style = Txt.micro.copy(color = Paper.ink2, fontWeight = FontWeight.Black, fontSize = 10.5.sp)
                )
                Text(
                    "Купить их нельзя. Образы остаются навсегда.",
                    style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF6B5A42), fontWeight = FontWeight.Bold)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        items.forEach { item ->
            ShopRow(item, state)
            Spacer(Modifier.height(7.dp))
        }
        Spacer(Modifier.height(3.dp))
        GhostButton("Ещё 6 образов", Modifier.fillMaxWidth()) {
            state.toast = "Следующие образы откроются в январе"
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Цены не меняются и не сгорают — можно копить спокойно.",
            style = Txt.micro.copy(fontSize = 9.sp, color = Paper.muted2),
            modifier = Modifier.padding(horizontal = 3.dp)
        )
        Spacer(Modifier.height(9.dp))
        PaperCard(Modifier.fillMaxWidth(), radius = 14.dp, padding = PaddingValues(10.dp)) {
            Text("КАК КОПИТЬ ЗВЁЗДЫ", style = Txt.caps.copy(fontSize = 8.5.sp))
            Spacer(Modifier.height(4.dp))
            EarnRow("Задание без ошибок", "+1")
            EarnRow("Викторина на пять из пяти", "+5")
            EarnRow("Неделя без пропусков", "+20")
        }
    }
}

@Composable
private fun ShopRow(item: ShopItem, state: AppState) {
    val owned = state.purchased.contains(item.id)
    PaperCard(
        modifier = Modifier.fillMaxWidth(),
        radius = 15.dp,
        padding = PaddingValues(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(Color(0xFFFFF3DC)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(item.icon),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    item.title,
                    style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 11.5.sp),
                    maxLines = 1
                )
                Text(item.subtitle, style = Txt.micro.copy(fontSize = 8.5.sp), maxLines = 1)
            }
            if (item.locked) {
                Pill("Скоро", Color(0xFFF2E8D6), Color(0xFF7B6A55))
            } else if (owned) {
                Pill("Куплено", Paper.sage, Color(0xFF5B7A52))
            } else {
                BuyButton(price = item.price) { state.buy(item.id, item.price) }
            }
        }
    }
}

@Composable
private fun BuyButton(price: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .height(29.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Paper.gold)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Star,
            contentDescription = null,
            tint = Color(0xFF3A2A12),
            modifier = Modifier.size(10.dp)
        )
        Spacer(Modifier.width(2.dp))
        Text(
            price.toString(),
            style = Txt.micro.copy(fontSize = 10.sp, color = Color(0xFF3A2A12), fontWeight = FontWeight.Black)
        )
    }
}

@Composable
private fun EarnRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
        Text(label, style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF6B5A42)))
        Spacer(Modifier.weight(1f))
        Text(
            value,
            style = Txt.micro.copy(fontSize = 9.5.sp, color = Color(0xFF8F5D16), fontWeight = FontWeight.Black)
        )
    }
}
