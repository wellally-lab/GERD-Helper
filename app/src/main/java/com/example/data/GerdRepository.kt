package com.example.data

import kotlinx.coroutines.flow.Flow

class GerdRepository(private val gerdDao: GerdDao) {
    val allSymptoms: Flow<List<SymptomRecord>> = gerdDao.getAllSymptoms()
    val allFoods: Flow<List<FoodRecord>> = gerdDao.getAllFoods()
    val allMedications: Flow<List<MedicationRecord>> = gerdDao.getAllMedications()

    fun getSymptomsFromDate(startDate: Long): Flow<List<SymptomRecord>> {
        return gerdDao.getSymptomsFromDate(startDate)
    }

    suspend fun insertSymptom(record: SymptomRecord) {
        gerdDao.insertSymptom(record)
    }

    suspend fun deleteSymptom(id: Long) {
        gerdDao.deleteSymptomById(id)
    }

    suspend fun insertFood(record: FoodRecord) {
        gerdDao.insertFood(record)
    }

    suspend fun deleteFood(id: Long) {
        gerdDao.deleteFoodById(id)
    }

    suspend fun insertMedication(record: MedicationRecord) {
        gerdDao.insertMedication(record)
    }

    suspend fun deleteMedication(id: Long) {
        gerdDao.deleteMedicationById(id)
    }

    suspend fun clearAllData() {
        gerdDao.clearAllSymptoms()
        gerdDao.clearAllFoods()
        gerdDao.clearAllMedications()
    }
}
