package com.autopay

import kotlin.random.Random

/**
 * 随机付款分配器
 * 基于改进版红包算法，确保总和精确、每人至少付最小值、结果随机
 */
class PaymentAllocator {
    
    /**
     * 付款结果数据类
     */
    data class PaymentResult(
        val amounts: List<Int>, // 每人支付金额（以分为单位）
        val totalAmount: Int,   // 总金额（以分为单位）
        val personCount: Int,   // 人数
        val minPayment: Int,    // 最小支付金额（以分为单位）
        val maxPayerIndex: Int, // 付最多的人的索引（大冤种）
        val minPayerIndex: Int, // 付最少的人的索引（欧皇）
        val averageAmount: Int  // 平均金额（以分为单位）
    )
    
    /**
     * 分配付款金额
     * @param totalAmountCents 总金额（分）
     * @param personCount 人数
     * @param minPaymentCents 最小支付金额（分），默认1分
     * @param maxPaymentCents 最大支付金额（分），默认为总金额的60%
     * @param precisionList 允许的精度列表（分为单位），默认为[1]（分精度）
     * @param participantNicknames 参与者昵称列表
     * @param vipUnluckyNicknames VIP大冤种昵称列表（逗号分隔）
     * @param vipLuckyNicknames VIP欧皇昵称列表（逗号分隔）
     * @param vipUnluckyProbability VIP大冤种概率
     * @param vipLuckyProbability VIP欧皇概率
     * @return PaymentResult 分配结果
     */
    fun allocatePayment(
        totalAmountCents: Int,
        personCount: Int,
        minPaymentCents: Int = 1,
        maxPaymentCents: Int? = null,
        precisionList: List<Int> = listOf(1),
        participantNicknames: List<String> = emptyList(),
        vipUnluckyNicknames: String = "",
        vipLuckyNicknames: String = "",
        vipUnluckyProbability: Float = 0.8f,
        vipLuckyProbability: Float = 0.8f,
        vipEnabled: Boolean = false
    ): PaymentResult {
        require(personCount >= 2) { "人数必须至少为2人" }
        require(totalAmountCents > 0) { "总金额必须大于0" }
        require(minPaymentCents > 0) { "最小支付金额必须大于0" }
        require(totalAmountCents >= personCount * minPaymentCents) { 
            "总金额太低，无法满足每人至少支付${minPaymentCents}分" 
        }
        
        val actualMaxPayment = maxPaymentCents ?: (totalAmountCents * 0.6).toInt()
        require(actualMaxPayment >= minPaymentCents) { "最大支付金额不能小于最小支付金额" }
        
        // 计算可分配的剩余金额
        val remainingAmount = totalAmountCents - personCount * minPaymentCents
        
        // 生成随机分配
        val amounts = if (remainingAmount == 0) {
            // 如果没有剩余金额，每人都付最小值
            List(personCount) { minPaymentCents }
        } else {
            generateRandomAmountsWithPrecision(remainingAmount, personCount, minPaymentCents, actualMaxPayment, totalAmountCents, precisionList)
        }
        
        // 确保总和精确
        val adjustedAmounts = adjustTotalSum(amounts, totalAmountCents).toMutableList()
        
        // 应用VIP昵称概率逻辑
        applyVipNicknameProbability(
            adjustedAmounts,
            participantNicknames,
            vipUnluckyNicknames,
            vipLuckyNicknames,
            vipUnluckyProbability,
            vipLuckyProbability,
            vipEnabled
        )
        
        // 计算统计信息
        val maxAmount = adjustedAmounts.maxOrNull() ?: 0
        val minAmount = adjustedAmounts.minOrNull() ?: 0
        val maxPayerIndex = adjustedAmounts.indexOf(maxAmount)
        val minPayerIndex = adjustedAmounts.indexOf(minAmount)
        val averageAmount = totalAmountCents / personCount
        
        return PaymentResult(
            amounts = adjustedAmounts,
            totalAmount = totalAmountCents,
            personCount = personCount,
            minPayment = minPaymentCents,
            maxPayerIndex = maxPayerIndex,
            minPayerIndex = minPayerIndex,
            averageAmount = averageAmount
        )
    }
    
    /**
     * 生成随机金额分配（支持精度控制）
     */
    private fun generateRandomAmountsWithPrecision(
        remainingAmount: Int,
        personCount: Int,
        minPaymentCents: Int,
        maxPaymentCents: Int,
        totalAmountCents: Int,
        precisionList: List<Int>
    ): List<Int> {
        // 选择随机精度
        val selectedPrecision = precisionList.random()
        
        // 将所有金额转换为选定精度的单位
        val precisionTotalAmount = (totalAmountCents / selectedPrecision) * selectedPrecision
        val precisionMinPayment = ((minPaymentCents + selectedPrecision - 1) / selectedPrecision) * selectedPrecision
        val precisionMaxPayment = (maxPaymentCents / selectedPrecision) * selectedPrecision
        val precisionRemainingAmount = precisionTotalAmount - personCount * precisionMinPayment
        
        if (precisionRemainingAmount <= 0) {
            return List(personCount) { precisionMinPayment }
        }
        
        return generateRandomAmountsAtPrecision(
            precisionRemainingAmount,
            personCount,
            precisionMinPayment,
            precisionMaxPayment,
            precisionTotalAmount,
            selectedPrecision
        )
    }
    
    /**
     * 在指定精度下生成随机金额分配
     */
    private fun generateRandomAmountsAtPrecision(
        remainingAmount: Int,
        personCount: Int,
        minPaymentCents: Int,
        maxPaymentCents: Int,
        totalAmountCents: Int,
        precision: Int
    ): List<Int> {
        // 转换为精度单位进行计算
        val remainingUnits = remainingAmount / precision
        val maxUnitsPerPerson = (maxPaymentCents - minPaymentCents) / precision
        
        if (remainingUnits == 0) {
            return List(personCount) { minPaymentCents }
        }
        
        // 使用红包算法分配单位
        val cutPoints = mutableListOf<Int>()
        cutPoints.add(0)
        
        repeat(personCount - 1) {
            cutPoints.add(Random.nextInt(0, remainingUnits + 1))
        }
        cutPoints.add(remainingUnits)
        cutPoints.sort()
        
        // 计算每个人的增量单位
        val incrementUnits = mutableListOf<Int>()
        for (i in 1 until cutPoints.size) {
            incrementUnits.add(cutPoints[i] - cutPoints[i - 1])
        }
        
        // 转换回分并加上最小支付金额
        val amounts = incrementUnits.map { units ->
            val increment = units * precision
            minPaymentCents + increment
        }.toMutableList()
        
        // 检查并处理超过最大支付限制的情况
        var hasOverLimit = true
        var attempts = 0
        val maxAttempts = 100
        
        while (hasOverLimit && attempts < maxAttempts) {
            hasOverLimit = false
            attempts++
            
            for (i in amounts.indices) {
                if (amounts[i] > maxPaymentCents) {
                    hasOverLimit = true
                    val excess = amounts[i] - maxPaymentCents
                    amounts[i] = maxPaymentCents
                    
                    // 将超出部分按精度重新分配给其他人
                    redistributeExcessWithPrecision(amounts, excess, i, minPaymentCents, maxPaymentCents, precision)
                }
            }
        }
        
        return amounts
    }
    
    /**
     * 生成随机金额分配（原方法，保持兼容性）
     */
    private fun generateRandomAmounts(
        remainingAmount: Int,
        personCount: Int,
        minPaymentCents: Int,
        maxPaymentCents: Int,
        totalAmountCents: Int
    ): List<Int> {
        // 使用红包算法生成随机切分点
        val cutPoints = mutableListOf<Int>()
        cutPoints.add(0)
        
        // 生成 n-1 个随机切分点
        repeat(personCount - 1) {
            cutPoints.add(Random.nextInt(0, remainingAmount + 1))
        }
        cutPoints.add(remainingAmount)
        cutPoints.sort()
        
        // 计算每个人的增量
        val increments = mutableListOf<Int>()
        for (i in 1 until cutPoints.size) {
            increments.add(cutPoints[i] - cutPoints[i - 1])
        }
        
        // 每人支付金额 = 增量 + 最小支付金额
        val amounts = increments.map { it + minPaymentCents }.toMutableList()
        
        // 检查是否有人超过最大支付限制，如果有则重新分配
        var hasOverLimit = true
        var attempts = 0
        val maxAttempts = 100
        
        while (hasOverLimit && attempts < maxAttempts) {
            hasOverLimit = false
            attempts++
            
            for (i in amounts.indices) {
                if (amounts[i] > maxPaymentCents) {
                    hasOverLimit = true
                    val excess = amounts[i] - maxPaymentCents
                    amounts[i] = maxPaymentCents
                    
                    // 将超出部分分配给其他人
                    redistributeExcess(amounts, excess, i, minPaymentCents, maxPaymentCents)
                }
            }
        }
        
        return amounts
    }
    
    /**
     * 按精度重新分配超出的金额
     */
    private fun redistributeExcessWithPrecision(
        amounts: MutableList<Int>,
        excess: Int,
        excludeIndex: Int,
        minPaymentCents: Int,
        maxPaymentCents: Int,
        precision: Int
    ) {
        var remainingExcess = excess
        val availableIndices = amounts.indices.filter { it != excludeIndex && amounts[it] < maxPaymentCents }
        
        if (availableIndices.isEmpty()) return
        
        // 按精度单位分配超出金额
        while (remainingExcess >= precision && availableIndices.isNotEmpty()) {
            val randomIndex = availableIndices.random()
            val canAdd = minOf(remainingExcess, maxPaymentCents - amounts[randomIndex])
            val precisionCanAdd = (canAdd / precision) * precision
            
            if (precisionCanAdd > 0) {
                amounts[randomIndex] += precisionCanAdd
                remainingExcess -= precisionCanAdd
            } else {
                break
            }
        }
    }
    
    /**
     * 重新分配超出的金额（原方法，保持兼容性）
     */
    private fun redistributeExcess(
        amounts: MutableList<Int>,
        excess: Int,
        excludeIndex: Int,
        minPaymentCents: Int,
        maxPaymentCents: Int
    ) {
        var remainingExcess = excess
        val availableIndices = amounts.indices.filter { it != excludeIndex && amounts[it] < maxPaymentCents }
        
        if (availableIndices.isEmpty()) return
        
        // 随机分配超出金额
        while (remainingExcess > 0 && availableIndices.isNotEmpty()) {
            val randomIndex = availableIndices.random()
            val canAdd = minOf(remainingExcess, maxPaymentCents - amounts[randomIndex])
            amounts[randomIndex] += canAdd
            remainingExcess -= canAdd
        }
    }
    
    /**
     * 调整总和以确保精确匹配
     */
    private fun adjustTotalSum(amounts: List<Int>, targetTotal: Int): List<Int> {
        val adjustedAmounts = amounts.toMutableList()
        val currentTotal = adjustedAmounts.sum()
        val difference = targetTotal - currentTotal
        
        if (difference != 0) {
            // 随机选择一个人来承担差额
            val randomIndex = Random.nextInt(adjustedAmounts.size)
            adjustedAmounts[randomIndex] += difference
        }
        
        return adjustedAmounts
    }
    
    /**
     * 将分转换为元（保留两位小数）
     */
    fun centsToYuan(cents: Int): Double {
        return cents / 100.0
    }
    
    /**
     * 应用VIP昵称概率逻辑
     */
    private fun applyVipNicknameProbability(
        amounts: MutableList<Int>,
        participantNicknames: List<String>,
        vipUnluckyNicknames: String,
        vipLuckyNicknames: String,
        vipUnluckyProbability: Float,
        vipLuckyProbability: Float,
        vipEnabled: Boolean = true
    ) {
        if (!vipEnabled || participantNicknames.isEmpty() || participantNicknames.size != amounts.size) {
            return // VIP功能未启用或昵称列表为空或长度不匹配，跳过VIP处理
        }
        
        // 解析VIP昵称列表
        val unluckyNicknames = vipUnluckyNicknames.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val luckyNicknames = vipLuckyNicknames.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        
        if (unluckyNicknames.isEmpty() && luckyNicknames.isEmpty()) {
            return // 没有设置VIP昵称，跳过处理
        }
        
        // 找到当前的最大值和最小值索引
        val currentMaxIndex = amounts.indexOf(amounts.maxOrNull())
        val currentMinIndex = amounts.indexOf(amounts.minOrNull())
        
        // 处理大冤种（支付最多）
        if (unluckyNicknames.isNotEmpty()) {
            val unluckyIndices = unluckyNicknames.mapNotNull { nickname ->
                participantNicknames.indexOf(nickname).takeIf { it >= 0 }
            }
            
            if (unluckyIndices.isNotEmpty() && Random.nextFloat() < vipUnluckyProbability) {
                val targetIndex = unluckyIndices.random()
                if (targetIndex != currentMaxIndex) {
                    // 交换金额，让指定昵称成为大冤种
                    val temp = amounts[targetIndex]
                    amounts[targetIndex] = amounts[currentMaxIndex]
                    amounts[currentMaxIndex] = temp
                }
            }
        }
        
        // 处理欧皇（支付最少）
        if (luckyNicknames.isNotEmpty()) {
            val luckyIndices = luckyNicknames.mapNotNull { nickname ->
                participantNicknames.indexOf(nickname).takeIf { it >= 0 }
            }
            
            if (luckyIndices.isNotEmpty() && Random.nextFloat() < vipLuckyProbability) {
                val targetIndex = luckyIndices.random()
                // 重新计算当前最小值索引（因为可能被大冤种逻辑改变了）
                val newMinIndex = amounts.indexOf(amounts.minOrNull())
                if (targetIndex != newMinIndex) {
                    // 交换金额，让指定昵称成为欧皇
                    val temp = amounts[targetIndex]
                    amounts[targetIndex] = amounts[newMinIndex]
                    amounts[newMinIndex] = temp
                }
            }
        }
    }
    
    /**
     * 元转分
     */
    fun yuanToCents(yuan: Double): Int {
        return (yuan * 100).toInt()
    }
}