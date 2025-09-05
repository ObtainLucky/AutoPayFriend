package com.autopay

import android.os.Build
import android.os.Bundle
import android.view.Display
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.autopay.ui.theme.随机付钱Theme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // 启用高刷新率支持
        enableHighRefreshRate()
        
        setContent {
            随机付钱Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    RandomPaymentApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
    
    private fun enableHighRefreshRate() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            try {
                val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
                val display = windowManager.defaultDisplay
                val supportedModes = display.supportedModes
                
                // 查找最高刷新率模式
                val highRefreshMode = supportedModes.maxByOrNull { it.refreshRate }
                
                highRefreshMode?.let { mode ->
                    if (mode.refreshRate >= 120f) {
                        // 设置窗口参数以启用高刷新率
                        val layoutParams = window.attributes
                        layoutParams.preferredDisplayModeId = mode.modeId
                        window.attributes = layoutParams
                    }
                }
            } catch (e: Exception) {
                // 忽略错误，使用默认刷新率
            }
        }
    }
}

data class PendingCalculation(
    val totalAmount: Double,
    val personCount: Int,
    val minPayment: Double,
    val maxPayment: Double?
)

@Composable
fun RandomPaymentApp(modifier: Modifier = Modifier) {
    var currentScreen by remember { mutableStateOf(Screen.INPUT) }
    var paymentResult by remember { mutableStateOf<PaymentAllocator.PaymentResult?>(null) }
    var pendingCalculation by remember { mutableStateOf<PendingCalculation?>(null) }
    var participantNicknames by remember { mutableStateOf<List<String>>(emptyList()) }
    var isCalculating by remember { mutableStateOf(false) }
    
    val context = LocalContext.current
    val preferencesManager = remember(context) { PreferencesManager(context) }
    val paymentAllocator = remember { PaymentAllocator() }
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    
    // 使用derivedStateOf优化性能
    val isInputScreen by remember { derivedStateOf { currentScreen == Screen.INPUT } }
    val isNicknameScreen by remember { derivedStateOf { currentScreen == Screen.NICKNAME } }
    val isResultScreen by remember { derivedStateOf { currentScreen == Screen.RESULT } }
    val isSettingsScreen by remember { derivedStateOf { currentScreen == Screen.SETTINGS } }
    val isAboutAuthorScreen by remember { derivedStateOf { currentScreen == Screen.ABOUT_AUTHOR } }
    
    Box(modifier = modifier.fillMaxSize()) {
        // 使用滚动的界面（InputScreen、SettingsScreen和AboutAuthorScreen）
        if (isInputScreen || isSettingsScreen || isAboutAuthorScreen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(16.dp)
            ) {
        // 标题栏
                Row(
                     modifier = Modifier
                         .fillMaxWidth()
                         .padding(vertical = 16.dp),
                     horizontalArrangement = Arrangement.SpaceBetween,
                     verticalAlignment = Alignment.CenterVertically
                 ) {
                     // 占位符，保持布局平衡
                     Spacer(modifier = Modifier.width(48.dp))
                     
                     Text(
                         text = "🎲 随机付款神器",
                         fontSize = 28.sp,
                         fontWeight = FontWeight.Bold,
                         color = MaterialTheme.colorScheme.primary,
                         textAlign = TextAlign.Center
                     )
                     
                     // 设置按钮
                     IconButton(
                         onClick = { currentScreen = Screen.SETTINGS }
                     ) {
                         Icon(
                             imageVector = Icons.Default.Settings,
                             contentDescription = "设置",
                             tint = MaterialTheme.colorScheme.primary,
                             modifier = Modifier.size(28.dp)
                         )
                     }
                 }
        
        AnimatedVisibility(
                    visible = isInputScreen,
                    enter = fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) + 
                           slideInVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)),
                    exit = fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) + 
                          slideOutVertically(animationSpec = tween(200, easing = FastOutSlowInEasing))
                ) {
            InputScreen(
                    onCalculate = { totalAmount, personCount, minPayment, maxPayment ->
                        if (!isCalculating) {
                            isCalculating = true
                            coroutineScope.launch {
                                try {
                                    // 在后台线程执行耗时操作
                                    val result = withContext(Dispatchers.Default) {
                                        // 获取预设的昵称
                                        val nicknames = preferencesManager.getAllNicknames(personCount).mapIndexed { index, nickname ->
                                            nickname.ifEmpty { "第${index + 1}人" }
                                        }
                                        
                                        // 获取精度设置
                                        val precisionList = preferencesManager.getEnabledPrecisions()
                                        
                                        // 执行计算
                                        val calculationResult = paymentAllocator.allocatePayment(
                                            totalAmountCents = paymentAllocator.yuanToCents(totalAmount),
                                            personCount = personCount,
                                            minPaymentCents = paymentAllocator.yuanToCents(minPayment),
                                            maxPaymentCents = maxPayment?.let { paymentAllocator.yuanToCents(it) },
                                            precisionList = precisionList,
                                            participantNicknames = nicknames,
                                            vipUnluckyNicknames = preferencesManager.getVipUnluckyNicknames(),
                                            vipLuckyNicknames = preferencesManager.getVipLuckyNicknames(),
                                            vipUnluckyProbability = preferencesManager.getVipUnluckyNicknameProbability(),
                                            vipLuckyProbability = preferencesManager.getVipLuckyNicknameProbability(),
                                            vipEnabled = preferencesManager.getVipEnabled()
                                        )
                                        
                                        Pair(nicknames, calculationResult)
                                    }
                                    
                                    // 回到主线程更新UI
                                    participantNicknames = result.first
                                    paymentResult = result.second
                                    pendingCalculation = PendingCalculation(totalAmount, personCount, minPayment, maxPayment)
                                    currentScreen = Screen.RESULT
                                } catch (e: Exception) {
                                    // 处理错误
                                } finally {
                                    isCalculating = false
                                }
                            }
                        }
                    },
                    isCalculating = isCalculating
                )
        }
         
                
                AnimatedVisibility(
                    visible = isSettingsScreen,
                    enter = fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) + 
                           slideInVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)),
                    exit = fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) + 
                          slideOutVertically(animationSpec = tween(200, easing = FastOutSlowInEasing))
                ) {
                    SettingsScreen(
                        onBack = { currentScreen = Screen.INPUT },
                        onAboutAuthor = { currentScreen = Screen.ABOUT_AUTHOR }
                    )
                }
                
                AnimatedVisibility(
                    visible = isAboutAuthorScreen,
                    enter = fadeIn(animationSpec = tween(200, easing = FastOutSlowInEasing)) + 
                           slideInVertically(animationSpec = tween(200, easing = FastOutSlowInEasing)),
                    exit = fadeOut(animationSpec = tween(200, easing = FastOutSlowInEasing)) + 
                          slideOutVertically(animationSpec = tween(200, easing = FastOutSlowInEasing))
                ) {
                    AboutAuthorScreen(
                        onBack = { currentScreen = Screen.INPUT }
                    )
                }
            }
        }
        
        // 不使用滚动的界面（NicknameScreen和ResultScreen，它们内部使用LazyColumn）
        if (isNicknameScreen) {
            pendingCalculation?.let { calculation ->
                NicknameScreen(
                    personCount = calculation.personCount,
                    onNicknamesConfirmed = { nicknames ->
                        participantNicknames = nicknames
                        try {
                            val result = paymentAllocator.allocatePayment(
                                totalAmountCents = paymentAllocator.yuanToCents(calculation.totalAmount),
                                personCount = calculation.personCount,
                                minPaymentCents = paymentAllocator.yuanToCents(calculation.minPayment),
                                maxPaymentCents = calculation.maxPayment?.let { paymentAllocator.yuanToCents(it) },
                                participantNicknames = nicknames,
                                vipUnluckyNicknames = preferencesManager.getVipUnluckyNicknames(),
                                vipLuckyNicknames = preferencesManager.getVipLuckyNicknames(),
                                vipUnluckyProbability = preferencesManager.getVipUnluckyNicknameProbability(),
                                vipLuckyProbability = preferencesManager.getVipLuckyNicknameProbability(),
                                vipEnabled = preferencesManager.getVipEnabled()
                            )
                            paymentResult = result
                            currentScreen = Screen.RESULT
                        } catch (e: Exception) {
                            // 处理错误，返回输入界面
                            currentScreen = Screen.INPUT
                        }
                    },
                    onBack = { currentScreen = Screen.INPUT }
                )
            }
        }
        
        if (isResultScreen) {
            paymentResult?.let { result ->
                ResultScreen(
                    result = result,
                    paymentAllocator = paymentAllocator,
                    onBackToInput = { currentScreen = Screen.INPUT },
                    isCalculating = isCalculating,
                    onRecalculate = {
                        if (!isCalculating) {
                            isCalculating = true
                            coroutineScope.launch {
                                try {
                                    pendingCalculation?.let { calculation ->
                                        val newResult = withContext(Dispatchers.Default) {
                                            val precisionList = preferencesManager.getEnabledPrecisions()
                                            paymentAllocator.allocatePayment(
                                                totalAmountCents = paymentAllocator.yuanToCents(calculation.totalAmount),
                                                personCount = calculation.personCount,
                                                minPaymentCents = paymentAllocator.yuanToCents(calculation.minPayment),
                                                maxPaymentCents = calculation.maxPayment?.let { paymentAllocator.yuanToCents(it) },
                                                precisionList = precisionList,
                                                participantNicknames = participantNicknames,
                                                vipUnluckyNicknames = preferencesManager.getVipUnluckyNicknames(),
                                                vipLuckyNicknames = preferencesManager.getVipLuckyNicknames(),
                                                vipUnluckyProbability = preferencesManager.getVipUnluckyNicknameProbability(),
                                                vipLuckyProbability = preferencesManager.getVipLuckyNicknameProbability(),
                                                vipEnabled = preferencesManager.getVipEnabled()
                                            )
                                        }
                                        paymentResult = newResult
                                    }
                                } catch (e: Exception) {
                                    // 处理错误
                                } finally {
                                    isCalculating = false
                                }
                            }
                        }
                    },
                    participantNicknames = participantNicknames
                )
            }
        }
    }
}

enum class Screen {
    INPUT, NICKNAME, RESULT, SETTINGS, ABOUT_AUTHOR
}

@Preview(showBackground = true)
@Composable
fun RandomPaymentAppPreview() {
    随机付钱Theme {
        RandomPaymentApp()
    }
}