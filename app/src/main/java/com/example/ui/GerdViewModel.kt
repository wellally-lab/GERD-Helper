package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GerdViewModel(application: Application) : AndroidViewModel(application) {
    private val database = GerdDatabase.getDatabase(application)
    private val repository = GerdRepository(database.gerdDao())

    // 症状、饮食、药物数据的 reactive 状态流
    val symptoms: StateFlow<List<SymptomRecord>> = repository.allSymptoms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val foods: StateFlow<List<FoodRecord>> = repository.allFoods
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val medications: StateFlow<List<MedicationRecord>> = repository.allMedications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // 习惯打卡本地持久化 (SharedPreferences)
    private val sharedPrefs = application.getSharedPreferences("GerdHabitsPrefs", android.content.Context.MODE_PRIVATE)
    
    private val _habitsState = MutableStateFlow(loadHabits())
    val habitsState: StateFlow<Map<String, Boolean>> = _habitsState.asStateFlow()

    private fun loadHabits(): Map<String, Boolean> {
        return mapOf(
            "bed_head" to sharedPrefs.getBoolean("bed_head", false),
            "no_food_3h" to sharedPrefs.getBoolean("no_food_3h", false),
            "no_lie_after_meal" to sharedPrefs.getBoolean("no_lie_after_meal", false),
            "loose_clothing" to sharedPrefs.getBoolean("loose_clothing", false)
        )
    }

    fun toggleHabit(key: String) {
        val current = _habitsState.value[key] ?: false
        val newValue = !current
        sharedPrefs.edit().putBoolean(key, newValue).apply()
        
        // 更新 StateFlow
        _habitsState.value = _habitsState.value.toMutableMap().apply {
            this[key] = newValue
        }
    }

    // 写入症状
    fun logSymptom(type: String, severity: Int, notes: String) {
        viewModelScope.launch {
            repository.insertSymptom(
                SymptomRecord(
                    timestamp = System.currentTimeMillis(),
                    symptomType = type,
                    severity = severity,
                    notes = notes
                )
            )
        }
    }

    fun deleteSymptom(id: Long) {
        viewModelScope.launch {
            repository.deleteSymptom(id)
        }
    }

    // 写入饮食
    fun logFood(mealType: String, foodName: String, safetyLevel: Int, notes: String) {
        viewModelScope.launch {
            repository.insertFood(
                FoodRecord(
                    timestamp = System.currentTimeMillis(),
                    mealType = mealType,
                    foodName = foodName,
                    safetyLevel = safetyLevel,
                    notes = notes
                )
            )
        }
    }

    fun deleteFood(id: Long) {
        viewModelScope.launch {
            repository.deleteFood(id)
        }
    }

    // 写入药物
    fun logMedication(name: String, dosage: String, notes: String) {
        viewModelScope.launch {
            repository.insertMedication(
                MedicationRecord(
                    timestamp = System.currentTimeMillis(),
                    medName = name,
                    dosage = dosage,
                    notes = notes
                )
            )
        }
    }

    fun deleteMedication(id: Long) {
        viewModelScope.launch {
            repository.deleteMedication(id)
        }
    }

    // 清空历史（用于重置）
    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            // 重置习惯打卡
            sharedPrefs.edit().clear().apply()
            _habitsState.value = loadHabits()
        }
    }

    // 模拟批量测试数据（帮助用户快速体验图表和分析）
    fun insertMockData() {
        viewModelScope.launch {
            // 清空旧数据
            repository.clearAllData()

            val now = System.currentTimeMillis()
            val dayMs = 24 * 60 * 60 * 1000L

            // 过去 7 天的症状数据 (模拟从多变少的好转过程)
            repository.insertSymptom(SymptomRecord(timestamp = now - 6 * dayMs, symptomType = "烧心", severity = 5, notes = "晚餐吃辣，半夜胸骨后剧烈烧灼感"))
            repository.insertSymptom(SymptomRecord(timestamp = now - 5 * dayMs, symptomType = "胃酸反流", severity = 4, notes = "晨起口苦、有酸水溢出"))
            repository.insertSymptom(SymptomRecord(timestamp = now - 4 * dayMs, symptomType = "喉咙异物感", severity = 3, notes = "感觉喉咙毛毛的、频繁清嗓子"))
            repository.insertSymptom(SymptomRecord(timestamp = now - 3 * dayMs, symptomType = "慢性咳嗽", severity = 2, notes = "躺下时有些咳嗽，白天缓解"))
            repository.insertSymptom(SymptomRecord(timestamp = now - 2 * dayMs, symptomType = "烧心", severity = 2, notes = "偶有轻度烧心，可忍受"))
            repository.insertSymptom(SymptomRecord(timestamp = now - 1 * dayMs, symptomType = "胃酸反流", severity = 1, notes = "基本没有反流感"))

            // 饮食数据
            repository.insertFood(FoodRecord(timestamp = now - 6 * dayMs, mealType = "晚餐", foodName = "麻辣香锅", safetyLevel = 2, notes = "反流导火索！"))
            repository.insertFood(FoodRecord(timestamp = now - 5 * dayMs, mealType = "午餐", foodName = "皮蛋瘦肉粥 + 蒸包", safetyLevel = 0, notes = "胃部比较舒适"))
            repository.insertFood(FoodRecord(timestamp = now - 4 * dayMs, mealType = "下午茶", foodName = "冰美式咖啡", safetyLevel = 2, notes = "喝完下午胃里泛酸"))
            repository.insertFood(FoodRecord(timestamp = now - 3 * dayMs, mealType = "午餐", foodName = "番茄鸡蛋面", safetyLevel = 1, notes = "饱腹，略带一点点带酸"))
            repository.insertFood(FoodRecord(timestamp = now - 2 * dayMs, mealType = "晚餐", foodName = "清蒸鲈鱼 + 白米饭", safetyLevel = 0, notes = "安全放心饮食"))
            repository.insertFood(FoodRecord(timestamp = now - 1 * dayMs, mealType = "早餐", foodName = "苏打饼干 + 温开水", safetyLevel = 0, notes = "弱碱性苏打中和胃酸"))

            // 用药数据
            repository.insertMedication(MedicationRecord(timestamp = now - 5 * dayMs, medName = "奥美拉唑胶囊 (PPI)", dosage = "20mg (1粒) 早饭前", notes = "开始足疗程服药"))
            repository.insertMedication(MedicationRecord(timestamp = now - 4 * dayMs, medName = "铝碳酸镁片 (达喜)", dosage = "1.0g (2片) 餐后嚼服", notes = "缓解烧心痛效果很快"))
            repository.insertMedication(MedicationRecord(timestamp = now - 3 * dayMs, medName = "奥美拉唑胶囊 (PPI)", dosage = "20mg (1粒) 早饭前"))
            repository.insertMedication(MedicationRecord(timestamp = now - 2 * dayMs, medName = "枸橼酸莫沙必利片 (胃动力药)", dosage = "5mg (1片) 餐前"))
            repository.insertMedication(MedicationRecord(timestamp = now - 1 * dayMs, medName = "奥美拉唑胶囊 (PPI)", dosage = "20mg (1粒) 早饭前"))

            // 同步一下习惯
            sharedPrefs.edit()
                .putBoolean("bed_head", true)
                .putBoolean("no_food_3h", true)
                .putBoolean("no_lie_after_meal", true)
                .putBoolean("loose_clothing", true)
                .apply()
            
            _habitsState.value = loadHabits()
        }
    }

    // 动态计算“胃部舒缓指数”（基于最近24小时录入的症状严重程度和高危食品做出倒扣分，基础100，好习惯有加成）
    val soothingIndex: StateFlow<Int> = combine(symptoms, foods, habitsState) { symptomList, foodList, habits ->
        calculateSoothingScore(symptomList, foodList, habits)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)

    private fun calculateSoothingScore(
        symptomList: List<SymptomRecord>,
        foodList: List<FoodRecord>,
        habits: Map<String, Boolean>
    ): Int {
        var score = 100
        val oneDayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000

        // 1. 根据近24h内的症状扣分
        val recentSymptoms = symptomList.filter { it.timestamp >= oneDayAgo }
        for (s in recentSymptoms) {
            val sDeduction = when (s.severity) {
                5 -> 15
                4 -> 12
                3 -> 9
                2 -> 6
                else -> 3
            }
            score -= sDeduction
        }

        // 2. 根据近24h内的高危饮食扣分
        val recentFoods = foodList.filter { it.timestamp >= oneDayAgo }
        for (f in recentFoods) {
            val fDeduction = when (f.safetyLevel) {
                2 -> 15  // 诱发高危
                1 -> 5   // 温和适中
                else -> 0 // 安全
            }
            score -= fDeduction
        }

        // 3. 习惯打卡 bonus 加成
        val checkedHabitsCount = habits.values.count { it }
        score += checkedHabitsCount * 5

        // 防止溢出边界
        return score.coerceIn(0, 100)
    }

    // 在线本地医疗推荐引擎：根据最新的打卡数据动态编写的医嘱与安抚小贴士
    val customAdvice: StateFlow<String> = combine(symptoms, foods, habitsState) { symptomList, foodList, habits ->
        generateCustomAdvice(symptomList, foodList, habits)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "胃部保暖，细嚼慢咽，祝您今日无反流！")

    private fun generateCustomAdvice(
        symptomList: List<SymptomRecord>,
        foodList: List<FoodRecord>,
        habits: Map<String, Boolean>
    ): String {
        val oneDayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000
        val hasRecentTriggerFood = foodList.any { it.timestamp >= oneDayAgo && it.safetyLevel == 2 }
        val hasRecentSymptoms = symptomList.any { it.timestamp >= oneDayAgo && it.severity >= 3 }
        
        val adviceList = mutableListOf<String>()

        if (hasRecentSymptoms) {
            adviceList.add("🔴 监测到您近24小时有较严重反流症状：请避免在饭后立即躺下，在餐后保持至少2-3小时的直立姿势，适当散步帮胃排空。")
        }
        if (hasRecentTriggerFood) {
            adviceList.add("⚠️ 监测到您录入了“诱发/高危”饮食：请在餐后多饮温开水稀释回流食管的酸液，下一餐可选用流质及苏打饼干等偏碱性温和食物。")
        }
        if (habits["bed_head"] == false) {
            adviceList.add("💡 物理疗法提示：可尝试将床头整体抬高15cm（约一拳高），利用重力加速胃酸排空，能显著缓解夜间和清晨的反流。")
        }
        if (habits["no_food_3h"] == false) {
            adviceList.add("🌙 睡前贴士：睡前3小时尽量避免饮食或大量饮水，可以降低括约肌松弛引起的夜间反流性咳嗽。")
        }
        
        if (adviceList.isEmpty()) {
            return "🎉 近期健康管理习惯非常棒，未检测到反流高危信号！请继续保持少食多餐，每餐七分饱，穿着宽松衣物。"
        }
        
        return adviceList.joinToString("\n\n")
    }
}
