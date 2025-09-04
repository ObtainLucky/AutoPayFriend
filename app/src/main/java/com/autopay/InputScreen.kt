package com.autopay

import androidx.compose.foundation.layout.*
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
fun InputScreen(
    onCalculate: (totalAmount: Double, personCount: Int, minPayment: Double, maxPayment: Double?) -> Unit,
    isCalculating: Boolean = false
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val preferencesManager = remember { PreferencesManager(context) }
    
    var totalAmountText by remember { mutableStateOf(preferencesManager.getTotalAmount()) }
    var personCountText by remember { mutableStateOf(preferencesManager.getPersonCount()) }
    var minPaymentText by remember { mutableStateOf(preferencesManager.getMinPayment()) }
    var maxPaymentText by remember { mutableStateOf(preferencesManager.getMaxPayment()) }
    var enableMaxPayment by remember { mutableStateOf(preferencesManager.getEnableMaxPayment()) }
    var showError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // 说明文字
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "💡 使用说明",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "• 输入聚餐总金额和人数\n• 系统会随机分配每人应付金额\n• 保证总和精确，每人至少付最小值\n• 结果公平随机，像抽奖一样有趣！",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    lineHeight = 20.sp
                )
            }
        }
        
        // 输入区域
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "📝 输入信息",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                
                // 总金额输入
                OutlinedTextField(
                    value = totalAmountText,
                    onValueChange = { 
                        totalAmountText = it
                        showError = false
                    },
                    label = { Text("💰 总金额（元）") },
                    placeholder = { Text("例如：100.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // 人数输入
                OutlinedTextField(
                    value = personCountText,
                    onValueChange = { 
                        personCountText = it
                        showError = false
                    },
                    label = { Text("👥 人数") },
                    placeholder = { Text("至少2人") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // 最小支付金额输入
                OutlinedTextField(
                    value = minPaymentText,
                    onValueChange = { 
                        minPaymentText = it
                        showError = false
                    },
                    label = { Text("💸 最小支付金额（元）") },
                    placeholder = { Text("默认0.01元") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                // 最大支付金额开关
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔒 启用最大支付限制",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Switch(
                        checked = enableMaxPayment,
                        onCheckedChange = { 
                            enableMaxPayment = it
                            showError = false
                        }
                    )
                }
                
                // 最大支付金额输入（仅在启用时显示）
                if (enableMaxPayment) {
                    OutlinedTextField(
                        value = maxPaymentText,
                        onValueChange = { 
                            maxPaymentText = it
                            showError = false
                        },
                        label = { Text("🚫 最大支付金额（元）") },
                        placeholder = { Text("例如：总金额的60%") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            }
        }
        
        // 错误提示
        if (showError) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
            ) {
                Text(
                    text = "❌ $errorMessage",
                    modifier = Modifier.padding(16.dp),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontSize = 14.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        
        // 开始分配按钮
        Button(
            onClick = {
                if (!isCalculating) {
                    try {
                        val totalAmount = totalAmountText.toDoubleOrNull()
                        val personCount = personCountText.toIntOrNull()
                        val minPayment = minPaymentText.toDoubleOrNull()
                        val maxPayment = if (enableMaxPayment && maxPaymentText.isNotBlank()) {
                            maxPaymentText.toDoubleOrNull()
                        } else null
                        
                        when {
                            totalAmount == null || totalAmount <= 0 -> {
                                errorMessage = "请输入有效的总金额"
                                showError = true
                            }
                            personCount == null || personCount < 2 -> {
                                errorMessage = "人数必须至少为2人"
                                showError = true
                            }
                            minPayment == null || minPayment <= 0 -> {
                                errorMessage = "请输入有效的最小支付金额"
                                showError = true
                            }
                            enableMaxPayment && (maxPayment == null || maxPayment <= 0) -> {
                                errorMessage = "请输入有效的最大支付金额"
                                showError = true
                            }
                            enableMaxPayment && maxPayment != null && maxPayment <= minPayment -> {
                                errorMessage = "最大支付金额必须大于最小支付金额"
                                showError = true
                            }
                            enableMaxPayment && maxPayment != null && maxPayment > totalAmount -> {
                                errorMessage = "最大支付金额不能超过总金额"
                                showError = true
                            }
                            totalAmount < personCount * minPayment -> {
                                errorMessage = "总金额太低，无法满足每人至少支付${String.format("%.2f", minPayment)}元"
                                showError = true
                            }
                            enableMaxPayment && maxPayment != null && (personCount * maxPayment < totalAmount) -> {
                                val minRequiredMaxPayment = String.format("%.2f", totalAmount / personCount)
                                errorMessage = "设置矛盾：当前最大支付金额过低，无法完成分配。建议最大支付金额至少为${minRequiredMaxPayment}元"
                                showError = true
                            }
                            else -> {
                                // 保存用户输入数据
                                preferencesManager.saveAllInputs(
                                    totalAmountText,
                                    personCountText,
                                    minPaymentText,
                                    maxPaymentText,
                                    enableMaxPayment
                                )
                                onCalculate(totalAmount, personCount, minPayment, maxPayment)
                            }
                        }
                    } catch (e: Exception) {
                        errorMessage = "输入格式错误，请检查后重试"
                        showError = true
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = !isCalculating
        ) {
            if (isCalculating) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "🎲 正在计算中...",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                Text(
                    text = "🎲 开始随机分配",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        
        // 底部提示
        Text(
            text = "💡 点击按钮后将随机分配每人应付金额，结果公平透明！",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}