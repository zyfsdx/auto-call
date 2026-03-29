package com.autocall.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.autocall.app.data.local.PhoneNumberDao
import com.autocall.app.domain.model.NumberStatus
import com.autocall.app.domain.model.PhoneNumber
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PhoneRepository(private val phoneNumberDao: PhoneNumberDao) {

    fun getAllNumbers(): Flow<List<PhoneNumber>> = phoneNumberDao.getAllNumbers()

    fun getNumbersByStatus(status: NumberStatus): Flow<List<PhoneNumber>> = 
        phoneNumberDao.getNumbersByStatus(status.name)

    suspend fun getNextPendingNumber(): PhoneNumber? = phoneNumberDao.getNextPendingNumber()

    suspend fun getTotalCount(): Int = phoneNumberDao.getTotalCount()

    suspend fun getCompletedCount(): Int = phoneNumberDao.getCompletedCount()

    suspend fun addNumber(number: PhoneNumber): Long = phoneNumberDao.insert(number)

    suspend fun addNumbers(numbers: List<PhoneNumber>) = phoneNumberDao.insertAll(numbers)

    suspend fun updateNumber(number: PhoneNumber) = phoneNumberDao.update(number)

    suspend fun deleteNumber(number: PhoneNumber) = phoneNumberDao.delete(number)

    suspend fun deleteAllNumbers() = phoneNumberDao.deleteAll()

    suspend fun resetAllNumbers() = phoneNumberDao.resetAll()
}

class SettingsRepository(private val context: Context) {

    companion object {
        val CALL_INTERVAL = intPreferencesKey("call_interval")  // 拨打间隔（秒）
        val SIM_CARD = intPreferencesKey("sim_card")            // SIM卡选择 (0=卡1, 1=卡2)
        val AUTO_RETRY = booleanPreferencesKey("auto_retry")    // 自动重拨
        val AUTO_START = booleanPreferencesKey("auto_start")    // 启动自动开始

        const val DEFAULT_CALL_INTERVAL = 60  // 默认1分钟
        const val DEFAULT_SIM_CARD = 0        // 默认卡1
    }

    val callInterval: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[CALL_INTERVAL] ?: DEFAULT_CALL_INTERVAL
    }

    val simCard: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[SIM_CARD] ?: DEFAULT_SIM_CARD
    }

    val autoRetry: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[AUTO_RETRY] ?: false
    }

    val autoStart: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[AUTO_START] ?: false
    }

    suspend fun setCallInterval(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[CALL_INTERVAL] = seconds
        }
    }

    suspend fun setSimCard(card: Int) {
        context.dataStore.edit { preferences ->
            preferences[SIM_CARD] = card
        }
    }

    suspend fun setAutoRetry(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_RETRY] = enabled
        }
    }

    suspend fun setAutoStart(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[AUTO_START] = enabled
        }
    }

    suspend fun getCallIntervalSync(): Int {
        return context.dataStore.data.first()[CALL_INTERVAL] ?: DEFAULT_CALL_INTERVAL
    }

    suspend fun getSimCardSync(): Int {
        return context.dataStore.data.first()[SIM_CARD] ?: DEFAULT_SIM_CARD
    }
}