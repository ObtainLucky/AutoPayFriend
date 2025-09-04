package com.autopay

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NicknameScreen(
    personCount: Int,
    onNicknamesConfirmed: (List<String>) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    
    // 初始化昵称列表
    val nicknames = remember {
        mutableStateListOf<String>().apply {
            repeat(personCount) { index ->
                val savedNickname = preferencesManager.getNickname(index)
                add(savedNickname.ifEmpty { "第${index + 1}人" })
            }
        }
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 标题
        Text(
            text = "👥 设置参与者昵称",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        
        // 说明文字
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = "💡 为每个参与者设置个性化昵称，让分配结果更有趣！\n留空则使用默认名称。",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
        
        // 昵称输入列表
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "📝 输入昵称",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(nicknames) { index, nickname ->
                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { newValue ->
                                nicknames[index] = newValue
                            },
                            label = { Text("第${index + 1}人") },
                            placeholder = { Text("输入昵称（可选）") },
                            leadingIcon = {
                                Text(
                                    text = getPersonEmoji(index),
                                    fontSize = 20.sp
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                focusedLabelColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
            }
        }
        
        // 操作按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f)
            ) {
                Text("🔙 返回")
            }
            
            Button(
                onClick = {
                    // 保存昵称到偏好设置
                    nicknames.forEachIndexed { index, nickname ->
                        preferencesManager.saveNickname(index, nickname)
                    }
                    
                    // 处理空昵称，使用默认名称
                    val finalNicknames = nicknames.mapIndexed { index, nickname ->
                        nickname.ifEmpty { "第${index + 1}人" }
                    }
                    
                    onNicknamesConfirmed(finalNicknames)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("✅ 确认设置")
            }
        }
        
        // 底部提示
        Text(
            text = "💡 昵称会自动保存，下次使用时会记住您的设置",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

/**
 * 根据索引获取对应的表情符号
 */
fun getPersonEmoji(index: Int): String {
    val emojis = listOf(
        "🧑", "👩", "👨", "👧", "👦", "🧓", "👴", "👵", "🧑‍💼", "👩‍💼",
        "👨‍💼", "🧑‍🎓", "👩‍🎓", "👨‍🎓", "🧑‍🍳", "👩‍🍳", "👨‍🍳", "🧑‍⚕️", "👩‍⚕️", "👨‍⚕️"
    )
    return emojis.getOrElse(index % emojis.size) { "😊" }
}