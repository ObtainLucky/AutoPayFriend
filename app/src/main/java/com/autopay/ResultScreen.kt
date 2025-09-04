package com.autopay

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun ResultScreen(
    result: PaymentAllocator.PaymentResult,
    paymentAllocator: PaymentAllocator,
    onBackToInput: () -> Unit,
    onRecalculate: () -> Unit,
    participantNicknames: List<String> = emptyList(),
    isCalculating: Boolean = false
) {
    var showAnimation by remember(result) { mutableStateOf(true) }
    
    LaunchedEffect(result) {
        showAnimation = true
        delay(300) // 减少延迟以适配高刷新率
        showAnimation = false
    }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 标题和统计信息
        ResultHeader(
            result = result,
            paymentAllocator = paymentAllocator,
            showAnimation = showAnimation
        )
        
        // 分配结果列表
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
                    text = "💰 分配结果",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(result.amounts) { index, amount ->
                        PaymentItem(
                            index = index,
                            amount = amount,
                            paymentAllocator = paymentAllocator,
                            isMaxPayer = index == result.maxPayerIndex,
                            isMinPayer = index == result.minPayerIndex,
                            averageAmount = result.averageAmount,
                            showAnimation = showAnimation,
                            animationDelay = index * 100L,
                            nickname = participantNicknames.getOrNull(index) ?: "第${index + 1}人"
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
                onClick = onBackToInput,
                modifier = Modifier.weight(1f)
            ) {
                Text("🔙 重新输入")
            }
            
            Button(
                onClick = onRecalculate,
                modifier = Modifier.weight(1f),
                enabled = !isCalculating
            ) {
                if (isCalculating) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("🎲 计算中...")
                    }
                } else {
                    Text("🎲 再摇一次")
                }
            }
        }
        
        // 底部说明
        Text(
            text = "💡 结果完全随机，长期使用大家机会均等！",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun ResultHeader(
    result: PaymentAllocator.PaymentResult,
    paymentAllocator: PaymentAllocator,
    showAnimation: Boolean
) {
    val scale by animateFloatAsState(
        targetValue = if (showAnimation) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        )
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎉 分配完成！",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatItem(
                    label = "总金额",
                    value = "¥${String.format("%.2f", paymentAllocator.centsToYuan(result.totalAmount))}",
                    icon = "💰"
                )
                StatItem(
                    label = "人数",
                    value = "${result.personCount}人",
                    icon = "👥"
                )
                StatItem(
                    label = "平均",
                    value = "¥${String.format("%.2f", paymentAllocator.centsToYuan(result.averageAmount))}",
                    icon = "📊"
                )
            }
        }
    }
}

@Composable
fun StatItem(
    label: String,
    value: String,
    icon: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = icon,
            fontSize = 20.sp
        )
        Text(
            text = value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = label,
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
        )
    }
}

@Composable
fun PaymentItem(
    index: Int,
    amount: Int,
    paymentAllocator: PaymentAllocator,
    isMaxPayer: Boolean,
    isMinPayer: Boolean,
    averageAmount: Int,
    showAnimation: Boolean,
    animationDelay: Long,
    nickname: String = "第${index + 1}人"
) {
    var visible by remember { mutableStateOf(false) }
    
    LaunchedEffect(showAnimation) {
        if (showAnimation) {
            delay(animationDelay)
            visible = true
        } else {
            visible = true
        }
    }
    
    AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(durationMillis = 300, easing = androidx.compose.animation.core.FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 300, easing = androidx.compose.animation.core.FastOutSlowInEasing))
        ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when {
                    isMaxPayer -> MaterialTheme.colorScheme.errorContainer
                    isMinPayer -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isMaxPayer || isMinPayer) 6.dp else 2.dp
            )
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
                    // 头像和标签
                    Column {
                        Text(
                            text = when {
                                isMaxPayer -> "😅"
                                isMinPayer -> "🎉"
                                else -> "😊"
                            },
                            fontSize = 24.sp
                        )
                        Text(
                            text = nickname,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    // 标签
                    when {
                        isMaxPayer -> {
                            Text(
                                text = "大冤种",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        isMinPayer -> {
                            Text(
                                text = "欧皇",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier
                                    .background(
                                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f),
                                        RoundedCornerShape(12.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                
                // 金额
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Text(
                        text = "¥${String.format("%.2f", paymentAllocator.centsToYuan(amount))}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isMaxPayer -> MaterialTheme.colorScheme.error
                            isMinPayer -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                    
                    // 与平均值的差异
                    val difference = amount - averageAmount
                    if (difference != 0) {
                        Text(
                            text = if (difference > 0) 
                                "+¥${String.format("%.2f", paymentAllocator.centsToYuan(difference))}"
                            else 
                                "-¥${String.format("%.2f", paymentAllocator.centsToYuan(-difference))}",
                            fontSize = 12.sp,
                            color = if (difference > 0) 
                                MaterialTheme.colorScheme.error 
                            else 
                                MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }
        }
    }
}