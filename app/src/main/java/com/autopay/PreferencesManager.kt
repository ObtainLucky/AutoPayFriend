package com.autopay

import android.content.Context
import android.content.SharedPreferences

/**
 * 用户偏好设置管理器
 * 用于保存和恢复用户输入的数据
 */
class PreferencesManager(context: Context) {
    
    private val sharedPreferences: SharedPreferences = 
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    
    companion object {
        private const val PREFS_NAME = "autopay_preferences"
        private const val KEY_TOTAL_AMOUNT = "total_amount"
        private const val KEY_PERSON_COUNT = "person_count"
        private const val KEY_MIN_PAYMENT = "min_payment"
        private const val KEY_MAX_PAYMENT = "max_payment"
        private const val KEY_ENABLE_MAX_PAYMENT = "enable_max_payment"
        private const val KEY_NICKNAME_COUNT = "nickname_count"
        private const val KEY_NICKNAME_PREFIX = "nickname_"
        private const val KEY_RANDOM_PRECISION_YUAN = "random_precision_yuan"
        private const val KEY_RANDOM_PRECISION_JIAO = "random_precision_jiao"
        private const val KEY_RANDOM_PRECISION_FEN = "random_precision_fen"
        private const val KEY_RANDOM_PRECISION_CENTS = "random_precision_cents"
        private const val KEY_RANDOM_PRECISION_TEN_YUAN = "random_precision_ten_yuan"
        private const val KEY_RANDOM_PRECISION_HUNDRED_YUAN = "random_precision_hundred_yuan"
        private const val KEY_RANDOM_PRECISION_THOUSAND_YUAN = "random_precision_thousand_yuan"
        
        // VIP功能相关
        private const val KEY_VIP_STATUS = "vip_status"
        private const val KEY_VIP_ENABLED = "vip_enabled"
        private const val KEY_VIP_UNLUCKY_PROBABILITY = "vip_unlucky_probability"
        private const val KEY_VIP_LUCKY_PROBABILITY = "vip_lucky_probability"
        private const val KEY_VIP_UNLUCKY_NICKNAME = "vip_unlucky_nickname"
        private const val KEY_VIP_LUCKY_NICKNAME = "vip_lucky_nickname"
        private const val KEY_VIP_UNLUCKY_NICKNAMES = "vip_unlucky_nicknames"
        private const val KEY_VIP_LUCKY_NICKNAMES = "vip_lucky_nicknames"
        private const val KEY_VIP_UNLUCKY_NICKNAME_PROBABILITY = "vip_unlucky_nickname_probability"
        private const val KEY_VIP_LUCKY_NICKNAME_PROBABILITY = "vip_lucky_nickname_probability"
        private const val VIP_PASSWORD = "woshivip"
    }
    
    /**
     * 保存总金额
     */
    fun saveTotalAmount(amount: String) {
        sharedPreferences.edit()
            .putString(KEY_TOTAL_AMOUNT, amount)
            .apply()
    }
    
    /**
     * 获取保存的总金额
     */
    fun getTotalAmount(): String {
        return sharedPreferences.getString(KEY_TOTAL_AMOUNT, "") ?: ""
    }
    
    /**
     * 保存人数
     */
    fun savePersonCount(count: String) {
        sharedPreferences.edit()
            .putString(KEY_PERSON_COUNT, count)
            .apply()
    }
    
    /**
     * 获取保存的人数
     */
    fun getPersonCount(): String {
        return sharedPreferences.getString(KEY_PERSON_COUNT, "2") ?: "2"
    }
    
    /**
     * 保存最小支付金额
     */
    fun saveMinPayment(amount: String) {
        sharedPreferences.edit()
            .putString(KEY_MIN_PAYMENT, amount)
            .apply()
    }
    
    /**
     * 获取保存的最小支付金额
     */
    fun getMinPayment(): String {
        return sharedPreferences.getString(KEY_MIN_PAYMENT, "0.01") ?: "0.01"
    }
    
    /**
     * 保存最大支付金额
     */
    fun saveMaxPayment(amount: String) {
        sharedPreferences.edit()
            .putString(KEY_MAX_PAYMENT, amount)
            .apply()
    }
    
    /**
     * 获取保存的最大支付金额
     */
    fun getMaxPayment(): String {
        return sharedPreferences.getString(KEY_MAX_PAYMENT, "") ?: ""
    }
    
    /**
     * 保存是否启用最大支付金额限制
     */
    fun saveEnableMaxPayment(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_ENABLE_MAX_PAYMENT, enabled)
            .apply()
    }
    
    /**
     * 获取是否启用最大支付金额限制
     */
    fun getEnableMaxPayment(): Boolean {
        return sharedPreferences.getBoolean(KEY_ENABLE_MAX_PAYMENT, false)
    }
    
    /**
     * 保存所有输入数据
     */
    fun saveAllInputs(
        totalAmount: String,
        personCount: String,
        minPayment: String,
        maxPayment: String,
        enableMaxPayment: Boolean
    ) {
        sharedPreferences.edit()
            .putString(KEY_TOTAL_AMOUNT, totalAmount)
            .putString(KEY_PERSON_COUNT, personCount)
            .putString(KEY_MIN_PAYMENT, minPayment)
            .putString(KEY_MAX_PAYMENT, maxPayment)
            .putBoolean(KEY_ENABLE_MAX_PAYMENT, enableMaxPayment)
            .apply()
    }
    
    /**
     * 保存指定索引的昵称
     */
    fun saveNickname(index: Int, nickname: String) {
        sharedPreferences.edit()
            .putString(KEY_NICKNAME_PREFIX + index, nickname)
            .apply()
    }
    
    /**
     * 获取指定索引的昵称
     */
    fun getNickname(index: Int): String {
        return sharedPreferences.getString(KEY_NICKNAME_PREFIX + index, "") ?: ""
    }
    
    /**
     * 获取所有保存的昵称
     */
    fun getAllNicknames(maxCount: Int): List<String> {
        val nicknames = mutableListOf<String>()
        repeat(maxCount) { index ->
            nicknames.add(getNickname(index))
        }
        return nicknames
    }
    
    /**
     * 清除所有昵称
     */
    fun clearAllNicknames() {
        val editor = sharedPreferences.edit()
        val allKeys = sharedPreferences.all.keys
        allKeys.filter { it.startsWith(KEY_NICKNAME_PREFIX) }.forEach { key ->
            editor.remove(key)
        }
        editor.apply()
    }
    
    /**
     * 保存昵称数量
     */
    fun saveNicknameCount(count: Int) {
        sharedPreferences.edit()
            .putInt(KEY_NICKNAME_COUNT, count)
            .apply()
    }
    
    /**
     * 获取昵称数量
     */
    fun getNicknameCount(): Int {
        return sharedPreferences.getInt(KEY_NICKNAME_COUNT, 0)
    }
    
    /**
     * 保存随机精度设置 - 分
     */
    fun saveRandomPrecisionCents(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_RANDOM_PRECISION_CENTS, enabled)
            .apply()
    }
    
    /**
     * 获取随机精度设置 - 分
     */
    fun getRandomPrecisionCents(): Boolean {
        return sharedPreferences.getBoolean(KEY_RANDOM_PRECISION_CENTS, true)
    }
    
    /**
     * 保存随机精度设置 - 角
     */
    fun saveRandomPrecisionJiao(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_RANDOM_PRECISION_JIAO, enabled)
            .apply()
    }
    
    /**
     * 获取随机精度设置 - 角
     */
    fun getRandomPrecisionJiao(): Boolean {
        return sharedPreferences.getBoolean(KEY_RANDOM_PRECISION_JIAO, true)
    }
    
    /**
     * 保存随机精度设置 - 元
     */
    fun saveRandomPrecisionYuan(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_RANDOM_PRECISION_YUAN, enabled)
            .apply()
    }
    
    /**
     * 获取随机精度设置 - 元
     */
    fun getRandomPrecisionYuan(): Boolean {
        return sharedPreferences.getBoolean(KEY_RANDOM_PRECISION_YUAN, true)
    }
    
    /**
     * 保存随机精度设置 - 十元
     */
    fun saveRandomPrecisionTenYuan(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_RANDOM_PRECISION_TEN_YUAN, enabled)
            .apply()
    }
    
    /**
     * 获取随机精度设置 - 十元
     */
    fun getRandomPrecisionTenYuan(): Boolean {
        return sharedPreferences.getBoolean(KEY_RANDOM_PRECISION_TEN_YUAN, false)
    }
    
    /**
     * 保存随机精度设置 - 百元
     */
    fun saveRandomPrecisionHundredYuan(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_RANDOM_PRECISION_HUNDRED_YUAN, enabled)
            .apply()
    }
    
    /**
     * 获取随机精度设置 - 百元
     */
    fun getRandomPrecisionHundredYuan(): Boolean {
        return sharedPreferences.getBoolean(KEY_RANDOM_PRECISION_HUNDRED_YUAN, false)
    }
    
    /**
     * 保存随机精度设置 - 千元
     */
    fun saveRandomPrecisionThousandYuan(enabled: Boolean) {
        sharedPreferences.edit()
            .putBoolean(KEY_RANDOM_PRECISION_THOUSAND_YUAN, enabled)
            .apply()
    }
    
    /**
     * 获取随机精度设置 - 千元
     */
    fun getRandomPrecisionThousandYuan(): Boolean {
        return sharedPreferences.getBoolean(KEY_RANDOM_PRECISION_THOUSAND_YUAN, false)
    }
    
    /**
     * 获取启用的随机精度列表
     */
    fun getEnabledPrecisions(): List<Int> {
        val precisions = mutableListOf<Int>()
        if (getRandomPrecisionCents()) precisions.add(1) // 分
        if (getRandomPrecisionJiao()) precisions.add(10) // 角
        if (getRandomPrecisionYuan()) precisions.add(100) // 元
        if (getRandomPrecisionTenYuan()) precisions.add(1000) // 十元
        if (getRandomPrecisionHundredYuan()) precisions.add(10000) // 百元
        if (getRandomPrecisionThousandYuan()) precisions.add(100000) // 千元
        return precisions.ifEmpty { listOf(1) } // 默认至少启用分
    }
    
    /**
     * 清除所有保存的数据
     */
    fun clearAll() {
        sharedPreferences.edit().clear().apply()
    }
    
    // VIP功能相关方法
    fun verifyVipPassword(password: String): Boolean {
        return password == VIP_PASSWORD
    }
    
    fun saveVipStatus(isVip: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_VIP_STATUS, isVip).apply()
    }
    
    fun getVipStatus(): Boolean {
        return sharedPreferences.getBoolean(KEY_VIP_STATUS, false)
    }
    
    fun saveVipEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(KEY_VIP_ENABLED, enabled).apply()
    }
    
    fun getVipEnabled(): Boolean {
        return sharedPreferences.getBoolean(KEY_VIP_ENABLED, false)
    }
    
    fun saveVipUnluckyProbability(probability: Float) {
        sharedPreferences.edit().putFloat(KEY_VIP_UNLUCKY_PROBABILITY, probability).apply()
    }
    
    fun getVipUnluckyProbability(): Float {
        return sharedPreferences.getFloat(KEY_VIP_UNLUCKY_PROBABILITY, 0.3f) // 默认30%
    }
    
    fun saveVipLuckyProbability(probability: Float) {
        sharedPreferences.edit().putFloat(KEY_VIP_LUCKY_PROBABILITY, probability).apply()
    }
    
    fun getVipLuckyProbability(): Float {
        return sharedPreferences.getFloat(KEY_VIP_LUCKY_PROBABILITY, 0.3f) // 默认30%
    }
    
    fun saveVipUnluckyNickname(nickname: String) {
        sharedPreferences.edit().putString(KEY_VIP_UNLUCKY_NICKNAME, nickname).apply()
    }
    
    fun getVipUnluckyNickname(): String {
        return sharedPreferences.getString(KEY_VIP_UNLUCKY_NICKNAME, "") ?: ""
    }
    
    fun saveVipLuckyNickname(nickname: String) {
        sharedPreferences.edit().putString(KEY_VIP_LUCKY_NICKNAME, nickname).apply()
    }
    
    fun getVipLuckyNickname(): String {
        return sharedPreferences.getString(KEY_VIP_LUCKY_NICKNAME, "") ?: ""
    }
    
    // VIP多昵称设置方法
    fun saveVipUnluckyNicknames(nicknames: String) {
        sharedPreferences.edit().putString(KEY_VIP_UNLUCKY_NICKNAMES, nicknames).apply()
    }
    
    fun getVipUnluckyNicknames(): String {
        return sharedPreferences.getString(KEY_VIP_UNLUCKY_NICKNAMES, "") ?: ""
    }
    
    fun saveVipLuckyNicknames(nicknames: String) {
        sharedPreferences.edit().putString(KEY_VIP_LUCKY_NICKNAMES, nicknames).apply()
    }
    
    fun getVipLuckyNicknames(): String {
        return sharedPreferences.getString(KEY_VIP_LUCKY_NICKNAMES, "") ?: ""
    }
    
    fun saveVipUnluckyNicknameProbability(probability: Float) {
        sharedPreferences.edit().putFloat(KEY_VIP_UNLUCKY_NICKNAME_PROBABILITY, probability).apply()
    }
    
    fun getVipUnluckyNicknameProbability(): Float {
        return sharedPreferences.getFloat(KEY_VIP_UNLUCKY_NICKNAME_PROBABILITY, 0.8f) // 默认80%
    }
    
    fun saveVipLuckyNicknameProbability(probability: Float) {
        sharedPreferences.edit().putFloat(KEY_VIP_LUCKY_NICKNAME_PROBABILITY, probability).apply()
    }
    
    fun getVipLuckyNicknameProbability(): Float {
        return sharedPreferences.getFloat(KEY_VIP_LUCKY_NICKNAME_PROBABILITY, 0.8f) // 默认80%
    }
}