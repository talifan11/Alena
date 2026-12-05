package com.talifan11.sovenok.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.state.AppState
import com.talifan11.sovenok.state.ChatMessage
import kotlinx.coroutines.launch

@Composable
fun AssistantFab(
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(28.dp)
    Row(
        modifier = modifier
            .height(56.dp)
            .shadow(10.dp, shape)
            .clip(shape)
            .background(Paper.card)
            .border(1.5.dp, Paper.line, shape)
            .clickable(onClick = onClick)
            .padding(start = 5.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AssistantOwl(Modifier.size(46.dp).clip(CircleShape))
        Spacer(Modifier.width(7.dp))
        Column {
            Text(
                "Совёнок",
                style = Txt.small.copy(fontWeight = FontWeight.Black, fontSize = 12.sp)
            )
            Text("Поможет", style = Txt.micro.copy(fontSize = 9.5.sp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssistantSheet(state: AppState) {
    val task = state.activeTask ?: return
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    var input by remember { mutableStateOf("") }

    fun send() {
        val text = input.trim()
        if (text.isEmpty() || state.helperLoading) return
        input = ""
        scope.launch { state.askHelper(text) }
    }

    LaunchedEffect(state.helperMessages.size, state.helperLoading) {
        val count = state.helperMessages.size + if (state.helperLoading) 1 else 0
        if (count > 0) listState.animateScrollToItem(count - 1)
    }

    ModalBottomSheet(
        onDismissRequest = state::closeHelper,
        sheetState = sheetState,
        containerColor = Paper.paper,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(Paper.line2)
            )
        }
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.78f)
                .imePadding()
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AssistantOwl(Modifier.size(42.dp))
                Spacer(Modifier.width(9.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Совёнок",
                        style = Txt.title.copy(fontSize = 18.sp)
                    )
                    Text(
                        if (state.helperOffline) {
                            "Офлайн-подсказка"
                        } else {
                            "Помогаю: ${task.title}"
                        },
                        style = Txt.micro.copy(fontSize = 10.sp),
                        maxLines = 1
                    )
                }
                RoundBtn(Icons.Filled.Close, state::closeHelper)
            }
            LazyColumn(
                modifier = Modifier.weight(1f),
                state = listState,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(state.helperMessages.size) { index ->
                    HelperBubble(state.helperMessages[index])
                }
                if (state.helperLoading) {
                    item { TypingBubble() }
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
                                Text(
                                    "Спроси про эту задачу…",
                                    style = Txt.micro.copy(fontSize = 11.sp)
                                )
                            }
                            inner()
                        }
                    }
                )
                Box(
                    Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (state.helperLoading) Paper.line2 else Paper.gold)
                        .clickable(enabled = !state.helperLoading) { send() },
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
}

@Composable
private fun HelperBubble(message: ChatMessage) {
    if (message.fromUser) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                Modifier
                    .widthIn(max = 268.dp)
                    .clip(RoundedCornerShape(16.dp, 16.dp, 5.dp, 16.dp))
                    .background(Color(0xFFF6C75D))
                    .padding(10.dp)
            ) {
                Text(
                    message.text,
                    style = Txt.body.copy(fontSize = 11.5.sp, lineHeight = 15.sp)
                )
            }
        }
    } else {
        Row(verticalAlignment = Alignment.Top) {
            AssistantOwl(Modifier.size(30.dp))
            Spacer(Modifier.width(8.dp))
            Box(
                Modifier
                    .widthIn(max = 268.dp)
                    .clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp))
                    .background(Paper.card)
                    .border(
                        1.dp,
                        Paper.line2,
                        RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp)
                    )
                    .padding(10.dp)
            ) {
                Text(
                    message.text,
                    style = Txt.body.copy(fontSize = 11.5.sp, lineHeight = 15.sp)
                )
            }
        }
    }
}

@Composable
private fun TypingBubble() {
    Row(verticalAlignment = Alignment.Top) {
        AssistantOwl(Modifier.size(30.dp))
        Spacer(Modifier.width(8.dp))
        Box(
            Modifier
                .clip(RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp))
                .background(Paper.card)
                .border(
                    1.dp,
                    Paper.line2,
                    RoundedCornerShape(16.dp, 16.dp, 16.dp, 5.dp)
                )
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            Text(
                "Совёнок думает…",
                style = Txt.small.copy(fontSize = 10.5.sp, color = Paper.muted)
            )
        }
    }
}
