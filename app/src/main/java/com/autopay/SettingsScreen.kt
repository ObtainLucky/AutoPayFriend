package com.autopay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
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
fun SettingsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val preferencesManager = remember(context) { PreferencesManager(context) }
    
    // 设置项折叠状态
    var isPrecisionExpanded by remember { mutableStateOf(false) }
    var isNicknameExpanded by remember { mutableStateOf(false) }
    val savedNicknameCount by remember { derivedStateOf { preferencesManager.getNicknameCount() } }
    
    // 初始化昵称列表
    val nicknames = remember(savedNicknameCount) {
        mutableStateListOf<String>().apply {
            repeat(savedNicknameCount) { index ->
                val savedNickname = preferencesManager.getNickname(index)
                add(savedNickname)
            }
        }
    }
    
    // 随机精度设置状态 - 使用稳定的key优化性能
    var precisionCents by remember(preferencesManager) { mutableStateOf(preferencesManager.getRandomPrecisionCents()) }
    var precisionJiao by remember(preferencesManager) { mutableStateOf(preferencesManager.getRandomPrecisionJiao()) }
    var precisionYuan by remember(preferencesManager) { mutableStateOf(preferencesManager.getRandomPrecisionYuan()) }
    var precisionTenYuan by remember(preferencesManager) { mutableStateOf(preferencesManager.getRandomPrecisionTenYuan()) }
    var precisionHundredYuan by remember(preferencesManager) { mutableStateOf(preferencesManager.getRandomPrecisionHundredYuan()) }
    var precisionThousandYuan by remember(preferencesManager) { mutableStateOf(preferencesManager.getRandomPrecisionThousandYuan()) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 顶部栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "返回",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            
            Text(
                text = "⚙️ 应用设置",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            
            // 占位符，保持布局平衡
            Spacer(modifier = Modifier.width(48.dp))
        }
        
        // 说明文字
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = "💡 在这里可以预设参与者昵称和配置随机分配精度。\n所有设置都会自动保存并在分配时生效。",
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
        
        // 随机精度设置
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // 可折叠标题
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isPrecisionExpanded = !isPrecisionExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🎲 随机金额精度",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Icon(
                        imageVector = if (isPrecisionExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isPrecisionExpanded) "收起" else "展开",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                // 可折叠内容
                AnimatedVisibility(
                    visible = isPrecisionExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "选择随机分配时的金额精度，可多选：",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        
                        // 精度选择
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💰 元（整数）",
                            fontSize = 16.sp
                        )
                        Checkbox(
                            checked = precisionYuan,
                            onCheckedChange = { 
                                precisionYuan = it
                                preferencesManager.saveRandomPrecisionYuan(it)
                            }
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🪙 角（一位小数）",
                            fontSize = 16.sp
                        )
                        Checkbox(
                            checked = precisionJiao,
                            onCheckedChange = { 
                                precisionJiao = it
                                preferencesManager.saveRandomPrecisionJiao(it)
                            }
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🔸 分（两位小数）",
                            fontSize = 16.sp
                        )
                        Checkbox(
                            checked = precisionCents,
                            onCheckedChange = { 
                                precisionCents = it
                                preferencesManager.saveRandomPrecisionCents(it)
                            }
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💵 十元（整十数）",
                            fontSize = 16.sp
                        )
                        Checkbox(
                            checked = precisionTenYuan,
                            onCheckedChange = { 
                                precisionTenYuan = it
                                preferencesManager.saveRandomPrecisionTenYuan(it)
                            }
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💴 百元（整百数）",
                            fontSize = 16.sp
                        )
                        Checkbox(
                            checked = precisionHundredYuan,
                            onCheckedChange = { 
                                precisionHundredYuan = it
                                preferencesManager.saveRandomPrecisionHundredYuan(it)
                            }
                        )
                    }
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "💶 千元（整千数）",
                            fontSize = 16.sp
                        )
                        Checkbox(
                            checked = precisionThousandYuan,
                            onCheckedChange = { 
                                precisionThousandYuan = it
                                preferencesManager.saveRandomPrecisionThousandYuan(it)
                            }
                        )
                    }
                        }
                    }
                }
            }
        }
        
        // 昵称设置区域  
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // 可折叠标题
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isNicknameExpanded = !isNicknameExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👥 昵称设置 (${nicknames.size}个)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Icon(
                        imageVector = if (isNicknameExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isNicknameExpanded) "收起" else "展开",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                // 可折叠内容
                AnimatedVisibility(
                    visible = isNicknameExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // 操作按钮行
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // 添加昵称按钮
                            OutlinedButton(
                                onClick = {
                                    nicknames.add("")
                                    preferencesManager.saveNicknameCount(nicknames.size)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "添加",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("添加昵称", fontSize = 12.sp)
                            }
                            
                            // 清除所有昵称按钮
                            OutlinedButton(
                                onClick = {
                                    nicknames.clear()
                                    preferencesManager.clearAllNicknames()
                                    preferencesManager.saveNicknameCount(0)
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "清除全部",
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("清除全部", fontSize = 12.sp)
                            }
                        }
                        
                        // 昵称列表
                        if (nicknames.isNotEmpty()) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                nicknames.forEachIndexed { index, nickname ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = nickname,
                                            onValueChange = { newValue ->
                                                nicknames[index] = newValue
                                                preferencesManager.saveNickname(index, newValue)
                                            },
                                            label = { Text("第${index + 1}人") },
                                            placeholder = { Text("输入昵称") },
                                            leadingIcon = {
                                                Text(
                                                    text = getPersonEmoji(index),
                                                    fontSize = 20.sp
                                                )
                                            },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                                focusedLabelColor = MaterialTheme.colorScheme.primary
                                            )
                                        )
                                        
                                        // 删除按钮
                                        IconButton(
                                            onClick = {
                                                nicknames.removeAt(index)
                                                // 重新保存所有昵称
                                                nicknames.forEachIndexed { newIndex, newNickname ->
                                                    preferencesManager.saveNickname(newIndex, newNickname)
                                                }
                                                // 清除多余的昵称
                                                preferencesManager.saveNickname(nicknames.size, "")
                                                preferencesManager.saveNicknameCount(nicknames.size)
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "删除",
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "暂无昵称设置，点击\"添加昵称\"开始设置",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth().padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
        
        // 底部提示
        Text(
            text = "💡 昵称设置会实时保存，在分配结果中自动使用",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}