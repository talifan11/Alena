package com.talifan11.sovenok.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.talifan11.sovenok.R
import com.talifan11.sovenok.state.Screen

@Composable
fun PaperBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFFFF8E9), Paper.bg, Color(0xFFF4EAD7))
                )
            ),
        content = content
    )
}

@Composable
fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    center: Boolean = true,
    trailing: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth().height(46.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            RoundBtn(Icons.AutoMirrored.Filled.ArrowBack, onBack)
        } else {
            Spacer(Modifier.width(34.dp))
        }
        Text(
            text = title,
            modifier = Modifier.weight(1f).padding(horizontal = 6.dp),
            textAlign = if (center) TextAlign.Center else TextAlign.Start,
            style = if (center) Txt.screen else Txt.screen.copy(fontSize = 15.sp),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Row(
            modifier = Modifier.defaultMinSize(minWidth = 34.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            content = trailing
        )
    }
}

@Composable
fun RoundBtn(
    icon: ImageVector,
    onClick: () -> Unit,
    tint: Color = Paper.ink,
    bg: Color = Color(0xFFFFF7E9)
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
    }
}

@Composable
fun PaperCard(
    modifier: Modifier = Modifier,
    color: Color = Paper.card,
    radius: Dp = 18.dp,
    padding: PaddingValues = PaddingValues(12.dp),
    borderColor: Color = Paper.line2,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(radius)
    var chain: Modifier = modifier
        .shadow(2.dp, shape)
        .clip(shape)
        .background(color)
        .border(1.dp, borderColor, shape)
    if (onClick != null) {
        chain = chain.clickable(onClick = onClick)
    }
    Column(modifier = chain.padding(padding), content = content)
}

@Composable
fun Pill(text: String, bg: Color, fg: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = Txt.micro.copy(color = fg, fontWeight = FontWeight.Black),
            maxLines = 1
        )
    }
}

@Composable
fun StarPill(balance: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color(0xFFFFEDC5))
            .padding(horizontal = 9.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            Icons.Filled.Star,
            contentDescription = null,
            tint = Color(0xFFE09A22),
            modifier = Modifier.size(12.dp)
        )
        Spacer(Modifier.width(3.dp))
        Text(
            balance.toString(),
            style = Txt.micro.copy(color = Color(0xFF8F5D16), fontWeight = FontWeight.Black)
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(modifier.height(48.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(shape)
                .background(Paper.goldDark)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(
                    if (enabled) Brush.verticalGradient(listOf(Color(0xFFF8BF43), Color(0xFFEFA928)))
                    else Brush.verticalGradient(listOf(Color(0xFFE7D8C1), Color(0xFFE0D0B7)))
                )
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text,
                style = Txt.body.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 13.sp,
                    color = Color(0xFF322317)
                )
            )
        }
    }
}

@Composable
fun GreenButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    Box(modifier.height(46.dp)) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(Paper.greenDark)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .background(if (enabled) Paper.green else Color(0xFF9AAE97))
                .clickable(enabled = enabled, onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(text, style = Txt.body.copy(fontWeight = FontWeight.Black, color = Color.White))
        }
    }
}

@Composable
fun HeroCard(
    kicker: String,
    title: String,
    subtitle: String? = null,
    buttonText: String? = null,
    modifier: Modifier = Modifier,
    onButtonClick: (() -> Unit)? = null
) {
    Box(
        modifier
            .fillMaxWidth()
            .aspectRatio(1515f / 951f)
            .clip(RoundedCornerShape(20.dp))
    ) {
        Image(
            painter = painterResource(R.drawable.home_hero),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        0f to Color(0x33000000),
                        0.62f to Color(0x00000000)
                    )
                )
        )
        Column(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(0.43f)
                .padding(start = 16.dp, end = 2.dp, top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                kicker,
                style = Txt.micro.copy(
                    color = Color(0xFFFFF3DA),
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.9.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(5.dp))
            Text(
                title,
                style = Txt.title.copy(
                    color = Color(0xFFFFFAF0),
                    fontSize = 14.sp,
                    lineHeight = 17.sp
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Spacer(Modifier.height(5.dp))
                Text(
                    subtitle,
                    style = Txt.small.copy(
                        color = Color(0xFFFFF3DA),
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        lineHeight = 13.sp
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (buttonText != null && onButtonClick != null) {
                Spacer(Modifier.height(11.dp))
                HeroButton(buttonText, onButtonClick)
            }
        }
    }
}

@Composable
private fun HeroButton(text: String, onClick: () -> Unit) {
    val shape = RoundedCornerShape(13.dp)
    Box {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 3.dp)
                .clip(shape)
                .background(Color(0xFFC98A18))
        )
        Row(
            Modifier
                .height(38.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(Color(0xFFF9C64E), Color(0xFFEFAC28))))
                .clickable(onClick = onClick)
                .padding(start = 10.dp, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text,
                style = Txt.small.copy(
                    fontWeight = FontWeight.Black,
                    fontSize = 11.5.sp,
                    color = Color(0xFF332317)
                ),
                maxLines = 1
            )
            Spacer(Modifier.width(3.dp))
            Icon(
                Icons.Filled.PlayArrow,
                contentDescription = null,
                tint = Color(0xFF332317),
                modifier = Modifier.size(13.dp)
            )
        }
    }
}

@Composable
fun GhostButton(
    text: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(shape)
            .border(1.5.dp, Paper.line, shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text,
            style = Txt.small.copy(color = Paper.ink2, fontWeight = FontWeight.ExtraBold)
        )
    }
}

@Composable
fun Meter(
    progress: Float,
    modifier: Modifier = Modifier,
    brush: Brush = Brush.horizontalGradient(listOf(Color(0xFFF4C04B), Color(0xFFEF9F24)))
) {
    Box(
        modifier
            .height(8.dp)
            .clip(CircleShape)
            .background(Color(0xFFF0DFC0))
    ) {
        if (progress > 0f) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.coerceIn(0f, 1f))
                    .clip(CircleShape)
                    .background(brush)
            )
        }
    }
}

@Composable
fun SoftSwitch(checked: Boolean, onChange: (Boolean) -> Unit) {
    Box(
        modifier = Modifier
            .size(width = 38.dp, height = 23.dp)
            .clip(CircleShape)
            .background(if (checked) Paper.green else Color(0xFFE7D8C1))
            .clickable { onChange(!checked) }
            .padding(3.dp),
        contentAlignment = if (checked) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Box(Modifier.size(17.dp).clip(CircleShape).background(Color.White))
    }
}

@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    modifier: Modifier = Modifier,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF4E8D4))
            .padding(4.dp)
    ) {
        options.forEachIndexed { index, label ->
            val on = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(33.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (on) Paper.card else Color.Transparent)
                    .clickable { onSelect(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = Txt.micro.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (on) Paper.ink else Color(0xFF7B6A55)
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SectionHead(
    title: String,
    action: String? = null,
    modifier: Modifier = Modifier,
    onAction: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = Txt.section)
        Spacer(Modifier.weight(1f))
        if (action != null) {
            Text(
                action,
                style = Txt.micro.copy(color = Color(0xFF7A6A55), fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.clickable(enabled = onAction != null) { onAction?.invoke() }
            )
        }
    }
}

@Composable
fun ScreenColumn(
    modifier: Modifier = Modifier,
    topPadding: Dp = 6.dp,
    bottomPadding: Dp = 14.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(top = topPadding, bottom = bottomPadding),
        content = content
    )
}

@Composable
fun OwlImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.owl_avatar),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(CircleShape)
    )
}

@Composable
fun AssistantOwl(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.owl_assistant),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        modifier = modifier.clip(CircleShape)
    )
}

@Composable
fun Dots(count: Int, active: Int, modifier: Modifier = Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        repeat(count) { index ->
            Box(
                Modifier
                    .width(if (index == active) 20.dp else 14.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(if (index == active) Paper.gold else Color(0xFFECE0CA))
            )
        }
    }
}

@Composable
fun Apple(ghost: Boolean) {
    Canvas(Modifier.size(13.dp, 15.dp)) {
        val body = if (ghost) Color(0xFFF0E2CB) else Color(0xFFE65B35)
        drawOval(
            color = body,
            topLeft = Offset(0f, 2.dp.toPx()),
            size = Size(size.width, size.height - 2.dp.toPx())
        )
        if (!ghost) {
            drawOval(
                color = Color(0x33FFFFFF),
                topLeft = Offset(size.width * 0.18f, size.height * 0.28f),
                size = Size(size.width * 0.28f, size.height * 0.22f)
            )
        }
        drawLine(
            color = if (ghost) Color(0xFFD8C6A8) else Color(0xFF6C9655),
            start = Offset(size.width / 2f, 2.dp.toPx()),
            end = Offset(size.width / 2f, 0.4.dp.toPx()),
            strokeWidth = 1.2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
fun BottomNav(current: Screen, onSelect: (Screen) -> Unit) {
    val items = listOf(
        Triple(Screen.Home, "Главная", Icons.Filled.Home),
        Triple(Screen.Achievements, "Достижения", Icons.Filled.Star),
        Triple(Screen.Chat, "Чат", Icons.Filled.Send),
        Triple(Screen.Profile, "Профиль", Icons.Filled.Person)
    )
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .navigationBarsPadding()
            .height(58.dp)
            .shadow(7.dp, shape)
            .clip(shape)
            .background(Paper.card)
            .border(1.dp, Color(0x55EFE4CF), shape)
            .padding(5.dp)
    ) {
        items.forEach { (screen, label, icon) ->
            val active = current == screen
            val itemBg = animateColorAsState(
                targetValue = if (active) Paper.dark else Color.Transparent,
                animationSpec = tween(180),
                label = "navBg"
            ).value
            val itemTint = animateColorAsState(
                targetValue = if (active) Paper.gold else Paper.dim,
                animationSpec = tween(180),
                label = "navTint"
            ).value
            val labelColor = animateColorAsState(
                targetValue = if (active) Color.White else Paper.dim,
                animationSpec = tween(180),
                label = "navLabel"
            ).value
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(15.dp))
                    .background(itemBg)
                    .clickable { onSelect(screen) },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = itemTint,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.height(1.dp))
                Text(
                    label,
                    style = Txt.micro.copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = labelColor
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
