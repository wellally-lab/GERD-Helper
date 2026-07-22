package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "s_symptom_records")
data class SymptomRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val symptomType: String, // 烧心、胃酸反流、胸痛、喉咙异物感、慢性咳嗽
    val severity: Int,      // 1-5 程度积分
    val notes: String = ""
)

@Entity(tableName = "s_food_records")
data class FoodRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val mealType: String,   // 早餐、午餐、晚餐、加餐
    val foodName: String,
    val safetyLevel: Int,   // 0: 舒适安全、1: 温和适中、2: 诱发反流（高危）
    val notes: String = ""
)

@Entity(tableName = "s_medication_records")
data class MedicationRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val medName: String,    // 奥美拉唑、铝碳酸镁（达喜）、莫沙必利等
    val dosage: String,     // 服药剂量
    val notes: String = ""
)
