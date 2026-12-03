package com.talifan11.sovenok.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.R
import com.talifan11.sovenok.data.Content
import com.talifan11.sovenok.state.AppState

@Composable
fun MistakesScreen(state: AppState) {
    ScreenColumn {
        TopBar(title = "Работа над ошибками", onBack = { state.back() })
        PaperCard(
            modifier = Modifier.fillMaxWidth(),
            color = Paper.amber,
            borderColor = Color(0xFFF0D9A8)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_section_mistakes),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(62.dp).clip(RoundedCornerShape(18.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Разберём, где споткнулись",
                        style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 13.sp)
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "Похожие задания помогут закрепить тему — без зубрёжки.",
                        style = Txt.small.copy(color = Paper.ink2, lineHeight = 14.sp)
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SectionHead("Темы")
        Spacer(Modifier.height(8.dp))
        Content.mistakeTopics.forEach { topic ->
            PaperCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(11.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Paper.clayBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            topic.subject.take(1).uppercase(),
                            style = Txt.body.copy(fontWeight = FontWeight.Black, color = Color(0xFFA34E2E))
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            topic.subject.uppercase(),
                            style = Txt.micro.copy(fontSize = 8.5.sp, letterSpacing = 0.7.sp)
                        )
                        Text(
                            topic.topic,
                            style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                        )
                        Text(
                            "${topic.mistakes} ${plural(topic.mistakes, "ошибка", "ошибки", "ошибок")} · " +
                                "${topic.total} ${plural(topic.total, "задание", "задания", "заданий")}",
                            style = Txt.micro
                        )
                    }
                    Icon(
                        Icons.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Paper.ink2,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(4.dp))
        PrimaryButton("Начать тренировку") {
            state.toast = "Тренировка появится в следующем обновлении"
        }
    }
}

@Composable
fun MarathonScreen(state: AppState) {
    val active = Content.marathons.firstOrNull { it.active } ?: Content.marathons.first()
    ScreenColumn {
        TopBar(title = "Марафон", onBack = { state.back() })
        PaperCard(
            modifier = Modifier.fillMaxWidth(),
            color = Paper.dark,
            borderColor = Color(0xFF3A3129),
            padding = PaddingValues(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Pill("Активный", Paper.gold, Color(0xFF3A2A10))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        active.title,
                        style = Txt.title.copy(
                            fontSize = 20.sp,
                            color = Color(0xFFFFF8E9),
                            lineHeight = 23.sp
                        )
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(active.period, style = Txt.micro.copy(color = Color(0xFFD9CBB4)))
                }
                Spacer(Modifier.width(8.dp))
                Image(
                    painter = painterResource(R.drawable.ic_section_marathon),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(70.dp).clip(RoundedCornerShape(20.dp))
                )
            }
            Spacer(Modifier.height(12.dp))
            Meter(progress = active.done.toFloat() / active.tasks)
            Spacer(Modifier.height(5.dp))
            Text(
                "${active.done} из ${active.tasks} заданий",
                style = Txt.micro.copy(color = Color(0xFFD9CBB4))
            )
            Spacer(Modifier.height(10.dp))
            PrimaryButton("Продолжить") {
                state.toast = "Марафон скоро откроется"
            }
        }
        Spacer(Modifier.height(14.dp))
        SectionHead("Скоро")
        Spacer(Modifier.height(8.dp))
        Content.marathons.filter { it.id != active.id }.forEach { marathon ->
            PaperCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(11.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            marathon.title,
                            style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                        )
                        Text(marathon.period, style = Txt.micro)
                    }
                    Pill("${marathon.tasks} заданий", Paper.amber, Color(0xFF8A5B12))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
fun ReferenceScreen(state: AppState) {
    var tab by remember { mutableIntStateOf(0) }
    ScreenColumn {
        TopBar(title = "Справочник", onBack = { state.back() })
        Segmented(
            options = listOf("Правила", "Материалы"),
            selected = tab,
            modifier = Modifier.fillMaxWidth()
        ) { tab = it }
        Spacer(Modifier.height(10.dp))
        if (tab == 0) {
            val rules = Content.rules.filter { it.grade == state.grade }
            if (rules.isEmpty()) {
                PaperCard(Modifier.fillMaxWidth()) {
                    Text(
                        "Правила для ${state.grade} класса скоро появятся.",
                        style = Txt.body
                    )
                }
            } else {
                rules.forEach { rule ->
                    PaperCard(
                        modifier = Modifier.fillMaxWidth(),
                        padding = PaddingValues(11.dp)
                    ) {
                        Text(
                            "${rule.subject.uppercase()} · ${rule.grade} КЛАСС",
                            style = Txt.micro.copy(fontSize = 8.5.sp, letterSpacing = 0.7.sp)
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            rule.title,
                            style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 13.sp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            rule.rule,
                            style = Txt.small.copy(color = Paper.ink2, lineHeight = 15.sp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Пример: ${rule.example}",
                            style = Txt.micro.copy(color = Paper.green, fontWeight = FontWeight.ExtraBold)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        } else {
            Content.materials.forEach { material ->
                PaperCard(
                    modifier = Modifier.fillMaxWidth(),
                    padding = PaddingValues(9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(material.image),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(54.dp).clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                material.title,
                                style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                            )
                            Text(material.meta, style = Txt.micro)
                        }
                        Icon(
                            Icons.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = Paper.ink2,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun PochemuchkaScreen(state: AppState) {
    var revealed by remember { mutableStateOf(false) }
    val daily = Content.why.first()
    ScreenColumn {
        TopBar(title = "Почемучка", onBack = { state.back() })
        Text("ВОПРОС ДНЯ", style = Txt.caps)
        Spacer(Modifier.height(6.dp))
        PaperCard(
            modifier = Modifier.fillMaxWidth(),
            color = Paper.amber,
            borderColor = Color(0xFFF0D9A8),
            padding = PaddingValues(13.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Image(
                    painter = painterResource(R.drawable.ic_section_why),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(62.dp).clip(RoundedCornerShape(18.dp))
                )
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        daily.category.uppercase(),
                        style = Txt.micro.copy(
                            fontSize = 8.5.sp,
                            letterSpacing = 0.7.sp,
                            color = Color(0xFF8A5B12)
                        )
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        daily.question,
                        style = Txt.body.copy(
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            lineHeight = 19.sp
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            if (revealed) {
                Text(
                    daily.answer,
                    style = Txt.small.copy(color = Paper.ink2, lineHeight = 16.sp)
                )
            } else {
                PrimaryButton("Показать ответ") { revealed = true }
            }
        }
        Spacer(Modifier.height(14.dp))
        SectionHead("Ещё вопросы")
        Spacer(Modifier.height(8.dp))
        Content.why.drop(1).forEach { item ->
            PaperCard(
                modifier = Modifier.fillMaxWidth(),
                padding = PaddingValues(11.dp)
            ) {
                Text(
                    item.category.uppercase(),
                    style = Txt.micro.copy(fontSize = 8.5.sp, letterSpacing = 0.7.sp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    item.question,
                    style = Txt.body.copy(fontWeight = FontWeight.Black, fontSize = 12.5.sp)
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    item.answer,
                    style = Txt.micro.copy(color = Paper.muted, lineHeight = 13.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

private fun plural(n: Int, one: String, few: String, many: String): String {
    val mod10 = n % 10
    val mod100 = n % 100
    return when {
        mod10 == 1 && mod100 != 11 -> one
        mod10 in 2..4 && mod100 !in 12..14 -> few
        else -> many
    }
}
