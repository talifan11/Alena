package com.talifan11.sovenok.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.data.Content
import com.talifan11.sovenok.state.AppState
import com.talifan11.sovenok.state.Screen

@Composable
fun TutorialScreen(state: AppState) {
    var step by remember { mutableIntStateOf(0) }
    var picked by remember { mutableIntStateOf(-1) }
    var checked by remember { mutableStateOf(false) }
    val scroll = rememberScrollState()
    val items = Content.tutorial
    val item = items[step]

    BackHandler {
        state.markTutorialSeen()
        state.back()
    }

    LaunchedEffect(step) { scroll.scrollTo(0) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(scroll)
            .padding(horizontal = 16.dp)
            .padding(top = 6.dp, bottom = 14.dp)
    ) {
        TopBar(
            title = "Как всё устроено",
            onBack = {
                state.markTutorialSeen()
                state.back()
            },
            trailing = {
                Text(
                    "Пропустить",
                    style = Txt.small.copy(fontWeight = FontWeight.ExtraBold, color = Paper.muted),
                    modifier = Modifier
                        .clickable {
                            state.markTutorialSeen()
                            state.root(Screen.Home)
                        }
                        .padding(horizontal = 4.dp, vertical = 6.dp)
                )
            }
        )
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("ШАГ ${step + 1} ИЗ ${items.size}", style = Txt.caps)
            Spacer(Modifier.weight(1f))
            Text("демо", style = Txt.micro.copy(color = Paper.muted2))
        }
        Spacer(Modifier.height(6.dp))
        Meter(progress = (step + 1f) / items.size)
        Spacer(Modifier.height(12.dp))
        Image(
            painter = painterResource(item.image),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1083f / 456f)
                .clip(RoundedCornerShape(18.dp))
        )
        Spacer(Modifier.height(12.dp))
        Text(item.title, style = Txt.title.copy(fontSize = 20.sp, lineHeight = 23.sp))
        Spacer(Modifier.height(5.dp))
        Text(item.why, style = Txt.bodySoft.copy(lineHeight = 17.sp))
        Spacer(Modifier.height(12.dp))
        PaperCard(
            modifier = Modifier.fillMaxWidth(),
            padding = PaddingValues(12.dp)
        ) {
            Text("ПОПРОБУЙ", style = Txt.caps.copy(color = Paper.green))
            Spacer(Modifier.height(5.dp))
            Text(
                item.question,
                style = Txt.body.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 13.5.sp,
                    lineHeight = 18.sp
                )
            )
            Spacer(Modifier.height(9.dp))
            item.options.forEachIndexed { index, option ->
                TutorialOption(
                    text = option,
                    selected = picked == index,
                    correct = checked && index == item.correct,
                    wrong = checked && picked == index && index != item.correct,
                    enabled = !checked
                ) { picked = index }
                Spacer(Modifier.height(7.dp))
            }
            if (checked) {
                val ok = picked == item.correct
                Text(
                    if (ok) item.success else item.retry,
                    style = Txt.small.copy(
                        color = if (ok) Color(0xFF4F6F52) else Color(0xFFA34E2E),
                        lineHeight = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
                Spacer(Modifier.height(9.dp))
            }
            PrimaryButton(
                text = when {
                    !checked -> "Проверить"
                    step == items.lastIndex -> "Готово"
                    else -> "Дальше"
                },
                enabled = checked || picked >= 0
            ) {
                if (!checked) {
                    checked = true
                } else if (step == items.lastIndex) {
                    state.markTutorialSeen()
                    state.toast = "Готово! Теперь пробуй сам."
                    state.root(Screen.Home)
                } else {
                    step += 1
                    picked = -1
                    checked = false
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(
            "Это демо. В настоящих заданиях будут звёзды и разбор ошибок.",
            style = Txt.micro.copy(color = Paper.muted2),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun TutorialOption(
    text: String,
    selected: Boolean,
    correct: Boolean,
    wrong: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val bg = when {
        correct -> Paper.sage
        wrong -> Paper.clayBg
        selected -> Paper.amber
        else -> Paper.card
    }
    val border = when {
        correct -> Paper.green
        wrong -> Paper.orange
        selected -> Paper.gold
        else -> Paper.line
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(1.5.dp, border, RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text,
            style = Txt.body.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Paper.ink
            ),
            modifier = Modifier.weight(1f)
        )
        if (correct) {
            Icon(
                Icons.Filled.Check,
                contentDescription = null,
                tint = Paper.green,
                modifier = Modifier.size(17.dp)
            )
        } else if (wrong) {
            Icon(
                Icons.Filled.Close,
                contentDescription = null,
                tint = Paper.orange,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
