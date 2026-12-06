package com.francodev.chatwebux.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.francodev.chatwebux.ui.theme.ChatWebUXTheme

private val Ink = Color(0xFFFFFFFF)
private val Panel = Color(0xFFF5F7FB)
private val Blue = Color(0xFF087BFF)
private val Muted = Color(0xFF64748B)
private val UserBubble = Color(0xFFEAF3FF)

private data class ChatMessage(val id: Int, val text: String, val fromUser: Boolean)

@Composable
fun HomeScreen(modifier: Modifier = Modifier) {
    var draft by remember { mutableStateOf("") }
    var composerFocused by remember { mutableStateOf(false) }
    var drawerOpen by remember { mutableStateOf(false) }
    var overflowOpen by remember { mutableStateOf(false) }
    var nextId by remember { mutableIntStateOf(1) }
    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                0,
                "Nuevo chat. ¿En qué puedo ayudarte?",
                false
            )
        )
    }
    val composerHeight by animateDpAsState(
        targetValue = if (composerFocused || draft.isNotEmpty()) 132.dp else 58.dp,
        label = "composer-height"
    )

    Box(modifier = modifier.fillMaxSize().background(Ink)) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().statusBarsPadding().height(58.dp).padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderButton("☰", "Abrir menú") { drawerOpen = true }
                Spacer(Modifier.width(10.dp))
                Text("ChatWebUX", color = Color(0xFF17202D), fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                HeaderButton("+", "Nuevo chat") {
                    messages.clear()
                    messages.add(ChatMessage(nextId++, "Nuevo chat. ¿En qué puedo ayudarte?", false))
                    draft = ""
                }
                Spacer(Modifier.width(8.dp))
                Box {
                    HeaderButton("⋮", "Más opciones") { overflowOpen = true }
                    DropdownMenu(expanded = overflowOpen, onDismissRequest = { overflowOpen = false }) {
                        DropdownMenuItem(text = { Text("Nuevo chat") }, onClick = {
                            messages.clear()
                            messages.add(ChatMessage(nextId++, "Nuevo chat. ¿En qué puedo ayudarte?", false))
                            overflowOpen = false
                        })
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                items(messages, key = { it.id }) { message ->
                    if (message.fromUser) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Column(
                                Modifier.fillMaxWidth(0.76f)
                                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp, bottomStart = 22.dp, bottomEnd = 6.dp))
                                    .background(UserBubble)
                                    .padding(horizontal = 16.dp, vertical = 13.dp)
                            ) { MarkdownContent(message.text, Color(0xFF182230)) }
                        }
                    } else {
                        Column(Modifier.fillMaxWidth().padding(end = 2.dp)) {
                            MarkdownContent(message.text, Color(0xFF1F2937))
                        }
                    }
                }
            }

            // Composer lifts with the IME and becomes a larger, detached white panel.
            Box(
                Modifier.fillMaxWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .heightIn(min = 58.dp, max = 170.dp)
                        .heightIn(min = composerHeight)
                        .shadow(if (composerFocused) 22.dp else 8.dp, RoundedCornerShape(28.dp), ambientColor = Blue.copy(alpha = 0.28f), spotColor = Blue.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color.White)
                        .then(
                            if (composerFocused) Modifier.border(
                                1.dp,
                                Brush.linearGradient(listOf(Color(0xFF65B5FF), Color.White, Color(0xFF147DFF))),
                                RoundedCornerShape(28.dp)
                            ) else Modifier.border(1.dp, Color(0xFF9CCBFF), RoundedCornerShape(28.dp))
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .animateContentSize()
                ) {
                    BasicTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false)
                            .defaultMinSize(minHeight = 24.dp)
                            .onFocusChanged { composerFocused = it.isFocused },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color(0xFF182230), fontSize = 16.sp),
                        cursorBrush = Brush.verticalGradient(listOf(Blue, Blue)),
                        decorationBox = { inner ->
                            Box {
                                if (draft.isEmpty()) Text(
                                    "Escribe un mensaje…",
                                    color = Color(0xFF687386),
                                    fontSize = 16.sp
                                )
                                inner()
                            }
                        }
                    )
                    Spacer(Modifier.height(9.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Text("Markdown compatible", color = Color(0xFF8792A3), fontSize = 10.sp)
                        Spacer(Modifier.weight(1f))
                        Box(
                            Modifier.size(38.dp).clip(CircleShape)
                                .background(if (draft.isNotBlank()) Blue else Color(0xFFD9E1ED))
                                .clickable {
                                    val value = draft.trim()
                                    if (value.isNotEmpty()) {
                                        messages.add(ChatMessage(nextId++, value, true))
                                        draft = ""
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("↑", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = drawerOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.26f)).clickable { drawerOpen = false }) {
                AnimatedVisibility(
                    visible = drawerOpen,
                    enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
                    exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut()
                ) {
                    Column(
                        Modifier.fillMaxHeight().fillMaxWidth(0.78f)
                            .background(Color(0xFFF5F7FB))
                            .statusBarsPadding()
                            .padding(18.dp)
                    ) {
                        Text("ChatWebUX", color = Color(0xFF17202D), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderButton(symbol: String, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = Color(0xFF273447), fontSize = if (symbol == "⋮") 27.sp else 23.sp)
    }
}

@Composable
private fun MarkdownContent(markdown: String, color: Color) {
    val uriHandler = LocalUriHandler.current
    val blocks = markdown.split("```")
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        blocks.forEachIndexed { index, block ->
            if (index % 2 == 1) {
                val code = block.substringAfter('\n', block).trimEnd()
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFFF3F6FA))
                        .border(1.dp, Color(0xFFD9E2EE), RoundedCornerShape(14.dp))
                        .padding(13.dp)
                ) {
                    Text("CÓDIGO", color = Color(0xFF087BFF), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(code, color = Color(0xFF253247), fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp)
                }
            } else {
                block.lines().forEach { line ->
                    if (line.isNotBlank()) {
                        val heading = line.startsWith("#")
                        val clean = line.trimStart('#').trim()
                        val annotated = buildAnnotatedString {
                            val regex = Regex("(https?://[^\\s]+)|\\*\\*(.+?)\\*\\*|\\*(.+?)\\*|\u0060([^\u0060]+)\u0060")
                            var cursor = 0
                            regex.findAll(clean).forEach { match ->
                                append(clean.substring(cursor, match.range.first))
                                when {
                                    match.groups[1] != null -> {
                                        val url = match.value
                                        pushStringAnnotation("URL", url)
                                        withStyle(SpanStyle(color = Color(0xFF087BFF), textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Medium)) { append(url) }
                                        pop()
                                    }
                                    match.groups[2] != null -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(match.groups[2]!!.value) }
                                    match.groups[3] != null -> withStyle(SpanStyle(fontStyle = androidx.compose.ui.text.font.FontStyle.Italic)) { append(match.groups[3]!!.value) }
                                    match.groups[4] != null -> withStyle(SpanStyle(fontFamily = FontFamily.Monospace, background = Color(0xFFE8EEF7), color = Color(0xFF1D4ED8))) { append(match.groups[4]!!.value) }
                                }
                                cursor = match.range.last + 1
                            }
                            append(clean.substring(cursor))
                        }
                        ClickableText(
                            text = annotated,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                color = color,
                                fontSize = if (heading) 20.sp else 15.sp,
                                lineHeight = if (heading) 27.sp else 23.sp,
                                fontWeight = if (heading) FontWeight.Bold else FontWeight.Normal
                            ),
                            onClick = { offset ->
                                annotated.getStringAnnotations("URL", offset, offset).firstOrNull()?.let {
                                    runCatching { uriHandler.openUri(it.item) }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    ChatWebUXTheme { HomeScreen() }
}
