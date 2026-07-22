package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GerdDao {
    // 症状记录查询与操作
    @Query("SELECT * FROM s_symptom_records ORDER BY timestamp DESC")
    fun getAllSymptoms(): Flow<List<SymptomRecord>>

    @Query("SELECT * FROM s_symptom_records WHERE timestamp >= :startDate ORDER BY timestamp ASC")
    fun getSymptomsFromDate(startDate: Long): Flow<List<SymptomRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSymptom(record: SymptomRecord)

    @Query("DELETE FROM s_symptom_records WHERE id = :id")
    suspend fun deleteSymptomById(id: Long)

    // 饮食记录查询与操作
    @Query("SELECT * FROM s_food_records ORDER BY timestamp DESC")
    fun getAllFoods(): Flow<List<FoodRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFood(record: FoodRecord)

    @Query("DELETE FROM s_food_records WHERE id = :id")
    suspend fun deleteFoodById(id: Long)

    // 药物记录查询与操作
    @Query("SELECT * FROM s_medication_records ORDER BY timestamp DESC")
    fun getAllMedications(): Flow<List<MedicationRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedication(record: MedicationRecord)

    @Query("DELETE FROM s_medication_records WHERE id = :id")
    suspend fun deleteMedicationById(id: Long)

    // 清空历史数据以便测试或重置
    @Query("DELETE FROM s_symptom_records")
    suspend fun clearAllSymptoms()

    @Query("DELETE FROM s_food_records")
    suspend fun clearAllFoods()

    @Query("DELETE FROM s_medication_records")
    suspend fun clearAllMedications()
}
