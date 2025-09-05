package com.autopay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
    onBack: () -> Unit,
    onAboutAuthor: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val preferencesManager = remember(context) { PreferencesManager(context) }
    
    // 展开状态
    var isPrecisionExpanded by remember { mutableStateOf(false) }
    var isNicknameExpanded by remember { mutableStateOf(false) }
    var isVipExpanded by remember { mutableStateOf(false) }
    
    // VIP相关状态
    var isVip by remember { mutableStateOf(preferencesManager.getVipStatus()) }
    var vipEnabled by remember { mutableStateOf(preferencesManager.getVipEnabled()) }
    var vipPassword by remember { mutableStateOf("") }
    var showVipPasswordDialog by remember { mutableStateOf(false) }
    var vipPasswordError by remember { mutableStateOf("") }
    var vipUnluckyNicknames by remember { mutableStateOf(preferencesManager.getVipUnluckyNicknames()) }
    var vipLuckyNicknames by remember { mutableStateOf(preferencesManager.getVipLuckyNicknames()) }
    var vipUnluckyNicknameProbability by remember { mutableStateOf(preferencesManager.getVipUnluckyNicknameProbability()) }
    var vipLuckyNicknameProbability by remember { mutableStateOf(preferencesManager.getVipLuckyNicknameProbability()) }
    val savedNicknameCount by remember { derivedStateOf { preferencesManager.getNicknameCount() } }
    
    // 昵称列表
    val nicknames = remember(savedNicknameCount) {
        mutableStateListOf<String>().apply {
            repeat(savedNicknameCount) { index ->
                val savedNickname = preferencesManager.getNickname(index)
                add(savedNickname)
            }
        }
    }
    
    // 精度设置状态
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
        
        // 关于功能区域
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAboutAuthor?.invoke() },
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "❗",
                        fontSize = 24.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "关于作者",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "查看应用信息和开发者",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = "进入",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
        
        // VIP功能区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isVip) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                // VIP标题
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isVipExpanded = !isVipExpanded },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "👑 VIP功能",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    
                    Icon(
                        imageVector = if (isVipExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = if (isVipExpanded) "收起" else "展开",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                
                AnimatedVisibility(
                    visible = isVipExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.padding(top = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (!isVip) {
                            Text(
                                text = "🔒 VIP功能未激活，点击下方按钮激活高级功能。",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            Button(
                                onClick = { showVipPasswordDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("激活VIP功能")
                            }
                        } else {
                            Text(
                                text = "🎉 VIP功能已激活！您可以指定特定昵称的角色。",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.tertiary,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                            
                            // VIP功能总开关
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "🎯 启用VIP功能",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "关闭时所有人公平分配，开启时应用昵称概率",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = vipEnabled,
                                    onCheckedChange = {
                                        vipEnabled = it
                                        preferencesManager.saveVipEnabled(it)
                                    }
                                )
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            // VIP昵称设置区域（仅在启用时显示）
                            AnimatedVisibility(
                                visible = vipEnabled,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    // 大冤种昵称设置
                                    Column {
                                        Text(
                                            text = "😅 指定大冤种",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        
                                        OutlinedTextField(
                                            value = vipUnluckyNicknames,
                                            onValueChange = {
                                                vipUnluckyNicknames = it
                                                preferencesManager.saveVipUnluckyNicknames(it)
                                            },
                                            label = { Text("昵称列表") },
                                            placeholder = { Text("输入昵称，多个用英文逗号分隔") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // 大冤种概率设置
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "成为大冤种概率",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${(vipUnluckyNicknameProbability * 100).toInt()}%",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        
                                        Slider(
                                            value = vipUnluckyNicknameProbability,
                                            onValueChange = {
                                                vipUnluckyNicknameProbability = it
                                                preferencesManager.saveVipUnluckyNicknameProbability(it)
                                            },
                                            valueRange = 0f..1f,
                                            steps = 19, // 5%步长
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        
                                        Text(
                                            text = "设置指定昵称成为大冤种（支付最多）的概率",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(16.dp))
                                    
                                    // 欧皇昵称设置
                                    Column {
                                        Text(
                                            text = "🎉 指定欧皇",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(bottom = 8.dp)
                                        )
                                        
                                        OutlinedTextField(
                                            value = vipLuckyNicknames,
                                            onValueChange = {
                                                vipLuckyNicknames = it
                                                preferencesManager.saveVipLuckyNicknames(it)
                                            },
                                            label = { Text("昵称列表") },
                                            placeholder = { Text("输入昵称，多个用英文逗号分隔") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true
                                        )
                                        
                                        Spacer(modifier = Modifier.height(8.dp))
                                        
                                        // 欧皇概率设置
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "成为欧皇概率",
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Medium
                                            )
                                            Text(
                                                text = "${(vipLuckyNicknameProbability * 100).toInt()}%",
                                                fontSize = 14.sp,
                                                color = MaterialTheme.colorScheme.tertiary
                                            )
                                        }
                                        
                                        Slider(
                                            value = vipLuckyNicknameProbability,
                                            onValueChange = {
                                                vipLuckyNicknameProbability = it
                                                preferencesManager.saveVipLuckyNicknameProbability(it)
                                            },
                                            valueRange = 0f..1f,
                                            steps = 19, // 5%步长
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                        
                                        Text(
                                            text = "设置指定昵称成为欧皇（支付最少）的概率",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(8.dp))
                                    
                                    Text(
                                        text = "💡 提示：支持多个昵称用英文逗号分隔，概率表示指定昵称成为对应角色的几率。如果昵称不存在于参与者中，则不会生效。留空表示随机分配。",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.tertiary,
                                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                    )
                                }
                            }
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
    
    // VIP密码验证对话框
    if (showVipPasswordDialog) {
        AlertDialog(
            onDismissRequest = {
                showVipPasswordDialog = false
                vipPassword = ""
                vipPasswordError = ""
            },
            title = {
                Text("👑 VIP功能激活")
            },
            text = {
                Column {
                    Text(
                        text = "请输入VIP密码以激活高级功能：",
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                    
                    OutlinedTextField(
                        value = vipPassword,
                        onValueChange = {
                            vipPassword = it
                            vipPasswordError = ""
                        },
                        label = { Text("VIP密码") },
                        placeholder = { Text("输入密码") },
                        singleLine = true,
                        isError = vipPasswordError.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    if (vipPasswordError.isNotEmpty()) {
                        Text(
                            text = vipPasswordError,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (preferencesManager.verifyVipPassword(vipPassword)) {
                            preferencesManager.saveVipStatus(true)
                            isVip = true
                            showVipPasswordDialog = false
                            vipPassword = ""
                            vipPasswordError = ""
                        } else {
                            vipPasswordError = "密码错误，请重试"
                        }
                    }
                ) {
                    Text("激活")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showVipPasswordDialog = false
                        vipPassword = ""
                        vipPasswordError = ""
                    }
                ) {
                    Text("取消")
                }
            }
        )
    }
}