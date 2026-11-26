package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DocumentEntity
import com.example.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    viewModel: MainViewModel,
    documentId: Long? = null,
    onBack: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var existingDoc by remember { mutableStateOf<DocumentEntity?>(null) }
    var showSearchRow by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showEmojiDialog by remember { mutableStateOf(false) }

    val allDocs by viewModel.allDocuments.collectAsState()

    LaunchedEffect(documentId, allDocs) {
        if (documentId != null) {
            val doc = allDocs.find { it.id == documentId }
            if (doc != null) {
                existingDoc = doc
                title = doc.title
                content = doc.content
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (documentId == null) "سند جدید" else "ویرایش سند") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
                    }
                },
                actions = {
                    IconButton(onClick = { showSearchRow = !showSearchRow }) {
                        Icon(Icons.Default.Search, contentDescription = "جستجو در سند")
                    }
                    IconButton(onClick = { showEmojiDialog = true }) {
                        Icon(Icons.Default.EmojiEmotions, contentDescription = "اموجی")
                    }
                    IconButton(onClick = {
                        if (title.isNotBlank()) {
                            if (existingDoc == null) {
                                viewModel.createDocument(title = title, content = content)
                            } else {
                                viewModel.updateDocument(existingDoc!!.copy(title = title, content = content))
                            }
                            onBack()
                        }
                    }) {
                        Icon(Icons.Default.Save, contentDescription = "ذخیره")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (showSearchRow) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text("جستجو در متن") },
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { showSearchRow = false }) {
                        Icon(Icons.Default.Close, contentDescription = "بستن جستجو")
                    }
                }
            }

            // Formatting Toolbar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AssistChip(onClick = { content += " **متن ضخیم** " }, label = { Text("ضخیم") })
                AssistChip(onClick = { content += " *متن مایل* " }, label = { Text("مایل") })
                AssistChip(onClick = { content += "\n# تیتر بزرگ\n" }, label = { Text("تیتر") })
                AssistChip(onClick = { content += "\n- مورد فهرست\n" }, label = { Text("فهرست") })
                AssistChip(onClick = { content += "\n> نقل‌قول\n" }, label = { Text("نقل‌قول") })
                AssistChip(onClick = { content += "\n```\nکد برنامه‌نویسی\n```\n" }, label = { Text("کد") })
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("عنوان سند") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("محتوای سند (پشتیبانی از متن، قالب‌بندی و یادداشت)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )
        }
    }

    if (showEmojiDialog) {
        val emojis = listOf("😀", "😂", "😍", "✨", "📚", "💡", "📝", "📁", "🔥", "⭐", "✅", "❌", "📌", "🔍", "💬", "🎵")
        AlertDialog(
            onDismissRequest = { showEmojiDialog = false },
            title = { Text("انتخاب شکلک (اموجی)") },
            text = {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    emojis.forEach { emoji ->
                        TextButton(onClick = {
                            content += emoji
                            showEmojiDialog = false
                        }) {
                            Text(emoji, fontSize = 24.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showEmojiDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }
}
